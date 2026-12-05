package com.ifmore.machine.client;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.generator.client.LowCombustionScreen;
import com.ifmore.machine.registry.MMMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * 客户端专用代码。{@code dist = Dist.CLIENT} 保证这个类只会在客户端加载，
 * 专用服务器上不会因为缺少客户端类而崩溃。
 */
@Mod(value = MoreMachine.MOD_ID, dist = Dist.CLIENT)
public final class MMClient {

    public MMClient(IEventBus modEventBus) {
        modEventBus.addListener(MMClient::registerScreens);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(MMMenus.INDUSTRIAL_FURNACE.get(), com.ifmore.machine.client.IndustrialFurnaceScreen::new);
        event.register(MMMenus.LOW_COMBUSTION_CONTROLLER.get(), LowCombustionScreen::new);
        event.register(MMMenus.LOW_COMBUSTION_ITEM_PORT.get(),
                com.ifmore.machine.generator.client.LowCombustionItemPortScreen::new);
        event.register(MMMenus.LOW_COMBUSTION_FLUID_PORT.get(),
                com.ifmore.machine.generator.client.LowCombustionFluidPortScreen::new);
    }
}
