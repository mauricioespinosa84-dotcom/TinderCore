package white.tindercore.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import white.tindercore.TinderCore;
import white.tindercore.client.TabClientData;
import white.tindercore.player.PlayerStats;

import java.util.List;
import java.util.UUID;

public class TabHudRenderer {

    private static final Identifier TAB_EXTENDED = Identifier.of(TinderCore.MOD_ID, "textures/gui/tab_extended.png");
    private static final int EXTENDED_TEX_WIDTH = 264;
    private static final int EXTENDED_TEX_HEIGHT = 43;

    private static final float BASE_HUD_SCALE = 0.7f;
    private static final float MIN_HUD_SCALE = 0.55f;
    private static final float MAX_HUD_SCALE = 0.8f;
    private static final int MAX_ENTRIES = 12;
    private static final int BASE_ROW_GAP = 4;
    private static final int HUD_MARGIN = 10;
    private static final int BASE_HEAD_SIZE = 16;
    private static final float HEAD_SCALE = 1.15f;
    private static final int HEAD_SIZE = Math.round(BASE_HEAD_SIZE * HEAD_SCALE);

    public static void register() {
        HudRenderCallback.EVENT.register(TabHudRenderer::render);
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (!TabClientData.isVisible()) return;

        List<PlayerStats> list = TabClientData.getOrderedPlayers(MAX_ENTRIES);
        if (list.isEmpty()) return;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        float scale = computeHudScale(client);

        int renderW = Math.round(EXTENDED_TEX_WIDTH * scale);
        int renderH = Math.round(EXTENDED_TEX_HEIGHT * scale);
        int rowGap = Math.max(2, Math.round(BASE_ROW_GAP * scale));

        int totalHeight = list.size() * renderH + Math.max(0, list.size() - 1) * rowGap;
        int x = screenWidth - renderW - HUD_MARGIN;

        int headerHeight = 16;
        int startY = HUD_MARGIN + headerHeight;
        if (startY + totalHeight > screenHeight - HUD_MARGIN) {
            startY = Math.max(HUD_MARGIN + headerHeight, screenHeight - totalHeight - HUD_MARGIN);
        }

        drawHeader(context, client, x, startY - headerHeight - 4, renderW, headerHeight);

        RenderSystem.enableBlend();
        for (int i = 0; i < list.size(); i++) {
            int y = startY + (i * (renderH + rowGap));
            renderEntry(context, client, list.get(i), i, x, y, scale);
        }
        RenderSystem.disableBlend();
    }

    private static void drawHeader(DrawContext context, MinecraftClient client, int x, int y, int width, int height) {
        int padding = 6;
        context.fill(x - padding, y, x + width + padding, y + height, 0x90000000);
        context.drawTextWithShadow(client.textRenderer, "Leaderboard", x - padding + 4, y + 4, 0xFFFFFF);
    }

    private static void renderEntry(DrawContext context, MinecraftClient client, PlayerStats stats, int index, int x, int y, float scale) {
        float animProgress = TabClientData.getAnimationProgress(stats.getUuid());
        float slideOffset = (1.0f - animProgress) * 32f;

        context.getMatrices().push();
        context.getMatrices().translate(x + slideOffset, y, 0);
        context.getMatrices().scale(scale, scale, 1.0f);

        context.drawTexture(
                TAB_EXTENDED,
                0, 0,
                0, 0,
                EXTENDED_TEX_WIDTH, EXTENDED_TEX_HEIGHT,
                EXTENDED_TEX_WIDTH, EXTENDED_TEX_HEIGHT
        );

        int overlayColor = topOverlayColor(index);
        if (overlayColor != 0) {
            context.fill(0, 0, EXTENDED_TEX_WIDTH, EXTENDED_TEX_HEIGHT, overlayColor);
        }

        int headX = 8;
        int headY = (EXTENDED_TEX_HEIGHT - HEAD_SIZE) / 2;
        renderPlayerHead(context, client, stats.getUuid(), headX, headY, HEAD_SIZE);

        String rankText = String.valueOf(index + 1);
        context.getMatrices().push();
        context.getMatrices().translate(headX + HEAD_SIZE, headY - 2, 0);
        context.getMatrices().scale(1.2f, 1.2f, 1.0f);
        context.drawTextWithShadow(client.textRenderer, rankText, 0, 0, 0xFFD46C);
        context.getMatrices().pop();

        String name = shortenName(stats.getName(), 12);
        int textBaseX = headX + HEAD_SIZE + 28;
        context.getMatrices().push();
        context.getMatrices().translate(textBaseX, 8, 0);
        context.getMatrices().scale(1.1f, 1.1f, 1.0f);
        context.drawTextWithShadow(client.textRenderer, name, 0, 0, 0xFFFFFF);
        context.getMatrices().pop();

        String pointsStr = stats.getPoints() + " pts";
        int pointsWidth = client.textRenderer.getWidth(pointsStr);
        int pointsX = EXTENDED_TEX_WIDTH - pointsWidth - 18;
        context.drawTextWithShadow(client.textRenderer, pointsStr, pointsX, 8, 0xFFF7CE73);

        String summary = "W:" + stats.getWinHearts() + "  HP:" + stats.getLives();
        context.drawText(client.textRenderer, summary, textBaseX, EXTENDED_TEX_HEIGHT - 13, 0xFFD0D0D0, false);

        context.getMatrices().pop();
    }

    private static float computeHudScale(MinecraftClient client) {
        double uiScale = client.getWindow().getScaleFactor(); // GUI scale factor
        float adjusted = (float) (BASE_HUD_SCALE * (1.0 / Math.max(1.0, uiScale)));
        return Math.max(MIN_HUD_SCALE, Math.min(MAX_HUD_SCALE, adjusted));
    }

    private static int topOverlayColor(int index) {
        return switch (index) {
            case 0 -> 0x30FFD166; // gold tint
            case 1 -> 0x301FB0FF; // silver/blue tint
            case 2 -> 0x30EF8354; // bronze tint
            default -> 0;
        };
    }

    private static String shortenName(String name, int max) {
        if (name.length() <= max) return name;
        return name.substring(0, Math.max(0, max - 1)) + "...";
    }

    private static void renderPlayerHead(DrawContext context, MinecraftClient client, UUID uuid, int x, int y, int size) {
        PlayerListEntry playerEntry = getPlayerListEntry(client, uuid);
        if (playerEntry == null) return;

        Identifier skinTexture = playerEntry.getSkinTextures().texture();

        // Soft shadow and a thin frame that does not over-darken the skin
        context.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0x40000000);
        context.fill(x, y, x + size, y + size, 0x661E1E1E);
        context.fill(x - 1, y - 1, x + size + 1, y, 0x45FFFFFF); // top edge shimmer
        context.fill(x - 1, y + size, x + size + 1, y + size + 1, 0x25000000);

        context.drawTexture(
                skinTexture,
                x, y,
                size, size,
                8, 8,
                8, 8,
                64, 64
        );

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.drawTexture(
                skinTexture,
                x, y,
                size, size,
                40, 8,
                8, 8,
                64, 64
        );
        RenderSystem.disableBlend();

        // Gentle highlight on top-left to give depth without a full border line
        context.fill(x + 1, y + 1, x + 4, y + 3, 0x35FFFFFF);
        context.fill(x + 1, y + 3, x + 2, y + 5, 0x35FFFFFF);
    }

    private static PlayerListEntry getPlayerListEntry(MinecraftClient client, UUID uuid) {
        if (client.getNetworkHandler() == null) return null;
        return client.getNetworkHandler().getPlayerListEntry(uuid);
    }
}
