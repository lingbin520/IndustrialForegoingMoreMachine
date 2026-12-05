package com.ifmore.machine.registry;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.generator.LowCombustionMenu;
import com.ifmore.machine.machine.IndustrialFurnaceMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 菜单（服务端容器 + 客户端界面）的注册表。
 */
public final class MMMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, MoreMachine.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<IndustrialFurnaceMenu>> INDUSTRIAL_FURNACE =
            MENUS.register("industrial_furnace",
                    () -> IMenuTypeExtension.create(IndustrialFurnaceMenu::create));

    public static final DeferredHolder<MenuType<?>, MenuType<LowCombustionMenu>> LOW_COMBUSTION_CONTROLLER =
            MENUS.register("low_combustion_controller",
                    () -> IMenuTypeExtension.create(LowCombustionMenu::create));

    private MMMenus() {
    }
}
