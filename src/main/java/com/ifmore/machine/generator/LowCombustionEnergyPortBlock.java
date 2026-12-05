package com.ifmore.machine.generator;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;

/**
 * 低端能量输出口：结构里必须有且只有一个。
 * 缓存 10,000 FE，每 tick 最多向相邻方块输出 256 FE。
 */
public class LowCombustionEnergyPortBlock extends LowCombustionPortBlock {

    public static final MapCodec<LowCombustionEnergyPortBlock> CODEC = simpleCodec(LowCombustionEnergyPortBlock::new);

    public LowCombustionEnergyPortBlock(Properties properties) {
        super(LowCombustionPortType.ENERGY, properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
