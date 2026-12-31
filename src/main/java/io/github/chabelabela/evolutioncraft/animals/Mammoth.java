package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** The great beast. It leaves you alone, until one of its herd is hurt. */
public final class Mammoth extends Animal {
    /** What it's doing, for everyone who sees it. */
    public enum Mood {
        CALM, WARNING, CHARGING
    }

    private static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(Mammoth.class, EntityDataSerializers.INT);
    private static final int HERD = 16;
    /** Everyone who has hurt it. */
    private final Set<UUID> hunters = new HashSet<>();
    private float raised;
    private float raisedBefore;
    private float lowered;
    private float loweredBefore;

    Mammoth(EntityType<? extends Mammoth> type, Level level) {
        super(type, level);
    }

    static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 120)
                .add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.STEP_HEIGHT, 1)
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    /** They live where the ground is snow, too. */
    static boolean canLiveHere(EntityType<Mammoth> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        BlockState ground = level.getBlockState(pos.below());
        return (ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(BlockTags.WOLVES_SPAWNABLE_ON))
                && (EntitySpawnReason.ignoresLightRequirements(reason) || isBrightEnoughToSpawn(level, pos));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new Charge(this));
        this.goalSelector.addGoal(4, new StayWithTheHerd(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    List<Mammoth> herd(int radius) {
        return this.level().getEntitiesOfClass(Mammoth.class, this.getBoundingBox().inflate(radius), other -> other != this && other.isAlive() && other.closerThan(this, radius));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (source.getEntity() instanceof ServerPlayer player && !this.isDeadOrDying()) {
            this.hunters.add(player.getUUID()); // before it can die of it
        }
        boolean hurt = super.hurtServer(level, source, damage);
        if (hurt && source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof Mammoth)) {
            this.herd(HERD).forEach(other -> other.setLastHurtByMob(attacker)); // as if they'd been hurt themselves
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel level && !this.dead) {
            this.hunters.stream().map(level.getServer().getPlayerList()::getPlayer).filter(player -> player != null && player.isAlive())
                    .forEach(player -> Knowledge.discover(player, Discovery.GREAT_BEAST));
        }
        super.die(source);
    }

    public Mood mood() {
        return Mood.values()[Math.clamp(this.entityData.get(MOOD), 0, Mood.values().length - 1)];
    }

    void setMood(Mood mood) {
        this.entityData.set(MOOD, mood.ordinal());
    }

    /** How far it holds up its trunk to warn you, from 0 to 1. */
    public float raised(float partialTicks) {
        return Mth.lerp(partialTicks, this.raisedBefore, this.raised);
    }

    /** How far it has put down its head to run into you, from 0 to 1. */
    public float lowered(float partialTicks) {
        return Mth.lerp(partialTicks, this.loweredBefore, this.lowered);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.raisedBefore = this.raised;
            this.loweredBefore = this.lowered;
            this.raised = Mth.approach(this.raised, this.mood() == Mood.WARNING ? 1 : 0, 0.125F);
            this.lowered = Mth.approach(this.lowered, this.mood() == Mood.CHARGING ? 1 : 0, 0.125F);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(MOOD, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("hunters", UUIDUtil.CODEC.listOf(), List.copyOf(this.hunters));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.hunters.clear();
        this.hunters.addAll(input.read("hunters", UUIDUtil.CODEC.listOf()).orElse(List.of()));
    }

    /** There are only grown ones. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
        return super.finalizeSpawn(level, difficulty, reason, group == null ? new AgeableMob.AgeableMobGroupData(false) : group);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AnimalsContent.MAMMOTH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return AnimalsContent.MAMMOTH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AnimalsContent.MAMMOTH_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(AnimalsContent.MAMMOTH_STEP.get(), 0.4F, 1);
    }

    @Override
    public int getMaxHeadYRot() {
        return 35;
    }
}
