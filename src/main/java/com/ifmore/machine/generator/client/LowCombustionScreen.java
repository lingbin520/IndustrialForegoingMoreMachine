package com.ifmore.machine.generator.client;

import com.ifmore.machine.client.IfMachineScreen;
import com.ifmore.machine.client.IfPanel;
import com.ifmore.machine.generator.LowCombustionMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * 小型低端火力发电机控制器的界面。
 *
 * <p>工业先锋风格：浅灰面板、左侧红色能量条 + 青绿燃烧进度条、右侧发电数据。
 */
public class LowCombustionScreen extends IfMachineScreen<LowCombustionMenu> {

    private static final int ENERGY_X = 18;
    private static final int ENERGY_Y = 20;
    private static final int ENERGY_WIDTH = 14;
    private static final int ENERGY_HEIGHT = 48;

    private static final int PROGRESS_X = 36;
    private static final int PROGRESS_Y = 20;
    private static final int PROGRESS_WIDTH = 8;
    private static final int PROGRESS_HEIGHT = 48;

    private static final int TEXT_X = 56;
    private static final int TEXT_Y = 20;
    private static final int LINE = 11;

    public LowCombustionScreen(LowCombustionMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int x, int y, float partialTick, int mouseX, int mouseY) {
        renderCenteredTitle(graphics);

        // 左侧两条：能量 + 燃烧进度
        float energyRatio = (float) this.menu.getEnergyStored() / (float) this.menu.getEnergyCapacity();
        IfPanel.drawVerticalBar(graphics, x + ENERGY_X, y + ENERGY_Y, ENERGY_WIDTH, ENERGY_HEIGHT,
                energyRatio, IfPanel.ENERGY, IfPanel.ENERGY_DARK);
        IfPanel.drawVerticalBar(graphics, x + PROGRESS_X, y + PROGRESS_Y, PROGRESS_WIDTH, PROGRESS_HEIGHT,
                this.menu.getBurnProgress(), IfPanel.PROGRESS, IfPanel.PROGRESS_DARK);

        // 右侧数据
        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.generation", this.menu.getGeneration())
                        .getString(),
                x + TEXT_X, y + TEXT_Y, IfPanel.TEXT, false);
        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.output", this.menu.getOutput())
                        .getString(),
                x + TEXT_X, y + TEXT_Y + LINE, IfPanel.TEXT, false);
        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.energy",
                        this.menu.getEnergyStored(), this.menu.getEnergyCapacity()).getString(),
                x + TEXT_X, y + TEXT_Y + LINE * 2, IfPanel.TEXT, false);

        Component status;
        int statusColor;
        if (!this.menu.isFormed()) {
            status = Component.translatable("gui.ifmoremachine.low_combustion.status_unformed");
            statusColor = 0xFF9B2C2C;
        } else if (this.menu.isBurning()) {
            status = Component.translatable("gui.ifmoremachine.low_combustion.status_burning");
            statusColor = 0xFF1F6E3A;
        } else {
            status = Component.translatable("gui.ifmoremachine.low_combustion.status_idle");
            statusColor = IfPanel.TEXT_DIM;
        }
        graphics.drawString(this.font, status.getString(), x + TEXT_X, y + TEXT_Y + LINE * 3, statusColor, false);

        if (this.menu.isBurning()) {
            float seconds = this.menu.getBurnTime() / 20.0F;
            graphics.drawString(this.font,
                    Component.translatable("gui.ifmoremachine.low_combustion.remaining",
                            String.format("%.1f", seconds)).getString(),
                    x + TEXT_X, y + TEXT_Y + LINE * 4, IfPanel.TEXT_DIM, false);
        }

        // 分隔线
        graphics.fill(x + 8, y + 74, x + this.imageWidth - 8, y + 75, IfPanel.BORDER);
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

        int progressX = this.leftPos + PROGRESS_X;
        if (mouseX >= progressX && mouseX < progressX + PROGRESS_WIDTH
                && mouseY >= energyY && mouseY < energyY + PROGRESS_HEIGHT) {
            graphics.renderTooltip(this.font,
                    Component.translatable("gui.ifmoremachine.low_combustion.burn_tooltip",
                            String.format("%.1f", this.menu.getBurnTime() / 20.0F)),
                    mouseX, mouseY);
        }
    }
}
