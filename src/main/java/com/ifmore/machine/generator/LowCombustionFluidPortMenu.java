package com.ifmore.machine.generator;

import com.ifmore.machine.registry.MMMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 低端流体输入口的界面。
 *
 * <p>左边是 4 B 的流体罐，中间一个容器槽：放一桶岩浆 / 生物燃料进去，
 * 会把流体倒进罐子、空桶留回槽里；反过来放空桶也能从罐子里接流体。
 */
public class LowCombustionFluidPortMenu extends AbstractContainerMenu {

    private static final int MACHINE_SLOTS = 2;
    private static final int PLAYER_SLOTS = 36;

    @Nullable
    private final LowCombustionPortBlockEntity blockEntity;
    private boolean processing;

    public static LowCombustionFluidPortMenu create(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof LowCombustionPortBlockEntity port) {
            return new LowCombustionFluidPortMenu(containerId, playerInventory, port);
        }
        return new LowCombustionFluidPortMenu(containerId, playerInventory, null);
    }

    public LowCombustionFluidPortMenu(int containerId, Inventory playerInventory, @Nullable LowCombustionPortBlockEntity blockEntity) {
        super(MMMenus.LOW_COMBUSTION_FLUID_PORT.get(), containerId);
        this.blockEntity = blockEntity;

        ItemStackHandler inventory = blockEntity == null ? new ItemStackHandler(MACHINE_SLOTS) : blockEntity.getInventory();

        // 容器输入槽：只接受带流体能力的物品（桶、胶囊等）
        this.addSlot(new SlotItemHandler(inventory, 0, 52, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
            }
        });
        // 处理后的容器输出槽
        this.addSlot(new SlotItemHandler(inventory, 1, 52, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
    }

    @Nullable
    public LowCombustionPortBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (processing || blockEntity == null) {
            return;
        }
        if (blockEntity.getLevel() == null || blockEntity.getLevel().isClientSide) {
            return;
        }
        processContainerSlot();
    }

    /**
     * 处理容器槽：把容器里的流体倒进罐子，或者用罐子里的流体装满容器。
     * 为了不弄丢物品，一次只处理 1 个容器。
     */
    private void processContainerSlot() {
        Slot input = this.slots.get(0);
        ItemStack stack = input.getItem();
        if (stack.isEmpty() || stack.getCount() != 1) {
            return;
        }

        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null) {
            return;
        }

        FluidTank fluidTank = blockEntity.getFluidTank();
        processing = true;
        try {
            boolean changed = false;
            FluidStack containerFluid = handler.getFluidInTank(0);

            if (!containerFluid.isEmpty()) {
                // 容器 -> 罐子
                int space = fluidTank.getCapacity() - fluidTank.getFluidAmount();
                if (space > 0) {
                    FluidStack drained = handler.drain(Math.min(space, containerFluid.getAmount()),
                            IFluidHandler.FluidAction.SIMULATE);
                    if (!drained.isEmpty()) {
                        int filled = fluidTank.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                        if (filled > 0) {
                            handler.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                            changed = true;
                        }
                    }
                }
            } else if (!fluidTank.getFluid().isEmpty()) {
                // 罐子 -> 容器（空桶接流体）
                FluidStack available = fluidTank.getFluid();
                int filled = handler.fill(available.copy(), IFluidHandler.FluidAction.SIMULATE);
                if (filled > 0) {
                    handler.fill(available.copyWithAmount(filled), IFluidHandler.FluidAction.EXECUTE);
                    fluidTank.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                    changed = true;
                }
            }

            if (changed) {
                ItemStack containerStack = handler.getContainer();
                input.set(containerStack.isEmpty() ? ItemStack.EMPTY : containerStack);
            }
        } finally {
            processing = false;
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();

            if (index < MACHINE_SLOTS) {
                if (!this.moveItemStackTo(stack, MACHINE_SLOTS, MACHINE_SLOTS + PLAYER_SLOTS, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity == null) {
            return false;
        }
        return Container.stillValidBlockEntity(blockEntity, player);
    }
}
