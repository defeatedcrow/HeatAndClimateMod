package defeatedcrow.hac.magic.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;

import defeatedcrow.hac.api.material.EntityRenderData;
import defeatedcrow.hac.magic.client.model.LightCauldronModel;
import defeatedcrow.hac.magic.material.entity.OwnableMagicEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class RenderLightCauldron extends EntityRenderer<OwnableMagicEntity> {

	protected LightCauldronModel model;
	private BlockRenderDispatcher renderer;

	public RenderLightCauldron(Context ctx) {
		super(ctx);
		this.model = new LightCauldronModel(ctx.bakeLayer(TEX.getLayerLocation()));
		renderer = ctx.getBlockRenderDispatcher();
	}

	@Override
	public ResourceLocation getTextureLocation(OwnableMagicEntity entity) {
		return TEX.getTextureLocation();
	}

	@Override
	public void render(OwnableMagicEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		if (entity != null) {
			int i = 15728880;
			int j = i % 65536;
			int k = i / 65536;
			int l = j | k << 16;

			//			poseStack.pushPose();
			//			poseStack.translate(0F, 0F, 0F);
			//			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
			//			poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
			//			poseStack.scale(1F, 1F, 1F);
			//			VertexConsumer vertex = buffer.getBuffer(model.renderType(TEX.getTextureLocation()));
			//			this.model.renderToBuffer(poseStack, vertex, l, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
			//			poseStack.popPose();

			BlockState fire = Blocks.FIRE.defaultBlockState();
			float f3 = 0.85F;
			float f4 = 1F - f3;
			f4 *= 0.5F;
			f4 -= 0.5F;

			poseStack.pushPose();
			poseStack.translate(f4, 0.25D, f4);
			poseStack.scale(f3, f3, f3);
			this.renderer.renderSingleBlock(fire, poseStack, buffer, l, OverlayTexture.NO_OVERLAY);
			poseStack.popPose();
		}
		super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
	}

	public static final EntityRenderData TEX = new EntityRenderData("magic/phoenix_light_cauldron", 1.0F, 0F);

}
