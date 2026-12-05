package com.ifmore.machine.generator;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 小型低端火力发电机的燃料换算。
 *
 * <p>换算规则：燃料在原版熔炉里每能烧 1 个物品，在本发电机里就烧 1 秒（20 tick）。
 * 原版 1 个物品 = 200 tick，所以：
 * <pre>发电机燃烧 tick = 熔炉燃烧 tick / 10</pre>
 *
 * <p>流体按“一桶能烧多少个物品”折算，每次消耗 100 mB：
 * 岩浆桶在熔炉里是 20,000 tick = 100 个物品，所以 1000 mB = 100 个物品 = 100 秒，
 * 即 100 mB 烧 10 秒（2 tick/mB）。
 */
public final class LowCombustionFuels {

    /** 每烧 1 个“物品当量”对应的发电机 tick 数（1 秒）。 */
    public static final int TICKS_PER_ITEM = 20;

    /** 熔炉里烧 1 个物品需要的 tick 数。 */
    public static final int FURNACE_TICKS_PER_ITEM = 200;

    /** 每次从流体端口抽取的流体量（mB）。 */
    public static final int FLUID_PER_BURN = 100;

    /**
     * 物品的燃烧时长（发电机 tick）。
     *
     * @return tick 数；0 表示不可燃
     */
    public static int itemBurnTicks(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        int furnaceTicks = Math.max(0, stack.getBurnTime(RecipeType.SMELTING));
        return furnaceTicks == 0 ? 0 : Math.max(1, furnaceTicks / 10);
    }

    /**
     * 流体每 mB 的燃烧时长（发电机 tick）。
     *
     * @return tick / mB；0 表示不可燃
     */
    public static int fluidBurnTicksPerMb(FluidStack stack) {
        int itemsPerBucket = fluidItemsPerBucket(stack);
        if (itemsPerBucket <= 0) {
            return 0;
        }
        // 1000 mB 烧 itemsPerBucket 个物品，每个物品 20 tick
        return Math.max(1, itemsPerBucket * TICKS_PER_ITEM / 1000);
    }

    /**
     * 一桶（1000 mB）该流体在熔炉里能烧多少个物品。
     *
     * <ul>
     *     <li>岩浆：100 个（原版岩浆桶 20,000 tick）</li>
     *     <li>工业先锋生物燃料：400 个</li>
     * </ul>
     */
    public static int fluidItemsPerBucket(FluidStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(stack.getFluid());
        if (id.equals(ResourceLocation.withDefaultNamespace("lava"))) {
            return 100;
        }
        if (id.equals(ResourceLocation.fromNamespaceAndPath("industrialforegoing", "biofuel"))) {
            return 400;
        }
        return 0;
    }

    private LowCombustionFuels() {
    }
}
