package defeatedcrow.hac.food.material.block;

import defeatedcrow.hac.api.crop.CropType;
import defeatedcrow.hac.api.crop.IClimateCrop;
import defeatedcrow.hac.api.util.DCState;
import defeatedcrow.hac.api.util.TagKeyDC;
import defeatedcrow.hac.core.DCLogger;
import defeatedcrow.hac.core.climate.DCTimeHelper;
import defeatedcrow.hac.food.material.FoodInit;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FertileBlockTile extends BlockEntity {

	private CropType currentPlant = CropType.NONE;
	private int continuousYear = 0;
	private int lastYear = 0;

	public FertileBlockTile(BlockPos pos, BlockState state) {
		super(FoodInit.FERTILE_TILE.get(), pos, state);
	}

	public CropType getCurrentPlant() {
		return currentPlant;
	}

	public int getYear() {
		return continuousYear;
	}

	public boolean isInContinuousCropping(IClimateCrop crop) {
		if (crop == null || getCurrentPlant() == CropType.NONE)
			return false;
		if (getCurrentPlant() == crop.getFamily()) {
			return true;
		}
		return false;
	}

	public boolean isContinuousFailure(IClimateCrop crop) {
		if (crop == null || getCurrentPlant() == CropType.NONE)
			return false;
		if (crop.getContinuousRegistance(crop.getTier()) >= 5)
			return false;
		if (getCurrentPlant() == crop.getFamily()) {
			return getYear() > crop.getContinuousRegistance(crop.getTier());
		}
		return false;
	}

	public void updateContinuous(BlockState state) {
		DCLogger.debugInfoLog("continuous test :" + state.toString());
		if (state.getBlock() instanceof IClimateCrop crop) {
			DCLogger.debugInfoLog("continuous test :" + crop.getFamily());
			int year = DCTimeHelper.getYear(getLevel());
			if (getCurrentPlant() != crop.getFamily()) {
				lastYear = year;
				continuousYear = 0;
				currentPlant = crop.getFamily();
			} else if (year > lastYear) {
				lastYear = year;
				continuousYear++;
			}
		} else {
			resetContinuous();
		}
	}

	public void resetContinuous() {
		currentPlant = CropType.TRADING;
		continuousYear = 0;
	}

	protected void updateSoil() {
		BlockState state = this.getBlockState();
		int fertile = DCState.getInt(state, DCState.FERTILE);
		if (fertile > 0) {
			fertile--;
		}
		int mulch = DCState.getInt(state, DCState.MULCH);
		if (mulch > 0) {
			mulch--;
		}
		getLevel().setBlock(getBlockPos(), state.setValue(DCState.FERTILE, fertile).setValue(DCState.MULCH, mulch), 3);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return this.saveWithoutMetadata();
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		loadTag(tag);
	}

	public void loadTag(CompoundTag tag) {
		if (tag.contains(TagKeyDC.CROP)) {
			String name = tag.getString(TagKeyDC.CROP);
			currentPlant = CropType.getFromName(name);
		}
		if (tag.contains(TagKeyDC.CROP_CONTINUOUS)) {
			continuousYear = tag.getInt(TagKeyDC.CROP_CONTINUOUS);
		}
		if (tag.contains(TagKeyDC.YEAR)) {
			lastYear = tag.getInt(TagKeyDC.YEAR);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		writeTag(tag);
	}

	public void writeTag(CompoundTag tag) {
		if (currentPlant != null) {
			tag.putString(TagKeyDC.CROP, currentPlant.toString());
		} else {
			tag.putString(TagKeyDC.CROP, "NONE");
		}
		tag.putInt(TagKeyDC.CROP_CONTINUOUS, continuousYear);
		tag.putInt(TagKeyDC.YEAR, lastYear);
	}

}
