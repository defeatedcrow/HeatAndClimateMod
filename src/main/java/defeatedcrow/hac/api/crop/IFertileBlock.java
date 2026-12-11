package defeatedcrow.hac.api.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface IFertileBlock {

	public int getFertile(BlockGetter level, BlockPos pos, BlockState state);

	default int getMulch(BlockGetter level, BlockPos pos, BlockState state) {
		return 0;
	}

	public BlockState fertileTargetSoil(int fertile, BlockState state);

	default BlockState mulchTargetSoil(int multi, BlockState state) {
		return state;
	}

}
