package com.ifmore.machine;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 模组的通用配置（config/ifmoremachine-common.toml）。
 *
 * <p>改完配置需要重启游戏才会生效，因为机器在创建时读取这些数值。
 */
public final class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue FURNACE_ENERGY_CAPACITY = BUILDER
            .comment("工业熔炉内部的能量缓存上限（FE）。")
            .defineInRange("furnaceEnergyCapacity", 100_000, 1_000, 100_000_000);

    public static final ModConfigSpec.IntValue FURNACE_MAX_RECEIVE = BUILDER
            .comment("工业熔炉每 tick 最多能接收多少 FE。")
            .defineInRange("furnaceMaxReceive", 1_000, 1, 10_000_000);

    public static final ModConfigSpec.IntValue FURNACE_ENERGY_PER_TICK = BUILDER
            .comment("工业熔炉工作时每 tick 消耗的 FE。")
            .defineInRange("furnaceEnergyPerTick", 40, 1, 1_000_000);

    public static final ModConfigSpec.IntValue FURNACE_SMELTING_TIME = BUILDER
            .comment("工业熔炉烧炼一个物品需要的 tick 数（原版熔炉是 200）。")
            .defineInRange("furnaceSmeltingTime", 100, 1, 72_000);

    static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
