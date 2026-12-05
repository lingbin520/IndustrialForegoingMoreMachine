package com.ifmore.machine.generator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 小型低端火力发电机的多方块结构校验。
 *
 * <pre>
 * 3x3x3，控制器在中间层某一面的正中间，核心在中间层正中心：
 *
 *   第 3 层（上）  外壳 外壳 外壳
 *                 外壳 外壳 外壳
 *                 外壳 外壳 外壳
 *
 *   第 2 层（中）  外壳 外壳 外壳
 *                 外壳 核心 外壳
 *                 外壳 外壳 控制器   ← 控制器所在的那一面
 *
 *   第 1 层（下）  外壳 外壳 外壳
 *                 外壳 外壳 外壳
 *                 外壳 外壳 外壳
 *
 * 任何一格外壳都可以替换成能量 / 物品 / 流体端口，
 * 但每种端口最多一个，且必须有一个能量输出口。
 * </pre>
 */
public final class LowCombustionStructure {

    /** 3x3 底面半径。 */
    public static final int RADIUS = 1;

    /**
     * 校验通过后的结构信息。
     *
     * @param core       核心位置
     * @param energyPort 能量输出口位置（必然存在）
     * @param itemPort   物品输入口位置（可能不存在）
     * @param fluidPort  流体输入口位置（可能不存在）
     */
    public record Formed(BlockPos core,
                         BlockPos energyPort,
                         @Nullable BlockPos itemPort,
                         @Nullable BlockPos fluidPort) {
    }

    /**
     * 以控制器为基准校验结构，自动尝试四个水平方向。
     *
     * <p>这样无论玩家把控制器放在结构的哪一面、方块朝向如何，只要结构本身对得上就能成形。
     */
    @Nullable
    public static Formed validate(Level level, BlockPos controllerPos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Formed formed = validate(level, controllerPos, direction);
            if (formed != null) {
                return formed;
            }
        }
        return null;
    }

    /**
     * 校验结构，{@code coreDirection} 是从控制器指向核心的方向。
     */
    @Nullable
    public static Formed validate(Level level, BlockPos controllerPos, Direction coreDirection) {
        BlockPos core = controllerPos.relative(coreDirection);

        BlockPos energyPort = null;
        BlockPos itemPort = null;
        BlockPos fluidPort = null;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos pos = core.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    Block block = state.getBlock();

                    // 核心
                    if (dy == 0 && dx == 0 && dz == 0) {
                        if (!(block instanceof LowCombustionCoreBlock)) {
                            return null;
                        }
                        continue;
                    }

                    // 控制器（中间层某一面的正中）
                    if (pos.equals(controllerPos)) {
                        if (!(block instanceof LowCombustionControllerBlock)) {
                            return null;
                        }
                        continue;
                    }

                    // 端口：每种最多一个
                    if (block instanceof LowCombustionPortBlock port) {
                        switch (port.getPortType()) {
                            case ENERGY -> {
                                if (energyPort != null) {
                                    return null;
                                }
                                energyPort = pos;
                            }
                            case ITEM -> {
                                if (itemPort != null) {
                                    return null;
                                }
                                itemPort = pos;
                            }
                            case FLUID -> {
                                if (fluidPort != null) {
                                    return null;
                                }
                                fluidPort = pos;
                            }
                        }
                        continue;
                    }

                    // 其余必须是外壳
                    if (!(block instanceof LowCombustionCasingBlock)) {
                        return null;
                    }
                }
            }
        }

        if (energyPort == null) {
            return null;
        }

        return new Formed(core.immutable(), energyPort.immutable(),
                itemPort == null ? null : itemPort.immutable(),
                fluidPort == null ? null : fluidPort.immutable());
    }

    private LowCombustionStructure() {
    }
}
