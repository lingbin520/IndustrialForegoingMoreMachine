package com.ifmore.machine.generator.client;

import com.ifmore.machine.client.IfMachineScreen;
import com.ifmore.machine.generator.LowCombustionItemPortMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * 低端物品输入口的界面：4 格 × 64 个物品。
 */
public class LowCombustionItemPortScreen extends IfMachineScreen<LowCombustionItemPortMenu> {

    public LowCombustionItemPortScreen(LowCombustionItemPortMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int x, int y, float partialTick, int mouseX, int mouseY) {
        renderCenteredTitle(graphics);
        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.item_port_hint").getString(),
                x + 8, y + 56, com.ifmore.machine.client.IfPanel.TEXT_DIM, false);
    }
}
