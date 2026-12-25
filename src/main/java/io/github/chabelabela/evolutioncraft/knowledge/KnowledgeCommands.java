package io.github.chabelabela.evolutioncraft.knowledge;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /evolutioncraft discover, tell, think and learn, for operators. Without a player at the end they're about whoever types them. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class KnowledgeCommands {
    private interface Action {
        Component run(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException;
    }

    private KnowledgeCommands() {
    }

    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EvolutionCraft.ID)
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("discover")
                        .then(forPlayer(Commands.argument("discovery", ResourceArgument.resource(Discovery.REGISTRY)), KnowledgeCommands::discover)))
                .then(forPlayer(Commands.literal("tell"), KnowledgeCommands::tell))
                .then(Commands.literal("think")
                        .then(Commands.argument("discovery", ResourceArgument.resource(Discovery.REGISTRY))
                                .then(forPlayer(Commands.argument("thoughts", IntegerArgument.integer(1)), KnowledgeCommands::think))))
                .then(Commands.literal("learn")
                        .then(forPlayer(Commands.literal("everything"), KnowledgeCommands::learnEverything))
                        .then(forPlayer(Commands.argument("discovery", ResourceArgument.resource(Discovery.REGISTRY)), KnowledgeCommands::learn))));
    }

    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T forPlayer(T command, Action action) {
        return command
                .executes(context -> run(context, context.getSource().getPlayerOrException(), action))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> run(context, EntityArgument.getPlayer(context, "player"), action)));
    }

    private static int run(CommandContext<CommandSourceStack> context, ServerPlayer player, Action action) throws CommandSyntaxException {
        Component result = action.run(context, player);
        context.getSource().sendSuccess(() -> result, true);
        return 1;
    }

    private static Component discover(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        ResourceKey<Discovery> discovery = discovery(context);
        if (!Knowledge.discover(player, discovery)) {
            throw failed("discover." + Knowledge.of(player).state(discovery).name().toLowerCase(Locale.ROOT), player, title(discovery));
        }
        return message("discover", player, title(discovery));
    }

    private static Component tell(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        List<ResourceKey<Discovery>> told = Knowledge.tell(player);
        if (told.isEmpty()) {
            throw failed("tell.nothing", player);
        }
        return message("tell", player, ComponentUtils.formatList(told, KnowledgeCommands::title));
    }

    private static Component think(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        ResourceKey<Discovery> idea = discovery(context);
        if (Knowledge.of(player).state(idea) != DiscoveryState.TOLD) {
            throw failed("think.not_told", player, title(idea));
        }
        Knowledge.think(player, idea, IntegerArgument.getInteger(context, "thoughts"));
        Integer thoughts = Knowledge.of(player).tribe().ideas().get(idea);
        return thoughts == null ? message("learn", player, title(idea)) : message("think", player, title(idea), thoughts);
    }

    private static Component learn(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        ResourceKey<Discovery> discovery = discovery(context);
        if (Knowledge.of(player).state(discovery) == DiscoveryState.KNOWN) {
            throw failed("discover.known", player, title(discovery));
        }
        Knowledge.learn(player, discovery);
        return message("learn", player, title(discovery));
    }

    private static Component learnEverything(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        player.registryAccess().lookupOrThrow(Discovery.REGISTRY).registryKeySet().forEach(discovery -> Knowledge.learn(player, discovery));
        return message("learn.everything", player);
    }

    private static ResourceKey<Discovery> discovery(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return ResourceArgument.getResource(context, "discovery", Discovery.REGISTRY).key();
    }

    private static Component title(ResourceKey<Discovery> discovery) {
        return Discovery.text(discovery, "title");
    }

    private static Component message(String key, ServerPlayer player, Object... details) {
        Object[] all = new Object[details.length + 1];
        all[0] = player.getDisplayName();
        System.arraycopy(details, 0, all, 1, details.length);
        return Component.translatable("commands.evolutioncraft." + key, all);
    }

    private static CommandSyntaxException failed(String key, ServerPlayer player, Object... details) {
        return new SimpleCommandExceptionType(message(key, player, details)).create();
    }
}
