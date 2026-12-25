package io.github.chabelabela.evolutioncraft.mixin;

import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** How many ticks the line above the hotbar still stays. */
@Mixin(Hud.class)
public interface HudAccessor {
    @Accessor("overlayMessageTime")
    int evolutioncraft$overlayMessageTime();
}
