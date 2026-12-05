package com.ifmore.machine.generator;

import com.ifmore.machine.registry.MMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * 三种端口共用的方块实体。
 *
 * <p>它同时持有能量缓存、物品栏和流体罐，但只会对外暴露与自身端口类型匹配的那一种能力：
 * 能量口只能输出电、物品口只能存物品、流体口只能存流体。
 */
public class LowCombustionPortBlockEntity extends BlockEntity implements Container, MenuProvider {

    /** 能量输出口缓存上限。 */
    public static final int ENERGY_CAPACITY = 10_000;
    /** 能量输出口每 tick 的对外输出上限。 */
    public static final int ENERGY_OUTPUT = 256;
    /** 物品输入口的格数。 */
    public static final int ITEM_SLOTS = 4;
    /** 每一格最多存放的物品数量。 */
    public static final int ITEM_SLOT_LIMIT = 64;
    /** 流体输入口的缓存上限（4 B）。 */
    public static final int FLUID_CAPACITY = 4_000;

    private final PortEnergyStorage energyStorage = new PortEnergyStorage(ENERGY_CAPACITY);

    private final ItemStackHandler inventory = new ItemStackHandler(ITEM_SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return ITEM_SLOT_LIMIT;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final FluidTank fluidTank = new FluidTank(FLUID_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide) {
                // 让客户端方块实体也拿到最新的流体，界面才能显示
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
            }
        }
    };

    public LowCombustionPortBlockEntity(BlockPos pos, BlockState state) {
        super(MMBlockEntities.LOW_COMBUSTION_PORT.get(), pos, state);
    }

    public LowCombustionPortType getPortType() {
        return getBlockState().getBlock() instanceof LowCombustionPortBlock port
                ? port.getPortType()
                : LowCombustionPortType.ENERGY;
    }

    // ------------------------------------------------------------------
    // 能力（只有对应类型的端口才会暴露）
    // ------------------------------------------------------------------

    @Nullable
    public IEnergyStorage getEnergyCapability() {
        return getPortType() == LowCombustionPortType.ENERGY ? energyStorage : null;
    }

    @Nullable
    public IItemHandler getItemCapability() {
        return getPortType() == LowCombustionPortType.ITEM ? inventory : null;
    }

    @Nullable
    public IFluidHandler getFluidCapability() {
        return getPortType() == LowCombustionPortType.FLUID ? fluidTank : null;
    }

    // ------------------------------------------------------------------
    // 供控制器使用的内部接口
    // ------------------------------------------------------------------

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public FluidTank getFluidTank() {
        return fluidTank;
    }

    public EnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }

    public int getMaxEnergyStored() {
        return energyStorage.getMaxEnergyStored();
    }

    /** 是否还能再塞进去 {@code amount} FE。 */
    public boolean canAcceptEnergy(int amount) {
        return energyStorage.getEnergyStored() + amount <= energyStorage.getMaxEnergyStored();
    }

    /** 由控制器调用，往缓存里加电。 */
    public int addEnergy(int amount) {
        return energyStorage.addInternal(amount);
    }

    // ------------------------------------------------------------------
    // 界面（物品口 / 流体口可以右键打开，手动放入燃料）
    // ------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return switch (getPortType()) {
            case ITEM -> new LowCombustionItemPortMenu(containerId, playerInventory, this);
            case FLUID -> new LowCombustionFluidPortMenu(containerId, playerInventory, this);
            default -> null;
        };
    }

    // ------------------------------------------------------------------
    // 每 tick 把能量往外送
    // ------------------------------------------------------------------

    public static void energyTick(Level level, BlockPos pos, BlockState state, LowCombustionPortBlockEntity blockEntity) {
        if (blockEntity.getPortType() != LowCombustionPortType.ENERGY) {
            return;
        }

        int budget = blockEntity.energyStorage.extractInternal(ENERGY_OUTPUT);
        if (budget <= 0) {
            return;
        }

        int remaining = budget;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    pos.relative(direction), direction.getOpposite());
            if (target == null) {
                continue;
            }
            int accepted = target.receiveEnergy(remaining, false);
            if (accepted > 0) {
                remaining -= accepted;
            }
        }

        if (remaining != budget) {
            // 送出去了一部分，剩余的电先放回缓存
            blockEntity.energyStorage.addInternal(remaining);
            blockEntity.setChanged();
        } else if (remaining > 0) {
            // 一个都没送出去：电必须原样放回，否则缓存永远填不满
            blockEntity.energyStorage.addInternal(remaining);
        }
    }

    // ------------------------------------------------------------------
    // 流体口：每 tick 检查容器槽，把桶里的流体倒进罐子 / 用罐子装满桶
    // ------------------------------------------------------------------

    private ItemStack lastFluidContainer = ItemStack.EMPTY;

    public static void fluidTick(Level level, BlockPos pos, BlockState state, LowCombustionPortBlockEntity blockEntity) {
        if (level.isClientSide || blockEntity.getPortType() != LowCombustionPortType.FLUID) {
            return;
        }
        blockEntity.processFluidContainer();
    }

    private void processFluidContainer() {
        ItemStack stack = inventory.getStackInSlot(0);
        if (stack == lastFluidContainer) {
            return;
        }
        lastFluidContainer = stack;
        if (stack.isEmpty() || stack.getCount() != 1) {
            return;
        }

        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null) {
            return;
        }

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
            // 罐子 -> 空容器
            FluidStack available = fluidTank.getFluid();
            int filled = handler.fill(available.copy(), IFluidHandler.FluidAction.SIMULATE);
            if (filled > 0) {
                handler.fill(available.copyWithAmount(filled), IFluidHandler.FluidAction.EXECUTE);
                fluidTank.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                changed = true;
            }
        }

        if (changed) {
            ItemStack container = handler.getContainer();
            inventory.setStackInSlot(0, container.isEmpty() ? ItemStack.EMPTY : container);
            lastFluidContainer = inventory.getStackInSlot(0);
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
        fluidTank.writeToNBT(registries, tag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        energyStorage.setInternal(tag.getInt("Energy"));
        fluidTank.readFromNBT(registries, tag);
    }

    // ------------------------------------------------------------------
    // Container：主要是为了方块被破坏时掉落物品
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
        return stack.isEmpty() ? ItemStack.EMPTY : inventory.extractItem(slot, stack.getCount(), false);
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

    /**
     * 只允许内部（控制器 / 自己往外送电）操作的储能实现：
     * 外部既不能输入也不能直接抽取，只能通过 {@code extractEnergy} 的 256 FE/t 出口。
     */
    private static final class PortEnergyStorage extends EnergyStorage {

        PortEnergyStorage(int capacity) {
            super(capacity, 0, LowCombustionPortBlockEntity.ENERGY_OUTPUT, 0);
        }

        int addInternal(int amount) {
            int accepted = Math.min(amount, this.capacity - this.energy);
            if (accepted > 0) {
                this.energy += accepted;
            }
            return accepted;
        }

        int extractInternal(int amount) {
            int extracted = Math.min(amount, this.energy);
            if (extracted > 0) {
                this.energy -= extracted;
            }
            return extracted;
        }

        void setInternal(int amount) {
            this.energy = Math.max(0, Math.min(amount, this.capacity));
        }
    }
}
