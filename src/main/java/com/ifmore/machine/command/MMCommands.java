package com.ifmore.machine.command;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.generator.LowCombustionControllerBlock;
import com.ifmore.machine.generator.LowCombustionControllerBlockEntity;
import com.ifmore.machine.generator.LowCombustionPortBlockEntity;
import com.ifmore.machine.registry.MMBlocks;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * 调试命令：{@code /ifmoremachine selftest}。
 *
 * <p>在出生点上空搭一台“小型低端火力发电机”，依次验证：
 * 结构成形、烧煤发电、结构破损后失效、重复端口被拒绝、烧岩浆发电。
 * 结果会写进服务器日志，方便在没有客户端的情况下做回归测试。
 */
public final class MMCommands {

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("ifmoremachine")
                .then(Commands.literal("selftest")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> selfTest(context.getSource())))
                .then(Commands.literal("build")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> build(context.getSource()))));
    }

    /**
     * {@code /ifmoremachine build}：在玩家面前搭一台完整的发电机，并让玩家看向控制器。
     * 方便进游戏后直接右键测试界面。
     */
    private static int build(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception exception) {
            return fail(source, "这个命令只能由玩家执行");
        }

        Direction lookDirection = player.getDirection();
        BlockPos core = player.blockPosition().relative(lookDirection, 2);
        Direction controllerFacing = lookDirection.getOpposite();
        buildStructure(level, core, controllerFacing, true, true);

        BlockPos controllerPos = core.relative(controllerFacing);
        if (level.getBlockEntity(controllerPos) instanceof LowCombustionControllerBlockEntity controller) {
            controller.forceRevalidate();
        }
        player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(controllerPos));

        source.sendSuccess(() -> Component.literal("已搭建小型低端火力发电机，控制器在 " + controllerPos.toShortString()),
                false);
        return 1;
    }

    private static int selfTest(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos core = level.getSharedSpawnPos().above(10);
        Direction facing = Direction.SOUTH;
        BlockPos controllerPos = core.relative(facing);

        StringBuilder report = new StringBuilder();
        boolean ok = true;

        try {
            buildStructure(level, core, facing, true, false);

            LowCombustionControllerBlockEntity controller = controller(level, controllerPos);
            if (controller == null) {
                return fail(source, report.append("找不到控制器方块实体").toString());
            }
            controller.forceRevalidate();
            ok &= check(report, "结构校验（完整）", controller.isFormed());
            ok &= check(report, "界面成形标记", controller.getDataAccess()
                    .get(LowCombustionControllerBlockEntity.DATA_FORMED) == 1);

            // 1. 烧煤：能量端口应该被充满到 10,000 FE
            LowCombustionPortBlockEntity itemPort = itemPort(level, core);
            itemPort.getInventory().setStackInSlot(0, new ItemStack(Items.COAL, 8));

            LowCombustionPortBlockEntity energyPort = energyPort(level, core);
            tick(level, controllerPos, controller, 200);
            int coalEnergy = energyPort == null ? -1 : energyPort.getEnergyStored();
            ok &= check(report, "能量端口充满", coalEnergy == LowCombustionPortBlockEntity.ENERGY_CAPACITY);
            ok &= check(report, "界面能量同步", controller.getDataAccess()
                    .get(LowCombustionControllerBlockEntity.DATA_ENERGY)
                    == LowCombustionPortBlockEntity.ENERGY_CAPACITY);

            // 2. 缓存满了以后继续烧燃料，但不再发电
            int burnBefore = controller.getDataAccess().get(LowCombustionControllerBlockEntity.DATA_BURN_TIME);
            tick(level, controllerPos, controller, 20);
            int burnAfter = controller.getDataAccess().get(LowCombustionControllerBlockEntity.DATA_BURN_TIME);
            ok &= check(report, "满电继续烧燃料", burnAfter < burnBefore);
            ok &= check(report, "满电不再发电", energyPort != null
                    && energyPort.getEnergyStored() == LowCombustionPortBlockEntity.ENERGY_CAPACITY);

            // 3. 熔岩桶当燃料时应该返还空桶
            for (int slot = 0; slot < itemPort.getInventory().getSlots(); slot++) {
                itemPort.getInventory().setStackInSlot(slot, ItemStack.EMPTY);
            }
            tick(level, controllerPos, controller, 1700);
            itemPort.getInventory().setStackInSlot(0, new ItemStack(Items.LAVA_BUCKET));
            tick(level, controllerPos, controller, 5);
            boolean hasEmptyBucket = false;
            boolean hasLavaBucket = false;
            for (int slot = 0; slot < itemPort.getInventory().getSlots(); slot++) {
                ItemStack stack = itemPort.getInventory().getStackInSlot(slot);
                if (stack.is(Items.BUCKET)) {
                    hasEmptyBucket = true;
                }
                if (stack.is(Items.LAVA_BUCKET)) {
                    hasLavaBucket = true;
                }
            }
            ok &= check(report, "熔岩桶返还空桶", hasEmptyBucket && !hasLavaBucket);

            // 4. 敲掉一块外壳后应失效
            BlockPos casingPos = core.offset(1, 0, 1);
            level.removeBlock(casingPos, false);
            controller.forceRevalidate();
            ok &= check(report, "敲掉外壳后失效", !controller.isFormed());

            // 5. 放回外壳应重新成形
            level.setBlock(casingPos, MMBlocks.LOW_COMBUSTION_CASING.get().defaultBlockState(), 3);
            controller.forceRevalidate();
            ok &= check(report, "放回外壳后恢复", controller.isFormed());

            // 6. 第二个能量端口应被拒绝
            level.setBlock(casingPos, MMBlocks.LOW_COMBUSTION_ENERGY_PORT.get().defaultBlockState(), 3);
            controller.forceRevalidate();
            ok &= check(report, "重复能量端口被拒绝", !controller.isFormed());

            // 7. 只用流体燃料：重建一台不带物品口、带流体口的发电机
            clearStructure(level, core);
            buildStructure(level, core, facing, false, true);
            controller = controller(level, controllerPos);
            if (controller == null) {
                return fail(source, report.append("重建后找不到控制器").toString());
            }
            controller.forceRevalidate();
            ok &= check(report, "结构校验（流体版）", controller.isFormed());

            LowCombustionPortBlockEntity fluidPort = fluidPort(level, core);

            // 流体口：放一桶岩浆应该倒进罐子并返还空桶
            fluidPort.getInventory().setStackInSlot(0, new ItemStack(Items.LAVA_BUCKET));
            LowCombustionPortBlockEntity.fluidTick(level, fluidPort.getBlockPos(), fluidPort.getBlockState(), fluidPort);
            ok &= check(report, "流体口倒桶", fluidPort.getFluidTank().getFluidAmount() > 0);
            ok &= check(report, "流体口返还空桶", fluidPort.getInventory().getStackInSlot(0).is(Items.BUCKET));

            fluidPort.getFluidTank().fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE);
            tick(level, controllerPos, controller, 200);
            LowCombustionPortBlockEntity rebuiltEnergyPort = energyPort(level, core);
            int lavaEnergy = rebuiltEnergyPort == null ? -1 : rebuiltEnergyPort.getEnergyStored();
            ok &= check(report, "烧岩浆发电", lavaEnergy > 0);

            report.append(" | 煤后能量=").append(coalEnergy)
                    .append(", 岩浆后能量=").append(lavaEnergy);
        } catch (Exception exception) {
            MoreMachine.LOGGER.error("SELFTEST 异常", exception);
            return fail(source, report.append("异常: ").append(exception).toString());
        } finally {
            clearStructure(level, core);
        }

        String message = "SELFTEST " + (ok ? "OK" : "FAILED") + " :: " + report;
        MoreMachine.LOGGER.info(message);
        source.sendSuccess(() -> Component.literal(message), false);
        return ok ? 1 : 0;
    }

    private static void tick(ServerLevel level, BlockPos controllerPos,
                             LowCombustionControllerBlockEntity controller, int ticks) {
        BlockState state = level.getBlockState(controllerPos);
        for (int i = 0; i < ticks; i++) {
            LowCombustionControllerBlockEntity.serverTick(level, controllerPos, state, controller);
        }
    }

    private static void buildStructure(ServerLevel level, BlockPos core, Direction facing,
                                       boolean withItemPort, boolean withFluidPort) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos pos = core.offset(dx, dy, dz);
                    Block block = MMBlocks.LOW_COMBUSTION_CASING.get();
                    if (dy == 0 && dx == 0 && dz == 0) {
                        block = MMBlocks.LOW_COMBUSTION_CORE.get();
                    } else if (pos.equals(core.relative(facing))) {
                        block = MMBlocks.LOW_COMBUSTION_CONTROLLER.get();
                    } else if (dy == -1 && dx == 1 && dz == 0) {
                        block = MMBlocks.LOW_COMBUSTION_ENERGY_PORT.get();
                    } else if (withItemPort && dy == 0 && dx == -1 && dz == 0) {
                        block = MMBlocks.LOW_COMBUSTION_ITEM_PORT.get();
                    } else if (withFluidPort && dy == 1 && dx == 0 && dz == -1) {
                        block = MMBlocks.LOW_COMBUSTION_FLUID_PORT.get();
                    }
                    level.setBlock(pos, blockState(block, facing), 3);
                }
            }
        }
    }

    private static BlockState blockState(Block block, Direction facing) {
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(LowCombustionControllerBlock.FACING)) {
            state = state.setValue(LowCombustionControllerBlock.FACING, facing);
        }
        return state;
    }

    private static void clearStructure(ServerLevel level, BlockPos core) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos pos = core.offset(dx, dy, dz);
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private static LowCombustionControllerBlockEntity controller(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof LowCombustionControllerBlockEntity controller ? controller : null;
    }

    private static LowCombustionPortBlockEntity port(ServerLevel level, BlockPos core, int dx, int dy, int dz) {
        return level.getBlockEntity(core.offset(dx, dy, dz)) instanceof LowCombustionPortBlockEntity port ? port : null;
    }

    private static LowCombustionPortBlockEntity energyPort(ServerLevel level, BlockPos core) {
        return port(level, core, 1, -1, 0);
    }

    private static LowCombustionPortBlockEntity itemPort(ServerLevel level, BlockPos core) {
        return port(level, core, -1, 0, 0);
    }

    private static LowCombustionPortBlockEntity fluidPort(ServerLevel level, BlockPos core) {
        return port(level, core, 0, 1, -1);
    }

    private static boolean check(StringBuilder report, String name, boolean condition) {
        report.append(report.isEmpty() ? "" : ", ").append(name).append('=').append(condition ? "通过" : "失败");
        return condition;
    }

    private static int fail(CommandSourceStack source, String message) {
        MoreMachine.LOGGER.error("SELFTEST FAILED :: {}", message);
        source.sendFailure(Component.literal("SELFTEST FAILED :: " + message));
        return 0;
    }

    private MMCommands() {
    }
}
