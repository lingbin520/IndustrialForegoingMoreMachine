package com.ifmore.machine.generator;

/**
 * 小型低端火力发电机的三种端口。
 *
 * <p>结构里每种端口最多只能有一个；其中 {@link #ENERGY} 是必须存在的。
 */
public enum LowCombustionPortType {
    /** 低端能量输出口：缓存 10k FE，每 tick 输出 256 FE。 */
    ENERGY,
    /** 低端物品输入口：4 格，每格 64 个物品。 */
    ITEM,
    /** 低端流体输入口：缓存 4 B（4000 mB）流体。 */
    FLUID
}
