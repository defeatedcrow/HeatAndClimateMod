package defeatedcrow.hac.food.material.block;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;

import defeatedcrow.hac.api.material.IRapidCollectables;
import defeatedcrow.hac.core.json.JsonModelDC;
import defeatedcrow.hac.core.json.JsonModelSimpleDC;
import defeatedcrow.hac.core.material.block.BlockDC;
import defeatedcrow.hac.core.util.DCUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

public class LeafMoldBlock extends BlockDC implements IRapidCollectables {

	final String name;
	private String domain = "container";
	private final Supplier<Item> dropItem;
	private final boolean force;

	public LeafMoldBlock(String s, Supplier<Item> drop, boolean forceDrop) {
		super(getProp());
		name = s;
		dropItem = drop;
		force = forceDrop;
	}

	public static BlockBehaviour.Properties getProp() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).instabreak().sound(SoundType.GRASS);
	}

	private Item getItem() {
		return dropItem != null ? dropItem.get() : Items.AIR;
	}

	@Override
	public ItemStack getMainDrop() {
		return new ItemStack(getItem());
	}

	@Override
	public ItemStack getSilkyDrop() {
		return new ItemStack(this);
	}

	@Override
	public List<ItemStack> getAdditionalDrop(BlockState state, ItemStack tool, Entity entity, @Nullable BlockEntity tile) {
		List<ItemStack> ret = Lists.newArrayList();
		int luck = 2;
		int l = 0;
		if (!tool.isEmpty() && tool.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE) > 0) {
			l = tool.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE);
			luck += l;
		}
		ret.add(new ItemStack(getItem(), 1 + DCUtil.rand.nextInt(luck)));
		return ret;
	}

	@Override
	public String getRegistryName() {
		return domain + "/" + name;
	}

	@Override
	public List<JsonModelDC> getBlockModel() {
		return ImmutableList.of(new JsonModelDC("minecraft:block/cube_all", ImmutableMap.of("all", "dcs_climate:block/container/" + name)));
	}

	@Override
	public List<String> getModelNameSuffix() {
		return Lists.newArrayList();
	}

	@Override
	public JsonModelSimpleDC getItemModel() {
		return new JsonModelSimpleDC("dcs_climate:block/" + getRegistryName() + "_0");
	}

	@Override
	public BlockType getDropType() {
		return BlockType.NORMAL;
	}

	@Override
	public ToolType getToolType() {
		return ToolType.SHOVEL;
	}

	@Override
	public int getToolTier() {
		return 0;
	}

	/* IRapidCollectables */

	@Override
	public TagKey<Item> collectableToolTag() {
		return ItemTags.SHOVELS;
	}

	@Override
	public List<ItemStack> getDropList(Level level, BlockPos pos, BlockState state, ItemStack tool) {
		List<ItemStack> ret = Lists.newArrayList();
		int count = 1;
		if (force) {
			count = 9;
		} else {
			int luck = 2;
			if (!tool.isEmpty() && tool.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE) > 0) {
				luck += tool.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE);
			}
			count = 2 + DCUtil.rand.nextInt(luck);
		}
		ret.add(new ItemStack(getItem(), count));
		return ret;
	}

	@Override
	public boolean doCollect(Level level, BlockPos pos, BlockState state, @Nullable Player player, ItemStack tool) {
		ItemEntity drop;
		int count = 1;
		if (force) {
			count = 9;
		} else {
			int luck = 2;
			if (!tool.isEmpty() && tool.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE) > 0) {
				luck += tool.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE);
			}
			count = 2 + DCUtil.rand.nextInt(luck);
		}
		ItemStack ret = new ItemStack(getItem(), count);
		if (player != null) {
			drop = new ItemEntity(level, player.getX(), player.getY() + 0.15D, player.getZ(), ret);
		} else {
			drop = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.15D, pos.getZ() + 0.5D, ret);
		}
		if (drop != null && !level.isClientSide) {
			level.addFreshEntity(drop);
			level.removeBlock(pos, false);
		}
		return true;
	}

}
