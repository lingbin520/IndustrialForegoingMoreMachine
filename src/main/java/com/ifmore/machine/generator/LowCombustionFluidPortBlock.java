package com.ifmore.machine.generator;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;

/**
 * 低端流体输入口：缓存 4 B（4,000 mB）流体。
 * 控制器会从这里抽取可燃烧的流体（例如岩浆、工业先锋的生物燃料）。
 */
public class LowCombustionFluidPortBlock extends LowCombustionPortBlock {

    public static final MapCodec<LowCombustionFluidPortBlock> CODEC = simpleCodec(LowCombustionFluidPortBlock::new);

    public LowCombustionFluidPortBlock(Properties properties) {
        super(LowCombustionPortType.FLUID, properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
