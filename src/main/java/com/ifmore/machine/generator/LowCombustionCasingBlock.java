package com.ifmore.machine.generator;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

/**
 * 小型低端火力发电机外壳：结构的基础填充方块，
 * 任何一格外壳都可以替换成能量 / 物品 / 流体端口。
 */
public class LowCombustionCasingBlock extends Block {

    public static final MapCodec<LowCombustionCasingBlock> CODEC = simpleCodec(LowCombustionCasingBlock::new);

    public LowCombustionCasingBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
