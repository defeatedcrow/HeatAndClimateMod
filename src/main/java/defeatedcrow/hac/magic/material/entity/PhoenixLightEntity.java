package defeatedcrow.hac.magic.material.entity;

import defeatedcrow.hac.api.magic.MagicColor;
import defeatedcrow.hac.api.util.DCState;
import defeatedcrow.hac.magic.material.MagicInit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class PhoenixLightEntity extends OwnableMagicEntity {

	public PhoenixLightEntity(EntityType<? extends OwnableMagicEntity> type, Level level) {
		super(type, level);
	}

	@Override
	public ItemStack getDropItem() {
		return ItemStack.EMPTY;
	}

	@Override
	public MagicColor getColor() {
		return MagicColor.WHITE;
	}

	@Override
	public void tick() {
		BlockState tile = this.level().getBlockState(this.blockPosition());
		if (tile != null && tile.is(MagicInit.PHOENIX_CAULDRON.get()) && DCState.getBool(tile, DCState.LIT)) {
			if (this.level().isClientSide) {
				if (this.level().random.nextBoolean()) {
					double d0 = this.position().x - 0.05D + this.level().random.nextDouble() * 0.1D;
					double d1 = this.position().y + 0.5D;
					double d2 = this.position().z - 0.05D + this.level().random.nextDouble() * 0.1D;
					level().addParticle(ParticleTypes.SMOKE, d0, d1, d2, 0.0D, 0.05D, 0.0D);
				}
			}
		} else {
			this.discard();
		}

	}

}
