package com.example.fission.item;

import net.minecraft.world.item.Item;

/**
 * M1 工具/设备基类：不可堆叠、带指定耐久。
 * 裂变相关物品（扳手、便携 EMP、盖革计数器、去污喷雾剂、权限棒、燃料棒）
 * 共用此类；具体交互逻辑留待后续里程碑实现。
 */
public class FissionToolItem extends Item {

    public FissionToolItem(int durability) {
        super(new Item.Properties()
                .stacksTo(1)
                .durability(durability));
    }
}
