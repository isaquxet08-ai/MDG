package com.example.fission.registry;

import com.example.fission.FissionMod;
import com.example.fission.item.NeutronOrbItem;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** M1 物品注册。 */
public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(FissionMod.MODID);

    /** 中子球：右键投掷，堆叠 16。 */
    public static final DeferredItem<NeutronOrbItem> NEUTRON_ORB =
            ITEMS.registerItem("neutron_orb", NeutronOrbItem::new);

    /** 铀-235 方块的方块物品形式。 */
    public static final DeferredItem<BlockItem> URANIUM_235_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem(ModBlocks.URANIUM_235_BLOCK);
}
