package com.example.fission;

import com.example.fission.registry.ModBlocks;
import com.example.fission.registry.ModCreativeTabs;
import com.example.fission.registry.ModDispenserBehaviors;
import com.example.fission.registry.ModEntities;
import com.example.fission.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** M1 核心裂变模组主入口（NeoForge 1.21+）。 */
@Mod(FissionMod.MODID)
public class FissionMod {
    public static final String MODID = "fission";

    public FissionMod(IEventBus modBus) {
        // 所有 DeferredRegister 必须挂到 MOD 总线
        ModEntities.ENTITIES.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);

        // 发射器行为在 common setup 注册（线程安全）
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModDispenserBehaviors::register);
    }
}
