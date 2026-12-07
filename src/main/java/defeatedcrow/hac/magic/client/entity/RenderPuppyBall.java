package defeatedcrow.hac.magic.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import defeatedcrow.hac.api.material.EntityRenderData;
import defeatedcrow.hac.magic.client.model.PuppyBallModel;
import defeatedcrow.hac.magic.material.entity.PuppyBallEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class RenderPuppyBall extends EntityRenderer<PuppyBallEntity> {

	protected PuppyBallModel model;

	public RenderPuppyBall(Context ctx) {
		super(ctx);
		this.model = new PuppyBallModel(ctx.bakeLayer(TEX.getLayerLocation()));
	}

	@Override
	public ResourceLocation getTextureLocation(PuppyBallEntity entity) {
		return TEX.getTextureLocation();
	}

	@Override
	public void render(PuppyBallEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		if (entity != null) {
			poseStack.pushPose();
			poseStack.translate(0F, 0F, 0F);
			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
			poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
			poseStack.scale(1.0F, 1.0F, 1.0F);
			VertexConsumer vertex = buffer.getBuffer(model.renderType(TEX.getTextureLocation()));
			this.model.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
			poseStack.popPose();
		}
		super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
	}

	public static final EntityRenderData TEX = new EntityRenderData("magic/puppy_ball_white", 1.0F, 0F);

}
