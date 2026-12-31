package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.jspecify.annotations.Nullable;

/** A dead animal. It stays where it fell until somebody has cut everything off, wolves have eaten it, or a day has passed. */
public final class AnimalBody extends Entity implements Leashable, IEntityWithComplexSpawn {
    /** This long it takes to tip over. */
    public static final int FALLING = 12;
    private static final int TICKS_BETWEEN_BITES = 200;
    private static final EntityDataAccessor<Boolean> HAS_HIDE = SynchedEntityData.defineId(AnimalBody.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> LEFT = SynchedEntityData.defineId(AnimalBody.class, EntityDataSerializers.FLOAT);
    /** What would only be in the way: a body has its own place, and is nobody that the game knows. */
    private static final List<String> NOT_KEPT = List.of("UUID", "Pos", "Motion", "Rotation", "Passengers", "leash", "Fire", "HasVisualFire",
            "Health", "DeathTime", "HurtTime", "HurtByTimestamp", "Brain", "Items", "equipment", "drop_chances", "active_effects", "anger_end_time", "angry_at", "NeoForgeData");

    /** The animal as it's saved, so that the body can look exactly like it. */
    private CompoundTag animal = new CompoundTag();
    private final List<ItemStack> pieces = new ArrayList<>();
    private int piecesAtFirst = 1;
    private long diedAt;
    private int nextBite;
    /** Who drags it. Minecraft would save that and wait for them, and at last drop a lead that nobody had. We only save that there was a cord. */
    private Leashable.@Nullable LeashData leash;
    private boolean cordIsLeft;

    AnimalBody(EntityType<? extends AnimalBody> type, Level level) {
        super(type, level);
    }

    /** The animal is gone, and its body lies in its place. */
    static AnimalBody of(LivingEntity animal, ServerLevel level, List<ItemStack> inside) {
        AnimalBody body = new AnimalBody(AnimalsContent.ANIMAL_BODY.get(), level);
        TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        animal.saveAsPassenger(saved); // save wouldn't do it for one that sits in a boat
        body.animal = saved.buildResult();
        NOT_KEPT.forEach(body.animal::remove);
        inside.stream().sorted(Comparator.comparingInt(AnimalBody::turn)).forEach(stack -> {
            for (int i = 0; i < stack.getCount(); i++) {
                body.pieces.add(stack.copyWithCount(1));
            }
        });
        body.piecesAtFirst = body.pieces.size();
        body.diedAt = PassingTime.now(level);
        body.refreshDimensions();
        body.showWhatIsLeft();
        body.snapTo(animal.position(), animal.yBodyRot, 0);
        body.setDeltaMovement(animal.getDeltaMovement());
        level.addFreshEntity(body);
        return body;
    }

    /** The hide comes off first, then you get to the innards and the meat, and at last only bones are left. */
    private static int turn(ItemStack piece) {
        if (isSkin(piece)) {
            return 0;
        }
        if (piece.is(AnimalsContent.RAW_INNARDS)) {
            return 1;
        }
        return isFood(piece) ? 2 : 3;
    }

    static boolean isSkin(ItemStack piece) {
        return piece.is(AnimalsContent.RAW_HIDE) || piece.is(ItemTags.WOOL);
    }

    static boolean isFood(ItemStack piece) {
        return piece.has(DataComponents.FOOD);
    }

    public CompoundTag animal() {
        return this.animal;
    }

    public EntityType<?> kind() {
        return this.animal.read("id", EntityType.CODEC).orElse(this.getType());
    }

    public boolean hasHide() {
        return this.entityData.get(HAS_HIDE);
    }

    /** How much of it is left, from 1 to 0. */
    public float left() {
        return this.entityData.get(LEFT);
    }

    public List<ItemStack> pieces() {
        return List.copyOf(this.pieces);
    }

    /** Whether it's still worth something to a wolf. */
    boolean hasMeat() {
        return this.pieces.stream().anyMatch(AnimalBody::isFood);
    }

    /** The next piece falls down next to it. */
    public void cutOff(ServerLevel level) {
        if (!this.pieces.isEmpty()) {
            ItemStack piece = this.pieces.getFirst();
            this.playSound((isSkin(piece) ? AnimalsContent.SKINNED : isFood(piece) ? AnimalsContent.CUT : AnimalsContent.BROKEN).get());
            this.spawnAtLocation(level, piece, this.getBbHeight() / 2);
            // At first it's only below the body, and then there's more and more around it
            boolean first = this.pieces.size() == this.piecesAtFirst;
            Blood.spill(level, first ? this.blockPosition() : this.blockPosition().offset(this.random.nextInt(3) - 1, 0, this.random.nextInt(3) - 1));
            this.takeAway(piece);
        }
    }

    /** However many wolves there are, a piece of meat is enough for a while. */
    void letEat(Wolf wolf) {
        if (this.tickCount >= this.nextBite) {
            this.nextBite = this.tickCount + TICKS_BETWEEN_BITES;
            this.pieces.stream().filter(AnimalBody::isFood).findFirst().ifPresent(meat -> {
                wolf.playSound(SoundEvents.GENERIC_EAT.value());
                this.takeAway(meat);
            });
        }
    }

    private void takeAway(ItemStack piece) {
        this.pieces.removeIf(other -> other == piece);
        if (this.pieces.isEmpty()) {
            this.discard();
        } else {
            this.showWhatIsLeft();
        }
    }

    private void showWhatIsLeft() {
        this.entityData.set(HAS_HIDE, this.pieces.stream().anyMatch(piece -> piece.is(AnimalsContent.RAW_HIDE)));
        this.entityData.set(LEFT, (float) this.pieces.size() / this.piecesAtFirst);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            if (this.cordIsLeft) {
                this.cordIsLeft = false;
                this.spawnAtLocation(level, CraftingContent.CORD);
            }
            if (this.leash != null && this.leash.leashHolder != null && this.leash.leashHolder.level() != level) {
                this.dropLeash();
            }
            this.fallAndFloat();
            if (this.tickCount % 20 == 0 && PassingTime.now(level) - this.diedAt >= DayTime.DAY) {
                this.pieces.stream().filter(piece -> turn(piece) == 3).forEach(bone -> this.spawnAtLocation(level, bone));
                this.discard();
            }
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    private void fallAndFloat() {
        boolean floats = this.getFluidHeight(FluidTags.WATER) > this.getBbHeight() * 0.6;
        if (floats) {
            this.addDeltaMovement(0, this.getDeltaMovement().y < 0.05 ? 0.02 : 0, 0);
        } else {
            this.applyGravity();
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.applyEffectsFromBlocks();
        float slide = this.isInWater() ? 0.9F : 0.98F;
        if (this.onGround()) {
            slide *= this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction();
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(slide, this.isInWater() ? 0.9 : 0.98, slide));
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        InteractionResult cut = CuttingUp.begin(player, hand);
        return cut.consumesAction() ? cut : Dragging.tieOrUntie(this, player, hand);
    }

    @Override
    public Leashable.@Nullable LeashData getLeashData() {
        return this.leash;
    }

    @Override
    public void setLeashData(Leashable.@Nullable LeashData leash) {
        this.leash = leash;
    }

    /** With Minecraft's lead. */
    @Override
    public boolean canBeLeashed() {
        return false;
    }

    /** This is what the game does when the rope tears, or when who holds it dies or leaves. */
    @Override
    public void dropLeash() {
        if (this.isLeashed() && this.level() instanceof ServerLevel level) {
            this.spawnAtLocation(level, CraftingContent.CORD);
        }
        this.removeLeash();
    }

    @Override
    public double leashElasticDistance() {
        return 2.5;
    }

    @Override
    public double leashSnapDistance() {
        return 10;
    }

    /** When nothing is left of it, or when somebody clears it away. */
    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy()) {
            this.dropLeash();
        }
        super.remove(reason);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public float maxUpStep() {
        return 1;
    }

    /** As wide as the animal, and as high as it is thick. */
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityType<?> kind = this.animal == null ? this.getType() : this.kind(); // Entity asks this before our own fields are there
        return kind == this.getType() ? super.getDimensions(pose) : EntityDimensions.scalable(kind.getWidth(), kind.getWidth() * 0.8F);
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 3);
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    /** It's dead already. Only somebody who builds in creative mode can clear it away. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (source.getEntity() instanceof Player player && player.hasInfiniteMaterials()) {
            this.discard();
            return true;
        }
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        data.define(HAS_HIDE, true);
        data.define(LEFT, 1F);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.store("animal", CompoundTag.CODEC, this.animal);
        output.store("pieces", ItemStack.CODEC.listOf(), this.pieces);
        output.putInt("pieces_at_first", this.piecesAtFirst);
        output.putLong("died_at", this.diedAt);
        output.putBoolean("tied", this.isLeashed() || this.cordIsLeft);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.animal = input.read("animal", CompoundTag.CODEC).orElseGet(CompoundTag::new);
        this.pieces.clear();
        this.pieces.addAll(input.read("pieces", ItemStack.CODEC.listOf()).orElse(List.of()));
        this.piecesAtFirst = Math.max(1, input.getIntOr("pieces_at_first", this.pieces.size()));
        this.diedAt = input.getLongOr("died_at", 0);
        this.cordIsLeft = input.getBooleanOr("tied", false);
        this.tickCount = FALLING; // it lies there already
        this.refreshDimensions();
        this.showWhatIsLeft();
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        buffer.writeNbt(this.animal);
        buffer.writeVarInt(this.tickCount);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        CompoundTag sent = buffer.readNbt();
        this.animal = sent == null ? new CompoundTag() : sent;
        this.tickCount = buffer.readVarInt();
        this.refreshDimensions();
    }
}
