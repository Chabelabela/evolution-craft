package io.github.chabelabela.evolutioncraft.survival;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Nobody can tan leather yet, so animals leave one raw hide. Which ones, the file in loot_modifiers says. */
final class HideInsteadOfLeather extends LootModifier {
    static final MapCodec<HideInsteadOfLeather> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, HideInsteadOfLeather::new));

    private HideInsteadOfLeather(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        Entity animal = context.getOptional(LootContextParams.THIS_ENTITY);
        // Sheep have more loot tables, for their wool
        if (animal != null && animal.getType().getDefaultLootTable().filter(table -> table.identifier().equals(context.getQueriedLootTableId())).isPresent()) {
            loot.removeIf(stack -> stack.is(Items.LEATHER));
            loot.add(SurvivalContent.RAW_HIDE.toStack());
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
