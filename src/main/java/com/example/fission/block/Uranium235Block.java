package com.example.fission.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * M1 可裂变燃料方块：U-235  uranium_235_block。
 * 中子命中此方块才会触发分裂（见 NeutronSplit.isFuel）。
 * 自带微弱绿光（发光等级 7），实机里便于辨认燃料位置。
 */
public class Uranium235Block extends Block {

    public static final int LIGHT_LEVEL = 7;

    public Uranium235Block(BlockBehaviour.Properties props) {
        super(props.mapColor(MapColor.COLOR_GREEN)
                .strength(3.0f, 6.0f)
                .requiresCorrectToolForDrops()
                .lightLevel(state -> LIGHT_LEVEL));
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return LIGHT_LEVEL;
    }
}
