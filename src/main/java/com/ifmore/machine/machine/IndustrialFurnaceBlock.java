package com.ifmore.machine.machine;

import com.ifmore.machine.registry.MMBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 工业熔炉方块。
 *
 * <p>方块本身只负责：创建方块实体、注册 ticker、右键打开界面、被破坏时掉落里面的物品。
 * 真正的逻辑都在 {@link IndustrialFurnaceBlockEntity} 里。
 */
public class IndustrialFurnaceBlock extends BaseEntityBlock {

    public static final MapCodec<IndustrialFurnaceBlock> CODEC = simpleCodec(IndustrialFurnaceBlock::new);

    public IndustrialFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IndustrialFurnaceBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // 只在服务端执行逻辑，客户端只负责渲染和界面
        return level.isClientSide
                ? null
                : createTickerHelper(type, MMBlockEntities.INDUSTRIAL_FURNACE.get(), IndustrialFurnaceBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof IndustrialFurnaceBlockEntity furnace) {
            player.openMenu(furnace, pos);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof IndustrialFurnaceBlockEntity furnace) {
                Containers.dropContents(level, pos, furnace);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
