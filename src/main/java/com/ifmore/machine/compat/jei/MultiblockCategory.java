package com.ifmore.machine.compat.jei;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.registry.MMBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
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

import java.util.List;

/**
 * JEI 页面：小型低端火力发电机的 3×3×3 多方块摆法。
 *
 * <p>上面画三层图案，下面列出需要的方块以及每种方块的最少 / 最多数量，
 * 鼠标指到方块上会显示具体数量要求。
 */
public class MultiblockCategory implements IRecipeCategory<MultiblockRecipe> {

    public static final RecipeType<MultiblockRecipe> TYPE =
            RecipeType.create(MoreMachine.MOD_ID, "low_combustion_generator", MultiblockRecipe.class);

    private static final int WIDTH = 176;
    private static final int HEIGHT = 128;
    private static final int CELL = 17;

    private static final int GRID_Y = 12;
    private static final int REQUIRE_Y = 92;
    private static final int REQUIRE_SPACING = 28;

    private final IDrawable icon;
    private final Component title = Component.translatable("gui.ifmoremachine.jei.title");

    public MultiblockCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(
                new ItemStack(MMBlocks.LOW_COMBUSTION_CONTROLLER.get()));
    }

    @Override
    public RecipeType<MultiblockRecipe> getRecipeType() {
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
    public void setRecipe(IRecipeLayoutBuilder builder, MultiblockRecipe recipe, IFocusGroup focuses) {
        // 图案是在 draw 里手动画的，这里只挂一个不可见的产物，保证 JEI 认为这条配方有内容
        builder.addInvisibleIngredients(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT)
                .addItemStack(new ItemStack(MMBlocks.LOW_COMBUSTION_CONTROLLER.get()));
    }

    @Override
    public void draw(MultiblockRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;

        // 三层图案
        for (int layer = 0; layer < 3; layer++) {
            int layerX = 6 + layer * 57;
            graphics.drawString(font,
                    Component.translatable("gui.ifmoremachine.jei.layer", layer + 1).getString(),
                    layerX, 0, 0xFF404040, false);
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    graphics.renderItem(stackFor(layer, row, column),
                            layerX + column * CELL, GRID_Y + row * CELL);
                }
            }
        }

        graphics.drawString(font,
                Component.translatable("gui.ifmoremachine.jei.replace_hint").getString(),
                6, 68, 0xFF555555, false);

        // 需要的方块
        graphics.drawString(font,
                Component.translatable("gui.ifmoremachine.jei.required").getString(),
                6, 80, 0xFF404040, false);

        List<ItemStack> requirements = requirements();
        for (int index = 0; index < requirements.size(); index++) {
            int x = 6 + index * REQUIRE_SPACING;
            graphics.renderItem(requirements.get(index), x, REQUIRE_Y);
            String count = countText(index);
            graphics.drawString(font, count, x + 8 - font.width(count) / 2, REQUIRE_Y + 17, 0xFF404040, false);
        }
    }

    @Override
    public void getTooltip(mezz.jei.api.gui.builder.ITooltipBuilder tooltip, MultiblockRecipe recipe,
                           IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        // 层图案里的方块
        for (int layer = 0; layer < 3; layer++) {
            int layerX = 6 + layer * 57;
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    int x = layerX + column * CELL;
                    int y = GRID_Y + row * CELL;
                    if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                        tooltip.add(Component.translatable("gui.ifmoremachine.jei.layer", layer + 1));
                        tooltip.add(stackFor(layer, row, column).getHoverName());
                        return;
                    }
                }
            }
        }

        // 需求列表
        int[] mins = {22, 1, 1, 1, 0, 0};
        int[] maxs = {24, 1, 1, 1, 1, 1};
        List<ItemStack> requirements = requirements();
        for (int index = 0; index < requirements.size(); index++) {
            int x = 6 + index * REQUIRE_SPACING;
            if (mouseX >= x && mouseX < x + 16 && mouseY >= REQUIRE_Y && mouseY < REQUIRE_Y + 16) {
                tooltip.add(Component.translatable("gui.ifmoremachine.jei.requirement",
                        requirements.get(index).getHoverName(), mins[index], maxs[index]));
                return;
            }
        }
    }

    /** 三层 3×3 图案里每一格显示什么。 */
    private static ItemStack stackFor(int layer, int row, int column) {
        if (layer == 1 && row == 1 && column == 1) {
            return new ItemStack(MMBlocks.LOW_COMBUSTION_CORE.get());
        }
        if (layer == 1 && row == 2 && column == 1) {
            return new ItemStack(MMBlocks.LOW_COMBUSTION_CONTROLLER.get());
        }
        return new ItemStack(MMBlocks.LOW_COMBUSTION_CASING.get());
    }

    private static List<ItemStack> requirements() {
        return List.of(
                new ItemStack(MMBlocks.LOW_COMBUSTION_CASING.get()),
                new ItemStack(MMBlocks.LOW_COMBUSTION_CORE.get()),
                new ItemStack(MMBlocks.LOW_COMBUSTION_CONTROLLER.get()),
                new ItemStack(MMBlocks.LOW_COMBUSTION_ENERGY_PORT.get()),
                new ItemStack(MMBlocks.LOW_COMBUSTION_ITEM_PORT.get()),
                new ItemStack(MMBlocks.LOW_COMBUSTION_FLUID_PORT.get()));
    }

    private static String countText(int index) {
        return switch (index) {
            case 0 -> "22-24";
            case 1, 2, 3 -> "1";
            default -> "0-1";
        };
    }
}
