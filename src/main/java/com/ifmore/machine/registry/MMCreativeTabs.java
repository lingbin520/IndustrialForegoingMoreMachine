package com.ifmore.machine.registry;

import com.ifmore.machine.MoreMachine;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 创造模式物品栏注册表。
 */
public final class MMCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MoreMachine.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ifmoremachine"))
                    .icon(() -> new ItemStack(MMBlocks.LOW_COMBUSTION_CONTROLLER.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(MMBlocks.INDUSTRIAL_FURNACE.get());

                        output.accept(MMBlocks.LOW_COMBUSTION_CASING.get());
                        output.accept(MMBlocks.LOW_COMBUSTION_CORE.get());
                        output.accept(MMBlocks.LOW_COMBUSTION_CONTROLLER.get());
                        output.accept(MMBlocks.LOW_COMBUSTION_ENERGY_PORT.get());
                        output.accept(MMBlocks.LOW_COMBUSTION_ITEM_PORT.get());
                        output.accept(MMBlocks.LOW_COMBUSTION_FLUID_PORT.get());
                    })
                    .build());

    private MMCreativeTabs() {
    }
}
