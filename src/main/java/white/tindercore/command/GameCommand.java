package white.tindercore.command;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import white.tindercore.game.GameRegistry;
import white.tindercore.game.GameType;
import white.tindercore.game.IGameMode;

import static net.minecraft.server.command.CommandManager.literal;

public class GameCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("game")
                    .then(literal("set")
                            .then(literal("none").executes(ctx -> setGame(ctx, GameType.NONE)))
                            .then(literal("escondite").executes(ctx -> setGame(ctx, GameType.ESCONDITE)))
                            .then(literal("cupidotag").executes(ctx -> setGame(ctx, GameType.CUPIDO_TAG)))
                            .then(literal("parkourlove").executes(ctx -> setGame(ctx, GameType.PARKOUR_LOVE)))
                            .then(literal("pesca").executes(ctx -> setGame(ctx, GameType.PESCA))))
                    .then(literal("start").executes(GameCommand::startGame))
                    .then(literal("stop").executes(GameCommand::stopGame))
                    .then(literal("reset").executes(GameCommand::resetGame))
                    .then(literal("info").executes(GameCommand::gameInfo))
            );
        });
    }

    private static int setGame(CommandContext<ServerCommandSource> ctx, GameType type) {
        GameRegistry.getInstance().setActiveGame(type);
        ctx.getSource().sendFeedback(() -> Text.literal("Game set to: " + type.name()), true);
        return 1;
    }

    private static int startGame(CommandContext<ServerCommandSource> ctx) {
        IGameMode mode = GameRegistry.getInstance().getActiveGameMode();
        if (mode != null) {
            mode.start(ctx.getSource().getServer());
            ctx.getSource().sendFeedback(() -> Text.literal("Game started"), true);
        }
        return 1;
    }

    private static int stopGame(CommandContext<ServerCommandSource> ctx) {
        IGameMode mode = GameRegistry.getInstance().getActiveGameMode();
        if (mode != null) {
            mode.stop(ctx.getSource().getServer());
            ctx.getSource().sendFeedback(() -> Text.literal("Game stopped"), true);
        }
        return 1;
    }

    private static int resetGame(CommandContext<ServerCommandSource> ctx) {
        IGameMode mode = GameRegistry.getInstance().getActiveGameMode();
        if (mode != null) {
            mode.reset();
            ctx.getSource().sendFeedback(() -> Text.literal("Game reset"), true);
        }
        return 1;
    }

    private static int gameInfo(CommandContext<ServerCommandSource> ctx) {
        GameRegistry registry = GameRegistry.getInstance();
        GameType active = registry.getActiveGame();
        ctx.getSource().sendFeedback(() -> Text.literal("Active: " + active.name()), false);
        return 1;
    }
}
