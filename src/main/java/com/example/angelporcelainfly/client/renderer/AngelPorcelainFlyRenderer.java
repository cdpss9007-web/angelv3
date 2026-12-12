package com.example.angelporcelainfly.client.renderer;

import com.example.angelporcelainfly.AngelPorcelainFlyMod;
import com.example.angelporcelainfly.client.model.AngelPorcelainFlyModel;
import com.example.angelporcelainfly.entity.AngelPorcelainFlyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class AngelPorcelainFlyRenderer extends MobRenderer<AngelPorcelainFlyEntity, AngelPorcelainFlyModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AngelPorcelainFlyMod.MOD_ID, "textures/entity/angel_porcelain_fly.png");

    private static final ResourceLocation GLOW_WHITE_TEX =
            ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public AngelPorcelainFlyRenderer(EntityRendererProvider.Context context) {
        super(context, new AngelPorcelainFlyModel(context.bakeLayer(AngelPorcelainFlyModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(AngelPorcelainFlyEntity entity) {
        return TEXTURE;
    }

    @Nullable
    @Override
    protected RenderType getRenderType(AngelPorcelainFlyEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        ResourceLocation texture = this.getTextureLocation(entity);
        if (translucent) {
            return RenderType.itemEntityTranslucentCull(texture);
        } else if (bodyVisible) {
            return RenderType.entityCutoutNoCull(texture);
        } else {
            return glowing ? RenderType.outline(texture) : null;
        }
    }

    @Override
    public void render(AngelPorcelainFlyEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        if (!entity.isInvisible() && !entity.isStatueMode()) {
            renderBackPlatinumGoldHalo(entity, partialTicks, poseStack, buffer);
        }
    }

    private void renderBackPlatinumGoldHalo(AngelPorcelainFlyEntity entity, float partialTicks,
                                            PoseStack poseStack, MultiBufferSource buffer) {
        poseStack.pushPose();

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float tilt = entity.getFlightTilt(partialTicks);
        float time = entity.tickCount + partialTicks;

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.translate(0.0F, 0.92F, -0.22F);
        poseStack.mulPose(Axis.XP.rotation(tilt));

        float pulse = 0.88F + Mth.sin(time * 0.16F) * 0.12F;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(GLOW_WHITE_TEX));

        for (int i = 0; i < 8; i++) {
            poseStack.pushPose();
            float rayAngle = i * 45.0F + time * 1.4F;
            poseStack.mulPose(Axis.ZP.rotationDegrees(rayAngle));

            float length = ((i % 2 == 0) ? 0.85F : 0.62F) * pulse;
            float width = (i % 2 == 0) ? 0.14F : 0.10F;

            Matrix4f mat = poseStack.last().pose();
            addGlowVertex(vc, mat, -width * 0.4F, 0.0F, 0.0F, 255, 250, 232, 150);
            addGlowVertex(vc, mat, width * 0.4F, 0.0F, 0.0F, 255, 250, 232, 150);
            addGlowVertex(vc, mat, width, length, -0.04F, 245, 205, 105, 0);
            addGlowVertex(vc, mat, -width, length, -0.04F, 245, 205, 105, 0);

            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void addGlowVertex(VertexConsumer vc, Matrix4f mat,
                                      float x, float y, float z,
                                      int r, int g, int b, int a) {
        vc.addVertex(mat, x, y, z)
                .setColor(r, g, b, a)
                .setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 0.0F, -1.0F);
    }
}
