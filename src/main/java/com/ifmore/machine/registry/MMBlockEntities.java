package com.ifmore.machine.registry;

import com.ifmore.machine.MoreMachine;
import com.ifmore.machine.generator.LowCombustionControllerBlockEntity;
import com.ifmore.machine.generator.LowCombustionPortBlockEntity;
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

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LowCombustionControllerBlockEntity>> LOW_COMBUSTION_CONTROLLER =
            BLOCK_ENTITIES.register("low_combustion_controller", () -> BlockEntityType.Builder
                    .of(LowCombustionControllerBlockEntity::new, MMBlocks.LOW_COMBUSTION_CONTROLLER.get())
                    .build(null));

    /** 三种端口共用一个方块实体类型，具体是哪种端口由方块本身决定。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LowCombustionPortBlockEntity>> LOW_COMBUSTION_PORT =
            BLOCK_ENTITIES.register("low_combustion_port", () -> BlockEntityType.Builder
                    .of(LowCombustionPortBlockEntity::new,
                            MMBlocks.LOW_COMBUSTION_ENERGY_PORT.get(),
                            MMBlocks.LOW_COMBUSTION_ITEM_PORT.get(),
                            MMBlocks.LOW_COMBUSTION_FLUID_PORT.get())
                    .build(null));

    private MMBlockEntities() {
    }
}
