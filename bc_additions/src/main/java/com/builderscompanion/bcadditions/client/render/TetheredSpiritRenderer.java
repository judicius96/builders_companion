package com.builderscompanion.bcadditions.client.render;

import com.builderscompanion.bcadditions.BCAdditions;
import com.builderscompanion.bcadditions.entity.TetheredSpiritEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class TetheredSpiritRenderer extends EntityRenderer<TetheredSpiritEntity> {

    private static final ResourceLocation TEX_SOUL_1 =
            new ResourceLocation(BCAdditions.MODID, "textures/entity/tethered_spirit/soul1.png");
    private static final ResourceLocation TEX_SOUL_2 =
            new ResourceLocation(BCAdditions.MODID, "textures/entity/tethered_spirit/soul2.png");

    public TetheredSpiritRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(TetheredSpiritEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {

        poseStack.pushPose();

        // Lift it a bit so it doesn't look like it's sitting on the block
        poseStack.translate(0.0D, 0.75D, 0.0D);

        // Billboard
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));

        float scale = 0.75F;
        poseStack.scale(scale, scale, scale);

        float alpha = entity.getRenderAlpha();
        int a = (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F);

        int r, g, b;
        if (entity.isFreed()) {
            // untethered = cyan
            r = 120;
            g = 220;
            b = 255;
        } else {
            // tethered = red
            r = 255;
            g = 80;
            b = 80;
        }

        ResourceLocation tex = entity.isFreed() ? TEX_SOUL_1 : TEX_SOUL_2;

        // ✅ Translucent = smooth alpha + soft PNG edges
        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityTranslucent(tex));

        float x0 = -0.5F, x1 = 0.5F;
        float y0 = -0.5F, y1 = 0.5F;

        PoseStack.Pose last = poseStack.last();
        Matrix4f pose = last.pose();
        Matrix3f normal = last.normal();

        // bottom-left, top-left, top-right, bottom-right
        vc.vertex(pose, x0, y0, 0.0F).color(r, g, b, a).uv(0.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normal, 0, 0, 1).endVertex();
        vc.vertex(pose, x0, y1, 0.0F).color(r, g, b, a).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normal, 0, 0, 1).endVertex();
        vc.vertex(pose, x1, y1, 0.0F).color(r, g, b, a).uv(1.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normal, 0, 0, 1).endVertex();
        vc.vertex(pose, x1, y0, 0.0F).color(r, g, b, a).uv(1.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(normal, 0, 0, 1).endVertex();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(TetheredSpiritEntity entity) {
        return entity.isFreed() ? TEX_SOUL_1 : TEX_SOUL_2;
    }
}
