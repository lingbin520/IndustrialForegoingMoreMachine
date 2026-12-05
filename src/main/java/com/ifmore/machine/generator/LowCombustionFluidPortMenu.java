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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 低端流体输入口的界面。
 *
 * <p>左边是 4 B 的流体罐，中间一个容器槽：放一桶岩浆 / 生物燃料进去，
 * 会把流体倒进罐子、空桶留回槽里；反过来放空桶也能从罐子里接流体。
 * 真正处理桶的逻辑在 {@link LowCombustionPortBlockEntity#fluidTick} 里，每 tick 执行。
 */
public class LowCombustionFluidPortMenu extends AbstractContainerMenu {

    private static final int MACHINE_SLOTS = 2;
    private static final int PLAYER_SLOTS = 36;

    @Nullable
    private final LowCombustionPortBlockEntity blockEntity;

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
