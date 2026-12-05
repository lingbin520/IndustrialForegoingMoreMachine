package com.ifmore.machine.registry;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.machine.IndustrialFurnaceBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 方块实体类型的注册表。
 */
public final class MMBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MoreMachine.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IndustrialFurnaceBlockEntity>> INDUSTRIAL_FURNACE =
            BLOCK_ENTITIES.register("industrial_furnace", () -> BlockEntityType.Builder
                    .of(IndustrialFurnaceBlockEntity::new, MMBlocks.INDUSTRIAL_FURNACE.get())
                    .build(null));

    private MMBlockEntities() {
    }
}
