package io.github.chabelabela.evolutioncraft.animals;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Animals have a hide instead of leather, because nobody can tan yet, and more inside than in Minecraft. Which ones, the file in loot_modifiers says. */
final class LeavesABody extends LootModifier {
    static final MapCodec<LeavesABody> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, LeavesABody::new));
    private static final ResourceKey<LootTable> INSIDE = ResourceKey.create(Registries.LOOT_TABLE, EvolutionCraft.id("inside_an_animal"));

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
            loot.add(Fur.of(animal.getType()).on(AnimalsContent.RAW_HIDE.toStack()));
            context.getResolver().lookupOrThrow(Registries.LOOT_TABLE).getOrThrow(INSIDE).value()
                    .getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), loot::add));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
