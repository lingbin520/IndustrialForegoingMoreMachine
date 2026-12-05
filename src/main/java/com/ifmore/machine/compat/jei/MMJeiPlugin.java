package com.ifmore.machine.compat.jei;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.generator.LowCombustionFuels;
import com.ifmore.machine.registry.MMBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI 插件：多方块结构页 + 每种燃料的发电数据页。
 *
 * <p>没有装 JEI 时这个类不会被加载，所以不影响正常游戏。
 */
@JeiPlugin
public class MMJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(MoreMachine.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new MultiblockCategory(registration.getJeiHelpers().getGuiHelper()),
                new FuelCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MultiblockCategory.TYPE, List.of(new MultiblockRecipe()));

        List<FuelRecipe> fuels = collectFuels();
        MoreMachine.LOGGER.info("JEI：已注册 {} 条燃料发电数据", fuels.size());
        registration.addRecipes(FuelCategory.TYPE, fuels);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(MultiblockCategory.TYPE,
                MMBlocks.LOW_COMBUSTION_CONTROLLER.get(),
                MMBlocks.LOW_COMBUSTION_CASING.get(),
                MMBlocks.LOW_COMBUSTION_CORE.get(),
                MMBlocks.LOW_COMBUSTION_ENERGY_PORT.get(),
                MMBlocks.LOW_COMBUSTION_ITEM_PORT.get(),
                MMBlocks.LOW_COMBUSTION_FLUID_PORT.get());

        registration.addRecipeCatalysts(FuelCategory.TYPE,
                MMBlocks.LOW_COMBUSTION_CONTROLLER.get(),
                MMBlocks.LOW_COMBUSTION_ITEM_PORT.get(),
                MMBlocks.LOW_COMBUSTION_FLUID_PORT.get());
    }

    /** 收集所有可燃烧的物品 + 岩浆 / 生物燃料。 */
    private static List<FuelRecipe> collectFuels() {
        List<FuelRecipe> fuels = new ArrayList<>();

        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            ItemStack stack = new ItemStack(item);
            int burnTicks = LowCombustionFuels.itemBurnTicks(stack);
            if (burnTicks > 0) {
                fuels.add(FuelRecipe.ofItem(stack, burnTicks));
            }
        }

        addFluid(fuels, Fluids.LAVA);
        ResourceLocation biofuelId = ResourceLocation.fromNamespaceAndPath("industrialforegoing", "biofuel");
        if (BuiltInRegistries.FLUID.containsKey(biofuelId)) {
            addFluid(fuels, BuiltInRegistries.FLUID.get(biofuelId));
        }

        return fuels;
    }

    private static void addFluid(List<FuelRecipe> fuels, Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return;
        }
        FluidStack stack = new FluidStack(fluid, LowCombustionFuels.FLUID_PER_BURN);
        int ticksPerMb = LowCombustionFuels.fluidBurnTicksPerMb(stack);
        if (ticksPerMb > 0) {
            fuels.add(FuelRecipe.ofFluid(stack, ticksPerMb * LowCombustionFuels.FLUID_PER_BURN));
        }
    }
}
