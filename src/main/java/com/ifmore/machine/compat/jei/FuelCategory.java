package com.ifmore.machine.compat.jei;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.generator.LowCombustionControllerBlockEntity;
import com.ifmore.machine.registry.MMBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI 页面：每种燃料在小型低端火力发电机里的发电数据。
 *
 * <p>燃烧时间直接由熔炉燃烧时间换算：熔炉每烧 1 个物品 = 发电机烧 1 秒。
 */
public class FuelCategory implements IRecipeCategory<FuelRecipe> {

    public static final RecipeType<FuelRecipe> TYPE =
            RecipeType.create(MoreMachine.MOD_ID, "low_combustion_fuel", FuelRecipe.class);

    private static final int WIDTH = 160;
    private static final int HEIGHT = 56;

    private final IDrawable icon;
    private final Component title = Component.translatable("gui.ifmoremachine.jei.fuel.title");

    public FuelCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(
                new ItemStack(MMBlocks.LOW_COMBUSTION_CONTROLLER.get()));
    }

    @Override
    public RecipeType<FuelRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FuelRecipe recipe, IFocusGroup focuses) {
        IRecipeSlotBuilder slot = builder.addInputSlot(6, 20);
        if (recipe.item() != null) {
            slot.addItemStack(recipe.item());
        } else if (recipe.fluid() != null) {
            slot.addFluidStack(recipe.fluid().getFluid(), recipe.fluid().getAmount());
        }
    }

    @Override
    public void draw(FuelRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        int x = 30;

        float seconds = recipe.burnTicks() / 20.0F;
        int generation = LowCombustionControllerBlockEntity.GENERATION_PER_TICK;
        long total = (long) recipe.burnTicks() * generation;

        graphics.drawString(font,
                Component.translatable("gui.ifmoremachine.jei.fuel.burn_time", format(seconds)).getString(),
                x, 6, 0xFF404040, false);
        graphics.drawString(font,
                Component.translatable("gui.ifmoremachine.jei.fuel.generation", generation).getString(),
                x, 20, 0xFF404040, false);
        graphics.drawString(font,
                Component.translatable("gui.ifmoremachine.jei.fuel.total", total).getString(),
                x, 34, 0xFF404040, false);

        if (recipe.fluid() != null) {
            graphics.drawString(font,
                    Component.translatable("gui.ifmoremachine.jei.fuel.fluid_amount",
                            recipe.fluid().getAmount()).getString(),
                    6, 40, 0xFF555555, false);
        }
    }

    private static String format(float seconds) {
        if (seconds >= 100.0F) {
            return String.format("%.0f", seconds);
        }
        return String.format("%.1f", seconds);
    }
}
