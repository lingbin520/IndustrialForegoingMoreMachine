package com.ifmore.machine.machine;

import com.ifmore.machine.registry.MMMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * 工业熔炉的菜单：服务端负责槽位逻辑，客户端负责界面。
 */
public class IndustrialFurnaceMenu extends AbstractContainerMenu {

    /** 机器自身槽位数量。 */
    private static final int MACHINE_SLOTS = 2;
    /** 玩家背包槽位数量（27 + 9）。 */
    private static final int PLAYER_SLOTS = 36;

    private final IndustrialFurnaceBlockEntity blockEntity;
    private final ContainerData data;

    /** 客户端打开界面时通过这个工厂重建菜单。 */
    public static IndustrialFurnaceMenu create(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof IndustrialFurnaceBlockEntity furnace) {
            return new IndustrialFurnaceMenu(containerId, playerInventory, furnace, furnace.getDataAccess());
        }
        // 理论上不会发生；用空的容器兜底，避免客户端崩溃
        return new IndustrialFurnaceMenu(containerId, playerInventory, null, new SimpleData());
    }

    public IndustrialFurnaceMenu(int containerId, Inventory playerInventory, IndustrialFurnaceBlockEntity blockEntity, ContainerData data) {
        super(MMMenus.INDUSTRIAL_FURNACE.get(), containerId);
        this.blockEntity = blockEntity;
        this.data = data;
        this.addSlots(playerInventory);
        this.addDataSlots(data);
    }

    private void addSlots(Inventory playerInventory) {
        if (blockEntity != null) {
            this.addSlot(new SlotItemHandler(blockEntity.getInventory(), IndustrialFurnaceBlockEntity.SLOT_INPUT, 56, 35));
            this.addSlot(new SlotItemHandler(blockEntity.getInventory(), IndustrialFurnaceBlockEntity.SLOT_OUTPUT, 116, 35) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }

        // 玩家背包 3 行 9 列
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        // 快捷栏
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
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
                // 机器 -> 玩家背包
                if (!this.moveItemStackTo(stack, MACHINE_SLOTS, MACHINE_SLOTS + PLAYER_SLOTS, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // 玩家背包 -> 机器输入槽
                if (!this.moveItemStackTo(stack, IndustrialFurnaceBlockEntity.SLOT_INPUT,
                        IndustrialFurnaceBlockEntity.SLOT_INPUT + 1, false)) {
                    return ItemStack.EMPTY;
                }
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

    public int getProgress() {
        return data.get(IndustrialFurnaceBlockEntity.DATA_PROGRESS);
    }

    public int getMaxProgress() {
        return Math.max(1, data.get(IndustrialFurnaceBlockEntity.DATA_MAX_PROGRESS));
    }

    public int getEnergyStored() {
        return data.get(IndustrialFurnaceBlockEntity.DATA_ENERGY);
    }

    public int getEnergyCapacity() {
        return Math.max(1, data.get(IndustrialFurnaceBlockEntity.DATA_ENERGY_CAPACITY));
    }

    /** 兜底用的空数据。 */
    private static final class SimpleData implements ContainerData {
        @Override
        public int get(int index) {
            return 0;
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 4;
        }
    }
}
