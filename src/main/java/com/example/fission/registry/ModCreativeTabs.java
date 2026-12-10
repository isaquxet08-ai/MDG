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
                        output.accept(ModItems.NEUTRON_ORB.get());
                        output.accept(ModItems.URANIUM_235_BLOCK_ITEM.get());
                        // 附赠发射器，方便实机测试发射中子球
                        output.accept(Items.DISPENSER);
                    })
                    .build());
}
