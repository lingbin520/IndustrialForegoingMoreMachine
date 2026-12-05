package com.ifmore.machine.registry;

import com.ifmore.machine.MoreMachine;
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

    private MMBlocks() {
    }
}
