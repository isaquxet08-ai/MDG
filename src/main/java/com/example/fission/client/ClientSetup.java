package com.example.fission.client;

import com.example.fission.FissionMod;
import com.example.fission.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 客户端渲染注册 —— 【实机 bug1 修复核心】
 *
 * 紫黑方块 = 实体渲染器未注册；直接崩溃 = 注册时机/签名错误。
 * NeoForge 必须在 MOD 总线的 EntityRenderersEvent.RegisterRenderers 阶段注册。
 *
 * 【渲染修复】中子球改用原版雪球同款 ThrownItemRenderer——它渲染实体
 * getItem() 返回的物品 sprite。原来的自定义 billboard 渲染器不可见，
 * 且 getDefaultItem() 返回 AIR（画空气），现已改为返回可见的雪球物品。
 *
 * 该类用 @EventBusSubscriber(bus = MOD, value = CLIENT) 自动挂到 MOD 总线。
 */
@EventBusSubscriber(modid = FissionMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                (EntityType<com.example.fission.entity.NeutronBallEntity>)
                        ModEntities.NEUTRON_BALL.get(),
                ThrownItemRenderer::new);
    }
}
