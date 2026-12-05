package com.ifmore.machine.compat.jei;

import com.ifmore.machine.MoreMachine;
import net.minecraft.resources.ResourceLocation;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import java.util.List;

/**
 * JEI 插件：给控制器 / 外壳 / 端口加上“多方块结构”用途页。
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
        registration.addRecipeCategories(new MultiblockCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MultiblockCategory.TYPE, List.of(new MultiblockRecipe()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(MultiblockCategory.TYPE,
                com.ifmore.machine.registry.MMBlocks.LOW_COMBUSTION_CONTROLLER.get(),
                com.ifmore.machine.registry.MMBlocks.LOW_COMBUSTION_CASING.get(),
                com.ifmore.machine.registry.MMBlocks.LOW_COMBUSTION_CORE.get(),
                com.ifmore.machine.registry.MMBlocks.LOW_COMBUSTION_ENERGY_PORT.get(),
                com.ifmore.machine.registry.MMBlocks.LOW_COMBUSTION_ITEM_PORT.get(),
                com.ifmore.machine.registry.MMBlocks.LOW_COMBUSTION_FLUID_PORT.get());
    }
}
