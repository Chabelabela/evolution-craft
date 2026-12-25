package io.github.chabelabela.evolutioncraft.tribe;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /evolutioncraft join, for operators. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class TribeCommands {
    private static final Dynamic2CommandExceptionType SAME_TRIBE = new Dynamic2CommandExceptionType((player, other) ->
            Component.translatable("commands.evolutioncraft.join.failed", player, other));

    private TribeCommands() {
    }

    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EvolutionCraft.ID)
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("join")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("other", EntityArgument.player())
                                        .executes(context -> join(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                EntityArgument.getPlayer(context, "other")))))));
    }

    private static int join(CommandSourceStack source, ServerPlayer player, ServerPlayer other) throws CommandSyntaxException {
        Tribe tribe = Tribes.of(other);
        if (Tribes.of(player) == tribe) {
            throw SAME_TRIBE.create(player.getDisplayName(), other.getDisplayName());
        }
        Tribes.join(player, tribe);
        source.sendSuccess(() -> Component.translatable("commands.evolutioncraft.join", player.getDisplayName(), other.getDisplayName()), true);
        return tribe.players().size();
    }
}
