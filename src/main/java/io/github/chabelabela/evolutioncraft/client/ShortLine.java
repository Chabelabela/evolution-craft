package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.mixin.HudAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

/** The line above the hotbar that says which button to press, as long as it matters. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class ShortLine {
    private static @Nullable Component last;

    private ShortLine() {
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.screen() != null) {
            return;
        }
        Component line = HowTo.line(minecraft, minecraft.player);
        if (line == null) {
            line = OpenChronicle.line();
        }
        HudAccessor hud = (HudAccessor) minecraft.gui.hud;
        boolean replacesOurs = last != null && hud.evolutioncraft$overlayMessage() == last && !last.equals(line);
        // A line begins to fade in its last 20 ticks. Writing ours only then keeps it steady, and gives every other line two seconds
        if (line != null && (hud.evolutioncraft$overlayMessageTime() <= 20 || replacesOurs)) {
            minecraft.gui.hud.setOverlayMessage(line, false);
            last = line;
        }
    }
}
