package io.github.chabelabela.evolutioncraft.animals;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * What's inside an animal: a hide instead of leather, because nobody can tan yet, and more than in Minecraft.
 * When it dies, all of that stays in its body. Which animals do this, the file in loot_modifiers says.
 */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class LeavesABody extends LootModifier {
    static final MapCodec<LeavesABody> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, LeavesABody::new));
    private static final ResourceKey<LootTable> INSIDE = ResourceKey.create(Registries.LOOT_TABLE, EvolutionCraft.id("inside_an_animal"));
    private static final TagKey<EntityType<?>> HAS_A_HIDE = TagKey.create(Registries.ENTITY_TYPE, EvolutionCraft.id("has_a_hide"));
    /** What the last animal had inside. A moment later it drops exactly these stacks, together with its saddle and whatever else it carried. */
    private static List<ItemStack> inside = List.of();

    private LeavesABody(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    @SuppressWarnings("deprecation") // so that no loot modifiers run for the table inside, as in NeoForge's own AddTableLootModifier
    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        Entity animal = context.getOptional(LootContextParams.THIS_ENTITY);
        // Sheep have more loot tables, for their wool
        if (animal != null && animal.getType().getDefaultLootTable().filter(table -> table.identifier().equals(context.getQueriedLootTableId())).isPresent()) {
            loot.removeIf(stack -> stack.is(Items.LEATHER));
            if (animal.is(HAS_A_HIDE)) { // a mammoth has more than one, so they're in its own loot table
                loot.add(Fur.of(animal.getType()).on(AnimalsContent.RAW_HIDE.toStack()));
            }
            context.getResolver().lookupOrThrow(Registries.LOOT_TABLE).getOrThrow(INSIDE).value()
                    .getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), loot::add));
            inside = List.copyOf(loot);
        }
        return loot;
    }

    @SubscribeEvent
    static void stay(LivingDropsEvent event) {
        List<ItemStack> pieces = new ArrayList<>();
        event.getDrops().removeIf(drop -> inside.stream().anyMatch(stack -> stack == drop.getItem()) && pieces.add(drop.getItem()));
        inside = List.of();
        if (!pieces.isEmpty() && event.getEntity().level() instanceof ServerLevel level) {
            AnimalBody.of(event.getEntity(), level, pieces);
            event.getEntity().remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
