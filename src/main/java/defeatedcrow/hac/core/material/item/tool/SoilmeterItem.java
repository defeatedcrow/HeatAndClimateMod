package defeatedcrow.hac.core.material.item.tool;

import java.util.List;

import javax.annotation.Nullable;

import defeatedcrow.hac.api.crop.CropType;
import defeatedcrow.hac.api.crop.IClimateCrop;
import defeatedcrow.hac.api.crop.IFertileBlock;
import defeatedcrow.hac.api.util.DCState;
import defeatedcrow.hac.core.material.CoreInit;
import defeatedcrow.hac.core.tag.TagDC;
import defeatedcrow.hac.food.material.block.FertileBlockTile;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class SoilmeterItem extends CraftingItemDC {

	public SoilmeterItem(String n) {
		super(n, new Item.Properties().stacksTo(1), TagDC.ItemTag.CRAFT_SOILMETER);
		defeatedcrow.hac.core.material.tabs.CreativeTabDC.add(CoreInit.MACHINE, this);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);
		HitResult res = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
		if (res.getType() == HitResult.Type.BLOCK) {
			return onBlockHit(level, player, hand, itemstack, (BlockHitResult) res);
		} else {
			return InteractionResultHolder.fail(itemstack);
		}
	}

	public InteractionResultHolder<ItemStack> onBlockHit(Level level, Player player, InteractionHand hand, ItemStack card, BlockHitResult res) {
		player.startUsingItem(hand);
		if (res != null) {
			BlockEntity tile = level.getBlockEntity(res.getBlockPos());
			BlockState state = level.getBlockState(res.getBlockPos());
			MutableComponent mesF = Component.translatable("dcs.tip.soilmeter.fertile");
			MutableComponent mesM = Component.translatable("dcs.tip.soilmeter.mulch");
			MutableComponent mesD = Component.translatable("dcs.tip.soilmeter.drainage");
			MutableComponent mesC = Component.translatable("dcs.tip.soilmeter.crop");
			MutableComponent mesY = Component.translatable("dcs.tip.soilmeter.year");
			int f = -1;
			int m = -1;
			int d = -1;
			CropType crop = CropType.NONE;
			int y = -1;
			if (state.getBlock() instanceof IClimateCrop || state.getBlock() instanceof CropBlock) {
				if (DCState.getBool(state, DCState.DOUBLE)) {
					tile = level.getBlockEntity(res.getBlockPos().below(2));
					state = level.getBlockState(res.getBlockPos().below(2));
				} else {
					tile = level.getBlockEntity(res.getBlockPos().below());
					state = level.getBlockState(res.getBlockPos().below());
				}
			}
			if (state.getBlock() instanceof IFertileBlock soil) {
				f = soil.getFertile(level, res.getBlockPos(), state) * 10;
				m = soil.getMulch(level, res.getBlockPos(), state) * 50;
				d = soil.getDrainage(level, res.getBlockPos(), state);
			}
			if (tile instanceof FertileBlockTile soilTile) {
				crop = soilTile.getCurrentPlant();
				y = soilTile.getYear();
			}
			if (!level.isClientSide && player instanceof ServerPlayer sp) {
				mesF.append(Component.literal(": ")).append(Component.literal(f < 0 ? "N/A" : f + "%")).withStyle(ChatFormatting.GRAY);
				sp.sendSystemMessage(mesF);
				mesM.append(Component.literal(": ")).withStyle(ChatFormatting.GRAY)
				    .append(m <= 0 ? Component.translatable("dcs.tip.soilmeter.mulch_not").withStyle(ChatFormatting.GRAY) : Component.translatable("dcs.tip.soilmeter.mulched").withStyle(ChatFormatting.DARK_GREEN));
				sp.sendSystemMessage(mesM);
				mesD.append(Component.literal(": ")).withStyle(ChatFormatting.GRAY).append(d == 2 ? Component.translatable("dcs.tip.soilmeter.drainage.2").withStyle(ChatFormatting.DARK_RED)
				    : d == 0 ? Component.translatable("dcs.tip.soilmeter.drainage.0").withStyle(ChatFormatting.DARK_AQUA) : Component.translatable("dcs.tip.soilmeter.drainage.1").withStyle(ChatFormatting.GRAY));
				sp.sendSystemMessage(mesD);
				mesC.append(Component.literal(": ")).append(crop == CropType.NONE || crop == CropType.TRADING ? Component.literal("N/A") : crop.localize()).withStyle(ChatFormatting.GRAY);
				sp.sendSystemMessage(mesC);
				if (crop != CropType.NONE && crop != CropType.TRADING) {
					mesY.append(Component.literal(": ")).append(y <= 0 ? Component.literal("-") : Component.translatable(String.format("dcs.tip.soilmeter.year_count", y))).withStyle(ChatFormatting.GRAY);
					sp.sendSystemMessage(mesY);
				}
				player.swing(hand, true);
			}
			level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
			return InteractionResultHolder.success(card);
		}
		return InteractionResultHolder.pass(card);
	}

	@Override
	public void advTooltipText(ItemStack item, @Nullable BlockGetter level, List<Component> list, boolean flag) {
		MutableComponent tasteName = Component.translatable("dcs.tip.checker");
		tasteName.withStyle(ChatFormatting.GRAY);
		list.add(tasteName);
	}

}
