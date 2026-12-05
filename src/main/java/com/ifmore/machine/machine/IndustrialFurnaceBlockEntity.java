package com.ifmore.machine.machine;

import com.ifmore.machine.Config;
import com.ifmore.machine.registry.MMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 工业熔炉的方块实体：用电烧炼物品。
 *
 * <p>它有两格物品栏（输入 / 输出）、一个只进不出的能量缓存（FE），
 * 并且实现了 {@link Container} 和 {@link MenuProvider}，
 * 所以既能被漏斗 / 工业先锋的管道自动化，也能被玩家右键打开。
 */
public class IndustrialFurnaceBlockEntity extends BlockEntity implements Container, MenuProvider {

    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_ENERGY = 2;
    public static final int DATA_ENERGY_CAPACITY = 3;

    /** 两格物品栏。 */
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == SLOT_INPUT;
        }
    };

    /** 能量缓存：只允许外部输入，机器内部自己扣电。 */
    private final MachineEnergyStorage energyStorage =
            new MachineEnergyStorage(Config.FURNACE_ENERGY_CAPACITY.get(), Config.FURNACE_MAX_RECEIVE.get());

    private int progress;
    private int lastEnergySent;

    /** 同步到客户端界面的数据。 */
    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> getMaxProgress();
                case DATA_ENERGY -> energyStorage.getEnergyStored();
                case DATA_ENERGY_CAPACITY -> energyStorage.getMaxEnergyStored();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == DATA_PROGRESS) {
                progress = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public IndustrialFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(MMBlockEntities.INDUSTRIAL_FURNACE.get(), pos, state);
    }

    // ------------------------------------------------------------------
    // 服务端逻辑
    // ------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, IndustrialFurnaceBlockEntity blockEntity) {
        blockEntity.tick(level);
    }

    private void tick(Level level) {
        boolean dirty = false;

        ItemStack input = inventory.getStackInSlot(SLOT_INPUT);

        if (input.isEmpty()) {
            if (progress != 0) {
                progress = 0;
                dirty = true;
            }
        } else {
            SmeltingRecipe recipe = findRecipe(level, input);
            if (recipe == null) {
                if (progress != 0) {
                    progress = 0;
                    dirty = true;
                }
            } else {
                int energyPerTick = Config.FURNACE_ENERGY_PER_TICK.get();
                if (energyStorage.getEnergyStored() >= energyPerTick) {
                    energyStorage.consume(energyPerTick);
                    progress++;
                    dirty = true;

                    if (progress >= getMaxProgress()) {
                        ItemStack result = recipe.getResultItem(level.registryAccess());
                        if (canOutput(result)) {
                            pushOutput(result);
                            inventory.extractItem(SLOT_INPUT, 1, false);
                            progress = 0;
                        } else {
                            // 输出格满了：停在最后一步，等玩家腾出空间
                            progress = getMaxProgress() - 1;
                        }
                    }
                }
            }
        }

        if (dirty) {
            setChanged();
        }

        // 能量变化比较频繁，单独节流，避免每 tick 都发方块更新
        int energy = energyStorage.getEnergyStored();
        if (energy != lastEnergySent) {
            lastEnergySent = energy;
            setChanged();
        }
    }

    @Nullable
    private static SmeltingRecipe findRecipe(Level level, ItemStack input) {
        Optional<RecipeHolder<SmeltingRecipe>> holder = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level);
        return holder.map(RecipeHolder::value).orElse(null);
    }

    private boolean canOutput(ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }
        ItemStack output = inventory.getStackInSlot(SLOT_OUTPUT);
        if (output.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(output, result)) {
            return false;
        }
        return output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void pushOutput(ItemStack result) {
        ItemStack output = inventory.getStackInSlot(SLOT_OUTPUT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(SLOT_OUTPUT, result.copy());
        } else {
            ItemStack grown = output.copy();
            grown.grow(result.getCount());
            inventory.setStackInSlot(SLOT_OUTPUT, grown);
        }
    }

    public int getMaxProgress() {
        return Config.FURNACE_SMELTING_TIME.get();
    }

    // ------------------------------------------------------------------
    // 能力 / 界面
    // ------------------------------------------------------------------

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public EnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.ifmoremachine.industrial_furnace");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new IndustrialFurnaceMenu(containerId, playerInventory, this, dataAccess);
    }

    // ------------------------------------------------------------------
    // Container 实现（漏斗、管道、掉落物都靠它）
    // ------------------------------------------------------------------

    @Override
    public int getContainerSize() {
        return inventory.getSlots();
    }

    @Override
    public boolean isEmpty() {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return inventory.getStackInSlot(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return inventory.extractItem(slot, amount, false);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = inventory.getStackInSlot(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return inventory.extractItem(slot, stack.getCount(), false);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        inventory.setStackInSlot(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    // ------------------------------------------------------------------
    // 存档
    // ------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("Energy", energyStorage.getEnergyStored());
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        energyStorage.setEnergyStored(tag.getInt("Energy"));
        progress = tag.getInt("Progress");
        lastEnergySent = energyStorage.getEnergyStored();
    }

    /**
     * 只进不出的能量缓存。{@link EnergyStorage} 自带的 extractEnergy 会受 maxExtract 限制，
     * 所以机器内部消耗单独用 {@link #consume(int)} 直接扣内部电量。
     */
    private static final class MachineEnergyStorage extends EnergyStorage {

        MachineEnergyStorage(int capacity, int maxReceive) {
            super(capacity, maxReceive, 0, 0);
        }

        /** 机器内部消耗，返回实际扣掉的电量。 */
        int consume(int amount) {
            int used = Math.min(amount, this.energy);
            if (used > 0) {
                this.energy -= used;
            }
            return used;
        }

        void setEnergyStored(int amount) {
            this.energy = Math.max(0, Math.min(amount, this.capacity));
        }
    }
}
