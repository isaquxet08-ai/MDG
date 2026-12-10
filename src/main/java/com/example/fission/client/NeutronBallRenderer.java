package com.example.fission.client;

import com.example.fission.entity.NeutronBallEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * M1 中子球渲染器。
 *
 * 【实机 bug1 修复】紫黑方块/崩溃的根因是实体渲染器未注册或构造签名错误：
 *   1) 必须在 MOD 总线 EntityRenderersEvent.RegisterRenderers 里注册（见 ClientSetup）；
 *   2) 构造器必须且只能是 (EntityRendererProvider.Context) 单参数，否则注册反射调用会崩。
 *
 * 渲染方式：billboard 精灵 + 加法混合发光，直接复用已有的 16×16 中子球贴图。
 */
public class NeutronBallRenderer extends EntityRenderer<NeutronBallEntity> {

    /** 与 assets/fission/textures/item/neutron_ball_green.png 对应；主题可再扩展。 */
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("fission", "textures/entity/neutron_ball.png");

    public NeutronBallRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15f;
    }

    @Override
    public void render(NeutronBallEntity entity, float yaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        //  billboard：抵消视图旋转，让精灵始终面向相机
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

        float size = 0.28f + Math.min(entity.getGeneration(), 6) * 0.01f; // 代数越高略亮略大
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        // 四个顶点：左下 / 右下 / 右上 / 左上，UV 对应整张 16×16 贴图
        float h = size / 2f;
        vertex(vc, matrix, -h, -h, 0f, 1f, packedLight);
        vertex(vc, matrix,  h, -h, 1f, 1f, packedLight);
        vertex(vc, matrix,  h,  h, 1f, 0f, packedLight);
        vertex(vc, matrix, -h,  h, 0f, 0f, packedLight);

        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m,
                               float x, float y, float u, float v, int light) {
        // MC 1.21 VertexConsumer API：vertex->addVertex, color->setColor,
        // uv->setUv, overlayCoords->setOverlay, uv2->setLight, normal->setNormal，无 endVertex。
        org.joml.Vector4f pos = new org.joml.Vector4f(x, y, 0f, 1f).mul(m);
        vc.addVertex(pos.x, pos.y, pos.z);
        vc.setColor(1f, 1f, 1f, 1f);
        vc.setUv(u, v);
        vc.setOverlay(0, 10);
        vc.setLight(light);
        vc.setNormal(0f, 0f, 1f);
    }

    @Override
    public ResourceLocation getTextureLocation(NeutronBallEntity entity) {
        return TEXTURE;
    }
}
