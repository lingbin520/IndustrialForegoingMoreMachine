package com.ifmore.machine.generator;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;

/**
 * 低端物品输入口：缓存 4 格物品，每格最多 64 个。
 * 控制器会从这里取走可燃烧的物品当燃料。
 */
public class LowCombustionItemPortBlock extends LowCombustionPortBlock {

    public static final MapCodec<LowCombustionItemPortBlock> CODEC = simpleCodec(LowCombustionItemPortBlock::new);

    public LowCombustionItemPortBlock(Properties properties) {
        super(LowCombustionPortType.ITEM, properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
