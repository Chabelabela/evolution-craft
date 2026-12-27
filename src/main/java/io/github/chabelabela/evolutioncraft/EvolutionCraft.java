package io.github.chabelabela.evolutioncraft;

import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeContent;
import io.github.chabelabela.evolutioncraft.survival.SurvivalContent;
import io.github.chabelabela.evolutioncraft.tribe.TribeContent;
import io.github.chabelabela.evolutioncraft.world.WorldContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(EvolutionCraft.ID)
public final class EvolutionCraft {
    public static final String ID = "evolutioncraft";

    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    static {
        TABS.register("everything", EvolutionCraft::tabWithEverything);
    }

    public EvolutionCraft(IEventBus modBus, ModContainer container) {
        WorldContent.register(modBus);
        TribeContent.register(modBus);
        KnowledgeContent.register(modBus);
        CraftingContent.register(modBus);
        FireContent.register(modBus);
        AnimalsContent.register(modBus);
        SurvivalContent.register(modBus);
        TABS.register(modBus);
        container.registerConfig(ModConfig.Type.SYNCED, Settings.SPEC);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    /** The mod's page in the creative menu. It finds all our items by itself, so new ones don't have to be added here. */
    private static CreativeModeTab tabWithEverything() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.evolutioncraft"))
                .icon(CraftingContent.HAND_AXE::toStack)
                .displayItems((parameters, output) -> BuiltInRegistries.ITEM.stream()
                        .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(ID))
                        .forEach(output::accept))
                .build();
    }
}
