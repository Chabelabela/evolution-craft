package io.github.chabelabela.evolutioncraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.jspecify.annotations.Nullable;

/** The ways into the Chronicle: a key and a button in the inventory. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class OpenChronicle {
    private static final KeyMapping.Category KEYS = new KeyMapping.Category(EvolutionCraft.id("keys"));
    static final KeyMapping KEY = new KeyMapping("key.evolutioncraft.chronicle", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD, InputConstants.KEY_J, KEYS);
    private static final WidgetSprites BUTTON = new WidgetSprites(EvolutionCraft.id("chronicle/button"), EvolutionCraft.id("chronicle/button_highlighted"));

    private OpenChronicle() {
    }

    @SubscribeEvent
    static void registerKey(RegisterKeyMappingsEvent event) {
        event.registerCategory(KEYS);
        event.register(KEY);
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        while (KEY.consumeClick()) {
            minecraft.gui.setScreen(new ChronicleScreen());
        }
    }

    /** Until the first time. */
    static @Nullable Component line() {
        return Seen.nothing() ? Component.translatable("message.evolutioncraft.open_chronicle", KEY.getTranslatedKeyMessage()) : null;
    }

    @SubscribeEvent
    static void addButton(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen inventory) {
            Component name = Component.translatable("screen.evolutioncraft.chronicle");
            var button = new ImageButton(0, inventory.height / 2 - 22, 20, 18, BUTTON,
                    pressed -> Minecraft.getInstance().gui.pushScreenLayer(new ChronicleScreen()), name) {
                @Override
                public int getX() { // next to the recipe book's button, which moves when the book opens
                    return inventory.getLeftPos() + 126;
                }
            };
            button.setTooltip(Tooltip.create(name));
            event.addListener(button);
        }
    }
}
