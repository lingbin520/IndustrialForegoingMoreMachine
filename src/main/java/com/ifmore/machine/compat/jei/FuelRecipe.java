package com.ifmore.machine.compat.jei;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 一条“燃料 → 发电数据”的 JEI 条目。
 *
 * <p>物品燃料和流体燃料二选一。
 */
public record FuelRecipe(@Nullable ItemStack item, @Nullable FluidStack fluid, int burnTicks) {

    public static FuelRecipe ofItem(ItemStack stack, int burnTicks) {
        return new FuelRecipe(stack, null, burnTicks);
    }

    public static FuelRecipe ofFluid(FluidStack stack, int burnTicks) {
        return new FuelRecipe(null, stack, burnTicks);
    }
}
