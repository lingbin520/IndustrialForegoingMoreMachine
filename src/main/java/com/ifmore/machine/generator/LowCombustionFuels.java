package com.ifmore.machine.generator;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 小型低端火力发电机的燃料表。
 *
 * <p>物品直接沿用原版熔炉的燃烧时间（煤 1600 tick、木板 300 tick……）；
 * 流体按照“每 mB 能烧多少 tick”来算。
 */
public final class LowCombustionFuels {

    /** 每次从流体端口抽取的流体量（mB）。 */
    public static final int FLUID_PER_BURN = 100;

    /**
     * 物品的燃烧时长。
     *
     * @return tick 数；0 表示不可燃
     */
    public static int itemBurnTicks(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        return Math.max(0, stack.getBurnTime(RecipeType.SMELTING));
    }

    /**
     * 流体的燃烧时长（每 mB 的 tick 数）。
     *
     * <ul>
     *     <li>岩浆：1 tick/mB，一桶（1000 mB）1000 tick</li>
     *     <li>工业先锋生物燃料：4 tick/mB，一桶 4000 tick</li>
     * </ul>
     *
     * @return tick / mB；0 表示不可燃
     */
    public static int fluidBurnTicksPerMb(FluidStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(stack.getFluid());
        if (id.equals(ResourceLocation.withDefaultNamespace("lava"))) {
            return 1;
        }
        if (id.equals(ResourceLocation.fromNamespaceAndPath("industrialforegoing", "biofuel"))) {
            return 4;
        }
        return 0;
    }

    private LowCombustionFuels() {
    }
}
