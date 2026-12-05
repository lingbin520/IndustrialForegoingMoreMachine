package com.ifmore.machine.generator;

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

/**
 * 小型低端火力发电机控制器的界面容器。
 *
 * <p>机器本身没有物品槽（不能插插件、也不能放东西），
 * 所以菜单里只有玩家的 36 格背包，数据通过 {@link ContainerData} 同步。
 */
public class LowCombustionMenu extends AbstractContainerMenu {

    private static final int PLAYER_SLOTS = 36;

    private final LowCombustionControllerBlockEntity blockEntity;
    private final ContainerData data;

    public static LowCombustionMenu create(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof LowCombustionControllerBlockEntity controller) {
            return new LowCombustionMenu(containerId, playerInventory, controller, controller.getDataAccess());
        }
        return new LowCombustionMenu(containerId, playerInventory, null, new EmptyData());
    }

    public LowCombustionMenu(int containerId, Inventory playerInventory,
                             LowCombustionControllerBlockEntity blockEntity, ContainerData data) {
        super(MMMenus.LOW_COMBUSTION_CONTROLLER.get(), containerId);
        this.blockEntity = blockEntity;
        this.data = data;
        this.addPlayerSlots(playerInventory);
        this.addDataSlots(data);
    }

    private void addPlayerSlots(Inventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 104 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 162));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();

            // 只有玩家背包，所以在主背包（0-26）和快捷栏（27-35）之间搬家
            if (index < 27) {
                if (!this.moveItemStackTo(stack, 27, PLAYER_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, 27, false)) {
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

    public int getEnergyStored() {
        return data.get(LowCombustionControllerBlockEntity.DATA_ENERGY);
    }

    public int getEnergyCapacity() {
        return Math.max(1, data.get(LowCombustionControllerBlockEntity.DATA_ENERGY_CAPACITY));
    }

    public int getBurnTime() {
        return data.get(LowCombustionControllerBlockEntity.DATA_BURN_TIME);
    }

    public int getBurnTotal() {
        return Math.max(1, data.get(LowCombustionControllerBlockEntity.DATA_BURN_TOTAL));
    }

    public int getGeneration() {
        return data.get(LowCombustionControllerBlockEntity.DATA_GENERATION);
    }

    public int getOutput() {
        return data.get(LowCombustionControllerBlockEntity.DATA_OUTPUT);
    }

    public boolean isFormed() {
        return data.get(LowCombustionControllerBlockEntity.DATA_FORMED) == 1;
    }

    public boolean isBurning() {
        return data.get(LowCombustionControllerBlockEntity.DATA_BURNING) == 1;
    }

    /** 剩余燃烧进度，0..1。 */
    public float getBurnProgress() {
        return (float) getBurnTime() / (float) getBurnTotal();
    }

    private static final class EmptyData implements ContainerData {
        @Override
        public int get(int index) {
            return 0;
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return LowCombustionControllerBlockEntity.DATA_COUNT;
        }
    }
}
