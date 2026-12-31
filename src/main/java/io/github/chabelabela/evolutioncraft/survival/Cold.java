package io.github.chabelabela.evolutioncraft.survival;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.Settings;
import io.github.chabelabela.evolutioncraft.animals.HideRug;
import io.github.chabelabela.evolutioncraft.fire.FirePits;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.survival.Warmth.Around;
import io.github.chabelabela.evolutioncraft.survival.Warmth.Fireside;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What the cold does to players. How much of it there is, {@link Warmth} says. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Cold {
    private static final int SECOND = 20;
    private static final int FIRE_REACHES = 5;
    private static final Identifier SLOWER = EvolutionCraft.id("cold");

    private Cold() {
    }

    public static Warmth warmth(Player player) {
        return player.getExistingData(SurvivalContent.WARMTH).orElse(Warmth.FULL);
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % SECOND == 0 && player.isAlive()) {
            passSecond(player);
        }
    }

    /** Happens once a second. Tests also call it, to make time go by faster. */
    public static void passSecond(ServerPlayer player) {
        boolean feelsNothing = player.getAbilities().invulnerable; // like everybody in creative mode
        Warmth warmth = feelsNothing ? Warmth.FULL : warmth(player).afterASecond(around(player), Settings.COLD_STRENGTH.get().floatValue());
        if (!warmth.equals(warmth(player))) {
            player.setData(SurvivalContent.WARMTH, warmth);
        }
        slowDown(player, warmth.speed());
        if (warmth.isFreezing()) {
            Knowledge.discover(player, Discovery.SECOND_SKIN);
        }
        if (warmth.hurts()) {
            player.hurtServer(player.level(), player.damageSources().freeze(), 1);
        }
    }

    private static Around around(ServerPlayer player) {
        ServerLevel level = player.level();
        BlockPos head = BlockPos.containing(player.getEyePosition());
        return new Around(
                level.getBiome(player.blockPosition()).value().getBaseTemperature(),
                DayTime.isNight(level),
                level.precipitationAt(head) != Biome.Precipitation.NONE,
                player.isInWater(),
                hasRoof(player, head),
                HideRug.isUnder(player),
                (int) Stream.of(EquipmentSlot.values()).filter(slot -> player.getItemBySlot(slot).is(SurvivalContent.WARM_CLOTHES) && slot.isArmor()).count(),
                switch (FirePits.best(level, player.blockPosition(), FIRE_REACHES)) {
                    case COLD -> Fireside.NONE;
                    case GLOWING -> Fireside.GLOWING;
                    case BURNING -> Fireside.BURNING;
                });
    }

    /** Leaves let the wind through. And Minecraft would count water as a roof, but nobody keeps warm under it. */
    private static boolean hasRoof(ServerPlayer player, BlockPos head) {
        return !player.isInWater() && player.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, head.getX(), head.getZ()) > head.getY();
    }

    private static void slowDown(ServerPlayer player, double amount) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (amount == 0) {
            speed.removeModifier(SLOWER);
        } else {
            speed.addOrUpdateTransientModifier(new AttributeModifier(SLOWER, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @SubscribeEvent
    static void onSleep(CanPlayerSleepEvent event) {
        if (event.getProblem() == null && warmth(event.getEntity()).isFalling()) {
            event.setProblem(new Player.BedSleepingProblem(Component.translatable("message.evolutioncraft.too_cold_to_sleep")));
        }
    }
}
