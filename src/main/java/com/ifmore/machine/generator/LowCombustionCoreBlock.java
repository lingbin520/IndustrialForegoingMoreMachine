package com.ifmore.machine.generator;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

/**
 * 小型低端火力发电机核心：放在结构中间层的正中心，本身不存数据，
 * 只作为多方块结构校验的一环。
 */
public class LowCombustionCoreBlock extends Block {

    public static final MapCodec<LowCombustionCoreBlock> CODEC = simpleCodec(LowCombustionCoreBlock::new);

    public LowCombustionCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
