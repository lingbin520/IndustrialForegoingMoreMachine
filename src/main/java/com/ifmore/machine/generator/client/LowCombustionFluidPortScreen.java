package com.ifmore.machine.generator.client;

import com.ifmore.machine.client.IfMachineScreen;
import com.ifmore.machine.client.IfPanel;
import com.ifmore.machine.generator.LowCombustionFluidPortMenu;
import com.ifmore.machine.generator.LowCombustionPortBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 低端流体输入口的界面：左边 4 B 流体罐，中间放桶倒流体。
 */
public class LowCombustionFluidPortScreen extends IfMachineScreen<LowCombustionFluidPortMenu> {

    private static final int TANK_X = 20;
    private static final int TANK_Y = 20;
    private static final int TANK_WIDTH = 14;
    private static final int TANK_HEIGHT = 48;

    public LowCombustionFluidPortScreen(LowCombustionFluidPortMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int x, int y, float partialTick, int mouseX, int mouseY) {
        renderCenteredTitle(graphics);

        LowCombustionPortBlockEntity blockEntity = this.menu.getBlockEntity();
        FluidStack fluid = blockEntity == null ? FluidStack.EMPTY : blockEntity.getFluidTank().getFluid();
        int capacity = blockEntity == null ? LowCombustionPortBlockEntity.FLUID_CAPACITY
                : blockEntity.getFluidTank().getCapacity();
        int amount = fluid.getAmount();

        float ratio = capacity <= 0 ? 0.0F : (float) amount / (float) capacity;
        IfPanel.drawVerticalBar(graphics, x + TANK_X, y + TANK_Y, TANK_WIDTH, TANK_HEIGHT,
                ratio, 0xFF3A84D6, 0xFF245688);

        String name = fluid.isEmpty()
                ? Component.translatable("gui.ifmoremachine.low_combustion.tank_empty").getString()
                : fluid.getHoverName().getString();
        graphics.drawString(this.font, name, x + 80, y + 20, IfPanel.TEXT, false);
        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.tank_amount", amount, capacity).getString(),
                x + 80, y + 31, IfPanel.TEXT, false);

        graphics.drawString(this.font,
                Component.translatable("gui.ifmoremachine.low_combustion.fluid_port_hint").getString(),
                x + 8, y + 56, IfPanel.TEXT_DIM, false);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);

        int tankX = this.leftPos + TANK_X;
        int tankY = this.topPos + TANK_Y;
        if (mouseX >= tankX && mouseX < tankX + TANK_WIDTH
                && mouseY >= tankY && mouseY < tankY + TANK_HEIGHT) {
            LowCombustionPortBlockEntity blockEntity = this.menu.getBlockEntity();
            if (blockEntity != null) {
                FluidStack fluid = blockEntity.getFluidTank().getFluid();
                Component tooltip = fluid.isEmpty()
                        ? Component.translatable("gui.ifmoremachine.low_combustion.tank_empty")
                        : fluid.getHoverName();
                graphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
            }
        }
    }
}
