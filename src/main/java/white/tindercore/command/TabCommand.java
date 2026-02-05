package white.tindercore.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import white.tindercore.network.NetworkHandler;
import white.tindercore.player.PlayerStats;
import white.tindercore.tab.TabManager;

import java.util.UUID;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class TabCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("tab")
                    .then(literal("show").executes(ctx -> {
                        TabManager.getInstance().setVisible(true);
                        NetworkHandler.syncToAll(ctx.getSource().getServer().getPlayerManager().getPlayerList());
                        ctx.getSource().sendFeedback(() -> Text.literal("Tab visible"), true);
                        return 1;
                    }))
                    .then(literal("hide").executes(ctx -> {
                        TabManager.getInstance().setVisible(false);
                        NetworkHandler.syncToAll(ctx.getSource().getServer().getPlayerManager().getPlayerList());
                        ctx.getSource().sendFeedback(() -> Text.literal("Tab hidden"), true);
                        return 1;
                    }))
                    .then(literal("add")
                            .then(argument("player", EntityArgumentType.player())
                                    .then(argument("points", IntegerArgumentType.integer())
                                            .executes(ctx -> {
                                                ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
                                                int points = IntegerArgumentType.getInteger(ctx, "points");
                                                PlayerStats stats = TabManager.getInstance().getOrCreate(player);
                                                stats.addPoints(points);
                                                NetworkHandler.syncToAll(ctx.getSource().getServer().getPlayerManager().getPlayerList());
                                                ctx.getSource().sendFeedback(() ->
                                                                Text.literal("Added " + points + " points to " + player.getGameProfile().getName()),
                                                        true);
                                                return 1;
                                            }))))
                    .then(literal("set")
                            .then(argument("player", EntityArgumentType.player())
                                    .then(argument("points", IntegerArgumentType.integer())
                                            .executes(ctx -> {
                                                ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
                                                int points = IntegerArgumentType.getInteger(ctx, "points");
                                                PlayerStats stats = TabManager.getInstance().getOrCreate(player);
                                                stats.setPoints(points);
                                                NetworkHandler.syncToAll(ctx.getSource().getServer().getPlayerManager().getPlayerList());
                                                ctx.getSource().sendFeedback(() ->
                                                                Text.literal("Set " + player.getGameProfile().getName() + " points to " + points),
                                                        true);
                                                return 1;
                                            }))))
                    .then(literal("info")
                            .then(argument("player", EntityArgumentType.player())
                                    .executes(ctx -> {
                                        ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
                                        PlayerStats stats = TabManager.getInstance().get(player.getUuid());
                                        if (stats != null) {
                                            ctx.getSource().sendFeedback(() ->
                                                            Text.literal(player.getGameProfile().getName() +
                                                                    " - Points: " + stats.getPoints() +
                                                                    " | Lives: " + stats.getLives() +
                                                                    " | Hearts: " + stats.getWinHearts()),
                                                    false);
                                        } else {
                                            ctx.getSource().sendFeedback(() ->
                                                            Text.literal("No stats found for " + player.getGameProfile().getName()),
                                                    false);
                                        }
                                        return 1;
                                    })))
                    .then(literal("test")
                            .then(argument("name", StringArgumentType.string())
                                    .executes(ctx -> {
                                        String name = StringArgumentType.getString(ctx, "name");
                                        UUID fakeUuid = UUID.randomUUID();
                                        PlayerStats stats = TabManager.getInstance().getOrCreate(fakeUuid, name);
                                        stats.setPoints((int)(Math.random() * 100));
                                        stats.setLives((int)(Math.random() * 5) + 1);
                                        stats.addWinHeart();
                                        NetworkHandler.syncToAll(ctx.getSource().getServer().getPlayerManager().getPlayerList());
                                        ctx.getSource().sendFeedback(() ->
                                                        Text.literal("Test player '" + name + "' added with " + stats.getPoints() + " points"),
                                                true);
                                        return 1;
                                    })
                                    .then(argument("points", IntegerArgumentType.integer(0))
                                            .executes(ctx -> {
                                                String name = StringArgumentType.getString(ctx, "name");
                                                int points = IntegerArgumentType.getInteger(ctx, "points");
                                                UUID fakeUuid = UUID.randomUUID();
                                                PlayerStats stats = TabManager.getInstance().getOrCreate(fakeUuid, name);
                                                stats.setPoints(points);
                                                stats.setLives(5);
                                                NetworkHandler.syncToAll(ctx.getSource().getServer().getPlayerManager().getPlayerList());
                                                ctx.getSource().sendFeedback(() ->
                                                                Text.literal("Test player '" + name + "' added with " + points + " points"),
                                                        true);
                                                return 1;
                                            }))))
                    .then(literal("reset").executes(ctx -> {
                        TabManager.getInstance().resetAll();
                        NetworkHandler.syncToAll(ctx.getSource().getServer().getPlayerManager().getPlayerList());
                        ctx.getSource().sendFeedback(() -> Text.literal("Tab reset - all players cleared"), true);
                        return 1;
                    }))
                    .then(literal("sync").executes(ctx -> {
                        TabManager.getInstance().syncWithOnlinePlayers(ctx.getSource().getServer());
                        NetworkHandler.syncToAll(ctx.getSource().getServer().getPlayerManager().getPlayerList());
                        ctx.getSource().sendFeedback(() -> Text.literal("Tab synced with online players"), true);
                        return 1;
                    }))
            );
        });
    }
}
