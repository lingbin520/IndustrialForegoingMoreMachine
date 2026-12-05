package com.ifmore.machine.generator;

import com.ifmore.machine.registry.MMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 三种端口的公共基类。
 *
 * <p>端口本身不判断结构是否成形：能量端口会一直尝试把缓存里的电往相邻方块送，
 * 物品 / 流体端口则只是被动地提供缓存，由控制器在发电时取用。
 */
public abstract class LowCombustionPortBlock extends BaseEntityBlock {

    private final LowCombustionPortType portType;

    protected LowCombustionPortBlock(LowCombustionPortType portType, Properties properties) {
        super(properties);
        this.portType = portType;
    }

    public LowCombustionPortType getPortType() {
        return portType;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LowCombustionPortBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        // 只有能量端口需要每 tick 推送能量
        if (level.isClientSide || portType != LowCombustionPortType.ENERGY) {
            return null;
        }
        return createTickerHelper(blockEntityType, MMBlockEntities.LOW_COMBUSTION_PORT.get(),
                LowCombustionPortBlockEntity::energyTick);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof LowCombustionPortBlockEntity port) {
                Containers.dropContents(level, pos, port);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
