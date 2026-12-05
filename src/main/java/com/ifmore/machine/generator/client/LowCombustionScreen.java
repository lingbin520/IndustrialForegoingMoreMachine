package com.ifmore.machine.generator.client;

import com.ifmore.machine.generator.LowCombustionMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * 小型低端火力发电机的界面。
 *
 * <p>配色和排版模仿工业先锋的机器界面：深灰面板、左侧竖向能量条与燃烧进度条、
 * 右侧显示发电数据。整个界面是代码绘制的，不依赖贴图。
 */
public class LowCombustionScreen extends AbstractContainerScreen<LowCombustionMenu> {

    private static final int PANEL_BG = 0xFF23232B;
    private static final int PANEL_INNER = 0xFF2E2E38;
    private static final int PANEL_BORDER = 0xFF57576A;
    private static final int SLOT_BG = 0xFF6E6E80;
    private static final int SLOT_INNER = 0xFF1B1B22;
    private static final int BAR_BG = 0xFF121216;
    private static final int ENERGY_COLOR = 0xFF39D16A;
    private static final int ENERGY_COLOR_DARK = 0xFF1E7A3C;
    private static final int PROGRESS_COLOR = 0xFFFF9A2E;
    private static final int TEXT_COLOR = 0xFFE6E6F0;
    private static final int TEXT_DIM = 0xFF9A9AAE;

    private static final int ENERGY_X = 14;
    private static final int ENERGY_Y = 18;
    private static final int ENERGY_WIDTH = 16;
    private static final int ENERGY_HEIGHT = 58;

    private static final int PROGRESS_X = 34;
    private static final int PROGRESS_Y = 18;
    private static final int PROGRESS_WIDTH = 8;
    private static final int PROGRESS_HEIGHT = 58;

    public LowCombustionScreen(LowCombustionMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 186;
        this.inventoryLabelY = 93;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // 面板与边框
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, PANEL_BG);
        graphics.fill(x + 1, y + 1, x + this.imageWidth - 1, y + this.imageHeight - 1, PANEL_INNER);
        graphics.fill(x, y, x + this.imageWidth, y + 1, PANEL_BORDER);
        graphics.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, PANEL_BORDER);
        graphics.fill(x, y, x + 1, y + this.imageHeight, PANEL_BORDER);
        graphics.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, PANEL_BORDER);

        // 玩家背包槽位背景
        for (Slot slot : this.menu.slots) {
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, SLOT_BG);
            graphics.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, SLOT_INNER);
        }

        // 能量条
        int energyX = x + ENERGY_X;
        int energyY = y + ENERGY_Y;
        graphics.fill(energyX, energyY, energyX + ENERGY_WIDTH, energyY + ENERGY_HEIGHT, BAR_BG);
        int energyHeight = (int) ((long) ENERGY_HEIGHT * this.menu.getEnergyStored() / this.menu.getEnergyCapacity());
        if (energyHeight > 0) {
            graphics.fill(energyX, energyY + ENERGY_HEIGHT - energyHeight,
                    energyX + ENERGY_WIDTH, energyY + ENERGY_HEIGHT, ENERGY_COLOR);
            graphics.fill(energyX, energyY + ENERGY_HEIGHT - energyHeight,
                    energyX + 2, energyY + ENERGY_HEIGHT, ENERGY_COLOR_DARK);
        }

        // 燃烧进度条（从下往上退）
        int progressX = x + PROGRESS_X;
        int progressY = y + PROGRESS_Y;
        graphics.fill(progressX, progressY, progressX + PROGRESS_WIDTH, progressY + PROGRESS_HEIGHT, BAR_BG);
        int progressHeight = (int) (PROGRESS_HEIGHT * this.menu.getBurnProgress());
        if (progressHeight > 0) {
            graphics.fill(progressX, progressY + PROGRESS_HEIGHT - progressHeight,
                    progressX + PROGRESS_WIDTH, progressY + PROGRESS_HEIGHT, PROGRESS_COLOR);
        }

        // 右侧发电数据
        int textX = x + 50;
        int textY = y + 20;
        int line = 11;

        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.generation", this.menu.getGeneration())
                        .getString(),
                textX, textY, TEXT_COLOR, false);
        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.output", this.menu.getOutput())
                        .getString(),
                textX, textY + line, TEXT_COLOR, false);
        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.energy",
                        this.menu.getEnergyStored(), this.menu.getEnergyCapacity()).getString(),
                textX, textY + line * 2, TEXT_COLOR, false);

        Component status = !this.menu.isFormed()
                ? Component.translatable("gui.ifmoremachine.low_combustion.status_unformed")
                : this.menu.isBurning()
                ? Component.translatable("gui.ifmoremachine.low_combustion.status_burning")
                : Component.translatable("gui.ifmoremachine.low_combustion.status_idle");
        graphics.drawString(this.font, status.getString(), textX, textY + line * 3,
                this.menu.isBurning() ? 0xFFFFC46B : TEXT_DIM, false);

        if (this.menu.isBurning()) {
            float seconds = this.menu.getBurnTime() / 20.0F;
            graphics.drawString(this.font,
                    Component.translatable("gui.ifmoremachine.low_combustion.remaining",
                            String.format("%.1f", seconds)).getString(),
                    textX, textY + line * 4, TEXT_DIM, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);

        int energyX = this.leftPos + ENERGY_X;
        int energyY = this.topPos + ENERGY_Y;
        if (mouseX >= energyX && mouseX < energyX + ENERGY_WIDTH
                && mouseY >= energyY && mouseY < energyY + ENERGY_HEIGHT) {
            graphics.renderTooltip(this.font,
                    Component.translatable("gui.ifmoremachine.low_combustion.energy",
                            this.menu.getEnergyStored(), this.menu.getEnergyCapacity()),
                    mouseX, mouseY);
        }
    }
}
