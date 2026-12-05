package com.ifmore.machine.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * 工业先锋风格的界面绘制工具。
 *
 * <p>配色取自工业先锋的 GUI 贴图（{@code industrialforegoing:textures/gui/machines.png}）：
 * 面板底色 #ADADAD、外框 #373737、左上高光 #FFFFFF、右下阴影 #555555。
 * 这样不用引入额外贴图也能得到和工业先锋机器一致的外观。
 */
public final class IfPanel {

    public static final int BG = 0xFFADADAD;
    public static final int BORDER = 0xFF373737;
    public static final int BORDER_LIGHT = 0xFFFFFFFF;
    public static final int BORDER_DARK = 0xFF555555;

    public static final int SLOT_BG = 0xFF8B8B8B;
    public static final int SLOT_DARK = 0xFF373737;
    public static final int SLOT_LIGHT = 0xFFC6C6C6;

    /** 原版 18×18 的槽位贴图（textures/gui/sprites/container/slot.png）。 */
    private static final net.minecraft.resources.ResourceLocation SLOT_SPRITE =
            net.minecraft.resources.ResourceLocation.withDefaultNamespace("container/slot");

    public static final int TEXT = 0xFF3F3F3F;
    public static final int TEXT_DIM = 0xFF5C5C5C;

    /** 能量条填充色（工业先锋用红色表示能量）。 */
    public static final int ENERGY = 0xFFC43C3C;
    public static final int ENERGY_DARK = 0xFF7E2626;

    /** 进度条填充色（青绿色）。 */
    public static final int PROGRESS = 0xFF2BB3A3;
    public static final int PROGRESS_DARK = 0xFF1B756B;

    public static void drawPanel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, BG);

        // 外框
        graphics.fill(x, y, x + width, y + 1, BORDER);
        graphics.fill(x, y + height - 1, x + width, y + height, BORDER);
        graphics.fill(x, y, x + 1, y + height, BORDER);
        graphics.fill(x + width - 1, y, x + width, y + height, BORDER);

        // 左上高光 / 右下阴影
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, BORDER_LIGHT);
        graphics.fill(x + 1, y + 1, x + 2, y + height - 1, BORDER_LIGHT);
        graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, BORDER_DARK);
        graphics.fill(x + width - 2, y + 2, x + width - 1, y + height - 2, BORDER_DARK);
    }

    /** 直接画原版槽位贴图，和原版容器界面完全一致。 */
    public static void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.blitSprite(SLOT_SPRITE, x, y, 18, 18);
    }

    /** 竖向进度条（从下往上填充）。 */
    public static void drawVerticalBar(GuiGraphics graphics, int x, int y, int width, int height,
                                       float ratio, int color, int colorDark) {
        float clamped = Math.max(0.0F, Math.min(1.0F, ratio));
        graphics.fill(x, y, x + width, y + height, BORDER);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF2A2A2A);

        int fillHeight = (int) ((height - 2) * clamped);
        if (fillHeight > 0) {
            int top = y + height - 1 - fillHeight;
            graphics.fill(x + 1, top, x + width - 1, y + height - 1, color);
            graphics.fill(x + 1, top, x + 2, y + height - 1, colorDark);
        }
    }

    /** 横向进度条（从左往右填充）。 */
    public static void drawHorizontalBar(GuiGraphics graphics, int x, int y, int width, int height,
                                         float ratio, int color, int colorDark) {
        float clamped = Math.max(0.0F, Math.min(1.0F, ratio));
        graphics.fill(x, y, x + width, y + height, BORDER);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF2A2A2A);

        int fillWidth = (int) ((width - 2) * clamped);
        if (fillWidth > 0) {
            graphics.fill(x + 1, y + 1, x + 1 + fillWidth, y + height - 1, color);
            graphics.fill(x + 1, y + 1, x + 1 + fillWidth, y + 2, colorDark);
        }
    }

    private IfPanel() {
    }
}
