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

    private MMItems() {
    }
}
