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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * 低端物品输入口的界面：4 格，每格 64 个，外加玩家背包。
 */
public class LowCombustionItemPortMenu extends AbstractContainerMenu {

    private static final int MACHINE_SLOTS = LowCombustionPortBlockEntity.ITEM_SLOTS;
    private static final int PLAYER_SLOTS = 36;

    private final LowCombustionPortBlockEntity blockEntity;

    public static LowCombustionItemPortMenu create(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof LowCombustionPortBlockEntity port) {
            return new LowCombustionItemPortMenu(containerId, playerInventory, port);
        }
        return new LowCombustionItemPortMenu(containerId, playerInventory, null);
    }

    public LowCombustionItemPortMenu(int containerId, Inventory playerInventory, LowCombustionPortBlockEntity blockEntity) {
        super(MMMenus.LOW_COMBUSTION_ITEM_PORT.get(), containerId);
        this.blockEntity = blockEntity;

        ItemStackHandler inventory = blockEntity == null ? new ItemStackHandler(MACHINE_SLOTS) : blockEntity.getInventory();
        // 4 格按 2×2 居中摆放
        this.addSlot(new SlotItemHandler(inventory, 0, 71, 25));
        this.addSlot(new SlotItemHandler(inventory, 1, 89, 25));
        this.addSlot(new SlotItemHandler(inventory, 2, 71, 43));
        this.addSlot(new SlotItemHandler(inventory, 3, 89, 43));

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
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
                if (!this.moveItemStackTo(stack, MACHINE_SLOTS, MACHINE_SLOTS + PLAYER_SLOTS, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, MACHINE_SLOTS, false)) {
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
