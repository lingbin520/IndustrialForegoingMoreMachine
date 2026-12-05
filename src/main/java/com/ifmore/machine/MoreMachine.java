package com.ifmore.machine;

import com.ifmore.machine.registry.MMBlockEntities;
import com.ifmore.machine.registry.MMBlocks;
import com.ifmore.machine.registry.MMCreativeTabs;
import com.ifmore.machine.registry.MMItems;
import com.ifmore.machine.registry.MMMenus;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.slf4j.Logger;

/**
 * Industrial Foregoing More Machine 的主类。
 *
 * <p>这个类只做三件事：
 * <ol>
 *     <li>把各个 {@code DeferredRegister} 挂到模组事件总线上；</li>
 *     <li>注册方块实体的能力（物品栏 / 能量），这样工业先锋的管道、机器才能和我们的机器交互；</li>
 *     <li>注册配置文件。</li>
 * </ol>
 */
@Mod(MoreMachine.MOD_ID)
public final class MoreMachine {

    /** 模组 ID，必须和 META-INF/neoforge.mods.toml 以及 gradle.properties 中的 mod_id 一致。 */
    public static final String MOD_ID = "ifmoremachine";

    public static final Logger LOGGER = LogUtils.getLogger();

    public MoreMachine(IEventBus modEventBus, ModContainer modContainer) {
        // 注册表：方块、物品、方块实体、菜单、创造模式物品栏
        MMBlocks.BLOCKS.register(modEventBus);
        MMItems.ITEMS.register(modEventBus);
        MMBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        MMMenus.MENUS.register(modEventBus);
        MMCreativeTabs.TABS.register(modEventBus);

        modEventBus.addListener(this::registerCapabilities);

        // 通用配置：机器耗电、速度等
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        LOGGER.info("Industrial Foregoing More Machine 已加载，准备为工业先锋添砖加瓦。");
    }

    /**
     * 注册方块实体能力。注册之后：
     * <ul>
     *     <li>工业先锋的传送带 / 物品抽取器可以从“输出槽”取货；</li>
     *     <li>工业先锋的发电机、能量线可以把电送进机器。</li>
     * </ul>
     */
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                MMBlockEntities.INDUSTRIAL_FURNACE.get(),
                (blockEntity, side) -> blockEntity.getInventory());

        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                MMBlockEntities.INDUSTRIAL_FURNACE.get(),
                (blockEntity, side) -> blockEntity.getEnergyStorage());
    }
}
