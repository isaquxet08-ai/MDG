package com.example.fission.client;

import com.example.fission.FissionMod;
import com.example.fission.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 客户端渲染注册 —— 【实机 bug1 修复核心】
 *
 * 紫黑方块 = 实体渲染器未注册；直接崩溃 = 注册时机/签名错误。
 * NeoForge 必须在 MOD 总线的 EntityRenderersEvent.RegisterRenderers 阶段注册，
 * 且渲染器构造器必须是 (EntityRendererProvider.Context) 单参。
 *
 * 该类用 @EventBusSubscriber(bus = MOD, value = CLIENT) 自动挂到 MOD 总线，
 * 无需手动调用，避免漏注册。
 */
@EventBusSubscriber(modid = FissionMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                (EntityType<com.example.fission.entity.NeutronBallEntity>)
                        ModEntities.NEUTRON_BALL.get(),
                NeutronBallRenderer::new);
    }
}
