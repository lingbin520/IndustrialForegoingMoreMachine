package com.ifmore.machine.registry;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.generator.LowCombustionCasingBlock;
import com.ifmore.machine.generator.LowCombustionControllerBlock;
import com.ifmore.machine.generator.LowCombustionCoreBlock;
import com.ifmore.machine.generator.LowCombustionEnergyPortBlock;
import com.ifmore.machine.generator.LowCombustionFluidPortBlock;
import com.ifmore.machine.generator.LowCombustionItemPortBlock;
import com.ifmore.machine.machine.IndustrialFurnaceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 所有方块的注册表。
 *
 * <p>新增方块时：在这里加一个字段，然后去 {@link MMItems} 里加对应的 BlockItem。
 */
public final class MMBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MoreMachine.MOD_ID);

    /** 工业熔炉：耗电烧炼物品的机器。 */
    public static final DeferredBlock<IndustrialFurnaceBlock> INDUSTRIAL_FURNACE = BLOCKS.register(
            "industrial_furnace",
            () -> new IndustrialFurnaceBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    // ------------------------------------------------------------------
    // 小型低端火力发电机（3x3x3 多方块结构）
    // ------------------------------------------------------------------

    /** 外壳：结构的主要填充方块，可以换成三种端口。 */
    public static final DeferredBlock<LowCombustionCasingBlock> LOW_COMBUSTION_CASING = BLOCKS.register(
            "low_combustion_casing",
            () -> new LowCombustionCasingBlock(generatorPart(MapColor.METAL)));

    /** 核心：放在中间层的正中心。 */
    public static final DeferredBlock<LowCombustionCoreBlock> LOW_COMBUSTION_CORE = BLOCKS.register(
            "low_combustion_core",
            () -> new LowCombustionCoreBlock(generatorPart(MapColor.METAL)));

    /** 控制器：放在中间层的正面，右键打开界面。 */
    public static final DeferredBlock<LowCombustionControllerBlock> LOW_COMBUSTION_CONTROLLER = BLOCKS.register(
            "low_combustion_controller",
            () -> new LowCombustionControllerBlock(generatorPart(MapColor.METAL)));

    /** 低端能量输出口：缓存 10k FE，每 tick 输出 256 FE。 */
    public static final DeferredBlock<LowCombustionEnergyPortBlock> LOW_COMBUSTION_ENERGY_PORT = BLOCKS.register(
            "low_combustion_energy_port",
            () -> new LowCombustionEnergyPortBlock(generatorPart(MapColor.METAL)));

    /** 低端物品输入口：4 格 × 64 个物品。 */
    public static final DeferredBlock<LowCombustionItemPortBlock> LOW_COMBUSTION_ITEM_PORT = BLOCKS.register(
            "low_combustion_item_port",
            () -> new LowCombustionItemPortBlock(generatorPart(MapColor.STONE)));

    /** 低端流体输入口：缓存 4 B（4000 mB）流体。 */
    public static final DeferredBlock<LowCombustionFluidPortBlock> LOW_COMBUSTION_FLUID_PORT = BLOCKS.register(
            "low_combustion_fluid_port",
            () -> new LowCombustionFluidPortBlock(generatorPart(MapColor.STONE)));

    private static BlockBehaviour.Properties generatorPart(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(3.5F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private MMBlocks() {
    }
}
