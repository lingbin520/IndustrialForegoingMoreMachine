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

    /** 能量条：亮红填充 + 暗红空槽。 */
    public static final int ENERGY = 0xFFDE0000;
    public static final int ENERGY_EMPTY = 0xFF370C0C;

    /** 进度条：青色填充 + 暗青空槽。 */
    public static final int PROGRESS = 0xFF159696;
    public static final int PROGRESS_EMPTY = 0xFF0E6666;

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

    /**
     * 竖向的“工业先锋式”液柱条：灰色斜面外框 + 内凹深色底 + 圆柱高光 + 1px 横向条纹。
     *
     * @param fillColor  充满时的亮色
     * @param emptyColor 空的部分的暗色（一般同色系的深色）
     */
    public static void drawVerticalBar(GuiGraphics graphics, int x, int y, int width, int height,
                                       float ratio, int fillColor, int emptyColor) {
        float clamped = Math.max(0.0F, Math.min(1.0F, ratio));

        // 外框：浅灰 + 右下阴影
        graphics.fill(x, y, x + width, y + height, 0xFFC6C6C6);
        graphics.fill(x + width - 1, y, x + width, y + height, 0xFF999999);
        graphics.fill(x, y + height - 1, x + width, y + height, 0xFF999999);

        // 内凹斜边：左上暗、右下亮
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + 2, y + height - 1, 0xFF373737);
        graphics.fill(x + width - 2, y + 1, x + width - 1, y + height - 1, 0xFFFFFFFF);
        graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, 0xFFFFFFFF);

        int innerX = x + 2;
        int innerY = y + 2;
        int innerWidth = width - 4;
        int innerHeight = height - 4;
        if (innerWidth <= 0 || innerHeight <= 0) {
            return;
        }

        int fillRows = Math.round(innerHeight * clamped);
        int fillTop = innerY + innerHeight - fillRows;

        // 圆柱渐变的横向分带权重（边缘暗、中间亮）
        float[] zones = {0.60F, 0.74F, 0.86F, 1.0F, 0.9F, 0.78F, 0.66F};

        for (int row = 0; row < innerHeight; row++) {
            int py = innerY + row;
            boolean filled = py >= fillTop;
            int base = filled ? fillColor : emptyColor;
            // 每隔 1px 一条更暗的条纹，做出扫描线质感
            boolean stripe = (row & 1) == 0;
            if (stripe) {
                base = scale(base, 0.78F);
            }

            for (int zone = 0; zone < zones.length; zone++) {
                int zx = innerX + innerWidth * zone / zones.length;
                int zxEnd = innerX + innerWidth * (zone + 1) / zones.length;
                if (zxEnd > zx) {
                    graphics.fill(zx, py, zxEnd, py + 1, scale(base, zones[zone]));
                }
            }
        }
    }

    /**
     * 流体罐：和液柱条同样的斜面外框，内部直接贴流体的动态贴图（带缓慢下流偏移），
     * 再叠几道水平的液位刻度线。
     */
    public static void drawFluidBar(GuiGraphics graphics, int x, int y, int width, int height,
                                    float ratio, net.neoforged.neoforge.fluids.FluidStack fluid) {
        float clamped = Math.max(0.0F, Math.min(1.0F, ratio));

        // 外框
        graphics.fill(x, y, x + width, y + height, 0xFFC6C6C6);
        graphics.fill(x + width - 1, y, x + width, y + height, 0xFF999999);
        graphics.fill(x, y + height - 1, x + width, y + height, 0xFF999999);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + 2, y + height - 1, 0xFF373737);
        graphics.fill(x + width - 2, y + 1, x + width - 1, y + height - 1, 0xFFFFFFFF);
        graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, 0xFFFFFFFF);

        int innerX = x + 2;
        int innerY = y + 2;
        int innerWidth = width - 4;
        int innerHeight = height - 4;
        if (innerWidth <= 0 || innerHeight <= 0) {
            return;
        }

        // 空槽底色（浅灰内凹）
        graphics.fill(innerX, innerY, innerX + innerWidth, innerY + innerHeight, 0xFFA8A8A8);

        if (!fluid.isEmpty() && clamped > 0.0F) {
            int fillHeight = Math.round(innerHeight * clamped);
            int fillTop = innerY + innerHeight - fillHeight;

            net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions extensions =
                    net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.of(fluid.getFluid());
            net.minecraft.resources.ResourceLocation stillTexture = extensions.getStillTexture();
            if (stillTexture != null) {
                net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = net.minecraft.client.Minecraft
                        .getInstance()
                        .getTextureAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)
                        .apply(stillTexture);

                int tint = extensions.getTintColor();
                float alpha = ((tint >>> 24) & 0xFF) / 255.0F;
                if (alpha == 0.0F) {
                    alpha = 1.0F;
                }
                float red = ((tint >> 16) & 0xFF) / 255.0F;
                float green = ((tint >> 8) & 0xFF) / 255.0F;
                float blue = (tint & 0xFF) / 255.0F;

                graphics.enableScissor(innerX, fillTop, innerX + innerWidth, innerY + innerHeight);
                // 缓慢向下滚动，配合贴图自带的帧动画做出流动感
                int scroll = (int) ((net.minecraft.Util.getMillis() / 90L) % 16L);
                for (int tileY = fillTop - 16; tileY < innerY + innerHeight; tileY += 16) {
                    for (int tileX = innerX; tileX < innerX + innerWidth; tileX += 16) {
                        graphics.blit(tileX, tileY + scroll, 0, 16, 16, sprite, red, green, blue, alpha);
                    }
                }
                graphics.disableScissor();
            }
        }

        // 液位刻度线
        for (int lineY = innerY + 8; lineY < innerY + innerHeight; lineY += 8) {
            graphics.fill(innerX + 2, lineY, innerX + innerWidth - 2, lineY + 1, 0x55000000);
        }
    }

    /** 按比例缩放 RGB（alpha 不变）。 */
    private static int scale(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, Math.round(((argb >> 16) & 0xFF) * factor));
        int g = Math.min(255, Math.round(((argb >> 8) & 0xFF) * factor));
        int b = Math.min(255, Math.round((argb & 0xFF) * factor));
        return (a << 24) | (r << 16) | (g << 8) | b;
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
