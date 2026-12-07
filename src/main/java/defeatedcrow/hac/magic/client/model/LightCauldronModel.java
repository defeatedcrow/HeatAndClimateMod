package defeatedcrow.hac.magic.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import defeatedcrow.hac.core.material.entity.ChairEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class LightCauldronModel extends EntityModel<ChairEntity> {

	private final ModelPart base;

	public LightCauldronModel(ModelPart root) {
		this.base = root.getChild("base");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition base = partdefinition.addOrReplaceChild("base",
		    CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 7).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 19)
		        .addBox(-7.0F, -3.0F, 5.0F, 14.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(31, 1).addBox(-7.0F, -3.0F, -5.0F, 2.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 23)
		        .addBox(-8.0F, -5.0F, 7.0F, 16.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(34, 13).addBox(-8.0F, -5.0F, -7.0F, 1.0F, 2.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(39, 1)
		        .addBox(-4.0F, -2.2F, -4.0F, 8.0F, 0.0F, 8.0F, new CubeDeformation(0.0F)),
		    PartPose.ZERO);

		PartDefinition cube_r1 = base.addOrReplaceChild("cube_r1",
		    CubeListBuilder.create().texOffs(34, 13).addBox(-8.0F, -5.0F, -7.0F, 1.0F, 2.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(0, 23).addBox(-8.0F, -5.0F, 7.0F, 16.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(31, 1)
		        .addBox(-7.0F, -3.0F, -5.0F, 2.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 19).addBox(-7.0F, -3.0F, 5.0F, 14.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
		    PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}

	@Override
	public void setupAnim(ChairEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		base.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
