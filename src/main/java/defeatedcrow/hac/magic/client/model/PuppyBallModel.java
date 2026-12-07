package defeatedcrow.hac.magic.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import defeatedcrow.hac.magic.material.entity.CrowTurretEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class PuppyBallModel extends EntityModel<CrowTurretEntity> {

	private final ModelPart base;

	public PuppyBallModel(ModelPart root) {
		this.base = root.getChild("base");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bb_main = partdefinition.addOrReplaceChild("base",
		    CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -6.0F, -3.0F, 8.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 12).addBox(-2.0F, -3.0F, -4.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(10, 12)
		        .addBox(1.0F, -9.0F, 1.0F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(16, 12).addBox(1.0F, -9.0F, 1.05F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(10, 12)
		        .addBox(-4.0F, -9.0F, 1.0F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).texOffs(16, 12).addBox(-4.0F, -9.0F, 1.05F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)),
		    PartPose.ZERO);

		return LayerDefinition.create(meshdefinition, 32, 15);
	}

	@Override
	public void setupAnim(CrowTurretEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch) {}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		base.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
