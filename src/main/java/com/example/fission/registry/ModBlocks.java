package com.example.fission.registry;

import com.example.fission.FissionMod;
import com.example.fission.block.Uranium235Block;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** M1 方块注册。 */
public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(FissionMod.MODID);

    public static final DeferredBlock<Uranium235Block> URANIUM_235_BLOCK =
            BLOCKS.registerBlock("uranium_235_block", Uranium235Block::new,
                    BlockBehaviour.Properties.of());
}
