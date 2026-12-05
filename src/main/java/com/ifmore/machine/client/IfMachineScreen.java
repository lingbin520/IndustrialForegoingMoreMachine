package com.ifmore.machine.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/**
 * 所有机器界面共用的底板：工业先锋风格的浅灰面板、槽位背景、居中标题。
 */
public abstract class IfMachineScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {

    protected IfMachineScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 74;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        IfPanel.drawPanel(graphics, x, y, this.imageWidth, this.imageHeight);

        for (Slot slot : this.menu.slots) {
            IfPanel.drawSlot(graphics, x + slot.x - 1, y + slot.y - 1);
        }

        renderContent(graphics, x, y, partialTick, mouseX, mouseY);
    }

    /** 子类绘制中间的内容（能量条、文字等）。 */
    protected abstract void renderContent(GuiGraphics graphics, int x, int y, float partialTick, int mouseX, int mouseY);

    protected void renderCenteredTitle(GuiGraphics graphics) {
        int x = this.leftPos + (this.imageWidth - this.font.width(this.title)) / 2;
        graphics.drawString(this.font, this.title, x, this.topPos + 6, IfPanel.TEXT, false);
    }

    /** 只画玩家背包标题；机器标题由 {@link #renderCenteredTitle} 居中绘制，避免和原版重复画两次。 */
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY,
                IfPanel.TEXT, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
