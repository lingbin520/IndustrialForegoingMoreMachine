package com.ifmore.machine.registry;

import com.ifmore.machine.MoreMachine;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 所有物品的注册表。
 */
public final class MMItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MoreMachine.MOD_ID);

    /** 工业熔炉的方块物品。 */
    public static final DeferredItem<BlockItem> INDUSTRIAL_FURNACE = ITEMS.register(
            "industrial_furnace",
            () -> new BlockItem(MMBlocks.INDUSTRIAL_FURNACE.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_COMBUSTION_CASING = ITEMS.register(
            "low_combustion_casing",
            () -> new BlockItem(MMBlocks.LOW_COMBUSTION_CASING.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_COMBUSTION_CORE = ITEMS.register(
            "low_combustion_core",
            () -> new BlockItem(MMBlocks.LOW_COMBUSTION_CORE.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_COMBUSTION_CONTROLLER = ITEMS.register(
            "low_combustion_controller",
            () -> new BlockItem(MMBlocks.LOW_COMBUSTION_CONTROLLER.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_COMBUSTION_ENERGY_PORT = ITEMS.register(
            "low_combustion_energy_port",
            () -> new BlockItem(MMBlocks.LOW_COMBUSTION_ENERGY_PORT.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_COMBUSTION_ITEM_PORT = ITEMS.register(
            "low_combustion_item_port",
            () -> new BlockItem(MMBlocks.LOW_COMBUSTION_ITEM_PORT.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> LOW_COMBUSTION_FLUID_PORT = ITEMS.register(
            "low_combustion_fluid_port",
            () -> new BlockItem(MMBlocks.LOW_COMBUSTION_FLUID_PORT.get(), new Item.Properties()));

    private MMItems() {
    }
}
