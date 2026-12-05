package com.ifmore.machine.client;

import com.ifmore.machine.machine.IndustrialFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * 工业熔炉界面。
 *
 * <p>为了不依赖任何贴图，这里直接用色块画出背景、槽位、能量条和进度条，
 * 你可以随时换成自己的 PNG 贴图（见 README）。
 */
public class IndustrialFurnaceScreen extends AbstractContainerScreen<IndustrialFurnaceMenu> {

    private static final int PANEL_BG = 0xFF2B2B2B;
    private static final int PANEL_BORDER = 0xFF6E6E6E;
    private static final int SLOT_BG = 0xFF8B8B8B;
    private static final int SLOT_INNER = 0xFF373737;
    private static final int BAR_BG = 0xFF141414;
    private static final int ENERGY_COLOR = 0xFF37D15B;
    private static final int PROGRESS_COLOR = 0xFFFF9A2E;

    private static final int ENERGY_BAR_X = 152;
    private static final int ENERGY_BAR_Y = 17;
    private static final int ENERGY_BAR_WIDTH = 8;
    private static final int ENERGY_BAR_HEIGHT = 52;

    private static final int PROGRESS_BAR_X = 79;
    private static final int PROGRESS_BAR_Y = 34;
    private static final int PROGRESS_BAR_WIDTH = 24;
    private static final int PROGRESS_BAR_HEIGHT = 9;

    public IndustrialFurnaceScreen(IndustrialFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // 主面板
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, PANEL_BG);
        // 边框
        graphics.fill(x, y, x + this.imageWidth, y + 1, PANEL_BORDER);
        graphics.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, PANEL_BORDER);
        graphics.fill(x, y, x + 1, y + this.imageHeight, PANEL_BORDER);
        graphics.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, PANEL_BORDER);

        // 槽位背景
        for (Slot slot : this.menu.slots) {
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, SLOT_BG);
            graphics.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, SLOT_INNER);
        }

        // 能量条
        int energyX = x + ENERGY_BAR_X;
        int energyY = y + ENERGY_BAR_Y;
        graphics.fill(energyX, energyY, energyX + ENERGY_BAR_WIDTH, energyY + ENERGY_BAR_HEIGHT, BAR_BG);

        int energy = this.menu.getEnergyStored();
        int energyCapacity = this.menu.getEnergyCapacity();
        int energyHeight = (int) ((long) ENERGY_BAR_HEIGHT * energy / energyCapacity);
        if (energyHeight > 0) {
            graphics.fill(energyX, energyY + ENERGY_BAR_HEIGHT - energyHeight,
                    energyX + ENERGY_BAR_WIDTH, energyY + ENERGY_BAR_HEIGHT, ENERGY_COLOR);
        }

        // 进度条
        int progressX = x + PROGRESS_BAR_X;
        int progressY = y + PROGRESS_BAR_Y;
        graphics.fill(progressX, progressY, progressX + PROGRESS_BAR_WIDTH, progressY + PROGRESS_BAR_HEIGHT, BAR_BG);

        int progressWidth = (int) ((long) PROGRESS_BAR_WIDTH * this.menu.getProgress() / this.menu.getMaxProgress());
        if (progressWidth > 0) {
            graphics.fill(progressX, progressY, progressX + progressWidth, progressY + PROGRESS_BAR_HEIGHT, PROGRESS_COLOR);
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

        // 鼠标悬停在能量条上时显示具体数值
        int energyX = this.leftPos + ENERGY_BAR_X;
        int energyY = this.topPos + ENERGY_BAR_Y;
        if (mouseX >= energyX && mouseX < energyX + ENERGY_BAR_WIDTH
                && mouseY >= energyY && mouseY < energyY + ENERGY_BAR_HEIGHT) {
            Component tooltip = Component.translatable("gui.ifmoremachine.energy",
                    this.menu.getEnergyStored(), this.menu.getEnergyCapacity());
            graphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
        }
    }
}
