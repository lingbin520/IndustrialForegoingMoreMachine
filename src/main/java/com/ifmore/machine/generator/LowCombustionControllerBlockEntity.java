package com.ifmore.machine.generator;

import com.ifmore.machine.registry.MMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * 小型低端火力发电机控制器。
 *
 * <p>它负责：每 20 tick 校验一次多方块结构、从物品 / 流体端口取燃料、
 * 每 tick 往能量端口里发 250 FE。
 *
 * <p>界面数据全部通过 {@link ContainerData} 的 get/set 双向同步：
 * 服务端写字段，客户端收到 set 后存进同样的字段，再由界面读取。
 */
public class LowCombustionControllerBlockEntity extends BlockEntity implements MenuProvider {

    /** 每 tick 发电量（FE）。 */
    public static final int GENERATION_PER_TICK = 250;

    public static final int DATA_ENERGY = 0;
    public static final int DATA_ENERGY_CAPACITY = 1;
    public static final int DATA_BURN_TIME = 2;
    public static final int DATA_BURN_TOTAL = 3;
    public static final int DATA_GENERATION = 4;
    public static final int DATA_FORMED = 5;
    public static final int DATA_OUTPUT = 6;
    public static final int DATA_BURNING = 7;
    public static final int DATA_COUNT = 8;

    private static final int VALIDATE_INTERVAL = 20;

    @Nullable
    private LowCombustionStructure.Formed formed;

    private int burnTime;
    private int burnTotal;

    private int validateCooldown;

    // 以下字段同时用于服务端逻辑和客户端界面显示（通过 ContainerData 同步）
    private int dataEnergy;
    private int dataCapacity = LowCombustionPortBlockEntity.ENERGY_CAPACITY;
    private int dataBurn;
    private int dataBurnTotal;
    private int dataFormed;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_ENERGY -> dataEnergy;
                case DATA_ENERGY_CAPACITY -> dataCapacity;
                case DATA_BURN_TIME -> dataBurn;
                case DATA_BURN_TOTAL -> Math.max(1, dataBurnTotal);
                case DATA_GENERATION -> GENERATION_PER_TICK;
                case DATA_FORMED -> dataFormed;
                case DATA_OUTPUT -> LowCombustionPortBlockEntity.ENERGY_OUTPUT;
                case DATA_BURNING -> dataBurn > 0 ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // 客户端收到服务端同步的数据后写入字段，界面再从 get 读出来
            switch (index) {
                case DATA_ENERGY -> dataEnergy = value;
                case DATA_ENERGY_CAPACITY -> dataCapacity = Math.max(1, value);
                case DATA_BURN_TIME -> dataBurn = value;
                case DATA_BURN_TOTAL -> dataBurnTotal = value;
                case DATA_FORMED -> dataFormed = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public LowCombustionControllerBlockEntity(BlockPos pos, BlockState state) {
        super(MMBlockEntities.LOW_COMBUSTION_CONTROLLER.get(), pos, state);
    }

    public boolean isFormed() {
        return formed != null;
    }

    public ContainerData getDataAccess() {
        return data;
    }

    /** 立即重新校验结构（右键、放置方块时调用）。 */
    public void forceRevalidate() {
        if (level != null) {
            revalidate();
        }
    }

    // ------------------------------------------------------------------
    // 每 tick 逻辑
    // ------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, LowCombustionControllerBlockEntity blockEntity) {
        if (level.isClientSide) {
            return;
        }
        blockEntity.tick(level);
    }

    private void tick(Level level) {
        if (validateCooldown-- <= 0) {
            revalidate();
            validateCooldown = VALIDATE_INTERVAL;
        }

        LowCombustionPortBlockEntity energyPort = getPort(level, formed == null ? null : formed.energyPort());
        if (energyPort == null) {
            if (formed != null) {
                formed = null;
                dataFormed = 0;
                setChanged();
            }
            burnTime = 0;
            dataBurn = 0;
            dataBurnTotal = 0;
            dataEnergy = 0;
            return;
        }

        dataEnergy = energyPort.getEnergyStored();
        dataCapacity = energyPort.getMaxEnergyStored();

        if (burnTime <= 0) {
            tryConsumeFuel(level);
        }

        if (burnTime > 0) {
            // 缓存满了也继续烧燃料，只是不再往里发电
            if (energyPort.canAcceptEnergy(GENERATION_PER_TICK)) {
                energyPort.addEnergy(GENERATION_PER_TICK);
                dataEnergy = energyPort.getEnergyStored();
            }
            burnTime--;
            dataBurn = burnTime;
            dataBurnTotal = burnTotal;
            setChanged();
        }
    }

    private void revalidate() {
        Level level = this.level;
        if (level == null) {
            return;
        }
        LowCombustionStructure.Formed result = LowCombustionStructure.validate(level, getBlockPos());
        if (!Objects.equals(result, formed)) {
            formed = result;
            dataFormed = result == null ? 0 : 1;
            if (result == null) {
                burnTime = 0;
                dataBurn = 0;
            }
            setChanged();
        }
    }

    private void tryConsumeFuel(Level level) {
        if (formed == null) {
            return;
        }

        // 1. 优先物品燃料
        LowCombustionPortBlockEntity itemPort = getPort(level, formed.itemPort());
        if (itemPort != null) {
            ItemStackHandler inventory = itemPort.getInventory();
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                int ticks = LowCombustionFuels.itemBurnTicks(stack);
                if (ticks <= 0) {
                    continue;
                }
                inventory.extractItem(slot, 1, false);
                startBurning(ticks);

                // 熔岩桶这类有“合成返还物”的燃料，要把空桶还回去
                ItemStack remainder = stack.getCraftingRemainingItem();
                if (!remainder.isEmpty()) {
                    insertOrDrop(level, itemPort.getBlockPos(), inventory, remainder);
                }
                return;
            }
        }

        // 2. 再试流体燃料
        LowCombustionPortBlockEntity fluidPort = getPort(level, formed.fluidPort());
        if (fluidPort != null) {
            FluidStack fluid = fluidPort.getFluidTank().getFluid();
            int ticksPerMb = LowCombustionFuels.fluidBurnTicksPerMb(fluid);
            if (ticksPerMb > 0 && fluid.getAmount() >= LowCombustionFuels.FLUID_PER_BURN) {
                fluidPort.getFluidTank().drain(LowCombustionFuels.FLUID_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
                startBurning(ticksPerMb * LowCombustionFuels.FLUID_PER_BURN);
            }
        }
    }

    private void startBurning(int ticks) {
        burnTime = ticks;
        burnTotal = ticks;
        dataBurn = ticks;
        dataBurnTotal = ticks;
        setChanged();
    }

    /** 优先塞回输入口，塞不下就掉在方块位置。 */
    private static void insertOrDrop(Level level, BlockPos pos, ItemStackHandler inventory, ItemStack stack) {
        ItemStack remaining = stack;
        for (int slot = 0; slot < inventory.getSlots() && !remaining.isEmpty(); slot++) {
            remaining = inventory.insertItem(slot, remaining, false);
        }
        if (!remaining.isEmpty()) {
            net.minecraft.world.level.block.Block.popResource(level, pos, remaining);
        }
    }

    @Nullable
    private LowCombustionPortBlockEntity getPort(Level level, @Nullable BlockPos pos) {
        if (pos == null) {
            return null;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof LowCombustionPortBlockEntity port ? port : null;
    }

    // ------------------------------------------------------------------
    // 界面
    // ------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.ifmoremachine.low_combustion_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new LowCombustionMenu(containerId, playerInventory, this, data);
    }

    // ------------------------------------------------------------------
    // 存档
    // ------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("BurnTotal", burnTotal);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        burnTime = tag.getInt("BurnTime");
        burnTotal = tag.getInt("BurnTotal");
        dataBurn = burnTime;
        dataBurnTotal = burnTotal;
    }
}
