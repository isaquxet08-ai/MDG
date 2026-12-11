package com.example.fission.registry;

import com.example.fission.FissionMod;
import com.example.fission.item.AccessRodItem;
import com.example.fission.item.FissionToolItem;
import com.example.fission.item.GeigerCounterItem;
import com.example.fission.item.NeutronOrbItem;
import com.example.fission.item.PortableEmpItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** M1 物品注册：中子球 + 铀方块 + 6 件核工程工具/设备。 */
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

    // ---- 6 件核工程工具/设备（M1 仅外观与耐久，交互逻辑后续里程碑） ----
    /** 板手：拆装反应堆部件，耐久 250。 */
    public static final DeferredItem<FissionToolItem> WRENCH =
            ITEMS.registerItem("wrench", p -> new FissionToolItem(250));

    /** 便携 EMP：右键释放脉冲清中子球，耐久 100，冷却 5 秒。 */
    public static final DeferredItem<PortableEmpItem> PORTABLE_EMP =
            ITEMS.registerItem("portable_emp", PortableEmpItem::new);

    /** 盖革计数器：手持检测 10 格内铀-235方块，耐久 300。 */
    public static final DeferredItem<GeigerCounterItem> GEIGER_COUNTER =
            ITEMS.registerItem("geiger_counter", GeigerCounterItem::new);

    /** 去污喷雾剂：清除污染，耐久 200。 */
    public static final DeferredItem<FissionToolItem> DECONTAMINATION_SPRAY =
            ITEMS.registerItem("decontamination_spray", p -> new FissionToolItem(200));

    /** 权限棒：右键方块随机物理认证，耐久 1。 */
    public static final DeferredItem<AccessRodItem> ACCESS_ROD =
            ITEMS.registerItem("access_rod", AccessRodItem::new);

    /** 燃料棒：可插入反应堆的燃料元件，耐久 500。 */
    public static final DeferredItem<FissionToolItem> FUEL_ROD =
            ITEMS.registerItem("fuel_rod", p -> new FissionToolItem(500));
}
