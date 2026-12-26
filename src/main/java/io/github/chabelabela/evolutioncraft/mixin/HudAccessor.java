package io.github.chabelabela.evolutioncraft.mixin;

import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The line above the hotbar, and how many ticks it still stays. */
@Mixin(Hud.class)
public interface HudAccessor {
    @Accessor("overlayMessageString")
    @Nullable Component evolutioncraft$overlayMessage();

    @Accessor("overlayMessageTime")
    int evolutioncraft$overlayMessageTime();
}
