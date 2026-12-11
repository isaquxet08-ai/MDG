package com.example.fission.registry;

import com.example.fission.FissionMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** M1 创造模式物品栏：Fission Engineering。 */
public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FissionMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FISSION = TABS.register("fission",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fission"))
                    .icon(() -> new ItemStack(ModItems.NEUTRON_ORB.get()))
                    .displayItems((params, output) -> {
                        // M1 裂变核心
                        output.accept(ModItems.NEUTRON_ORB.get());
                        output.accept(ModItems.URANIUM_235_BLOCK_ITEM.get());
                        output.accept(Items.DISPENSER);
                        // 6 件核工程工具/设备
                        output.accept(ModItems.WRENCH.get());
                        output.accept(ModItems.PORTABLE_EMP.get());
                        output.accept(ModItems.GEIGER_COUNTER.get());
                        output.accept(ModItems.DECONTAMINATION_SPRAY.get());
                        output.accept(ModItems.ACCESS_ROD.get());
                        output.accept(ModItems.FUEL_ROD.get());
                    })
                    .build());
}
