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
 *
 * <p>想把自己的物品塞进工业先锋的物品栏，可以改成
 * {@code IndustrialForegoing} 的 {@code TitaniumTab}（见 README 的“进阶”一节）。
 */
public final class MMCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MoreMachine.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ifmoremachine"))
                    .icon(() -> new ItemStack(MMBlocks.INDUSTRIAL_FURNACE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(MMBlocks.INDUSTRIAL_FURNACE.get());
                    })
                    .build());

    private MMCreativeTabs() {
    }
}
