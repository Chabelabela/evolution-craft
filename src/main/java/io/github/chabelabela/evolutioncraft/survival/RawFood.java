package io.github.chabelabela.evolutioncraft.survival;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/** Raw meat and fish are a gamble. Half of the time they make you hungry for 30 seconds. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class RawFood {
    private static final List<Item> ITEMS = List.of(
            Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON, Items.TROPICAL_FISH);

    private RawFood() {
    }

    @SubscribeEvent
    static void modifyComponents(ModifyDefaultComponentsEvent event) {
        Consumable gamble = AnimalsContent.illness(0.5F);
        for (Item item : ITEMS) {
            event.modify(item, (components, context, same) -> components.set(DataComponents.CONSUMABLE, gamble));
        }
    }
}
