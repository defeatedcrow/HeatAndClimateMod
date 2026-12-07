package defeatedcrow.hac.magic.material.item;

import java.util.List;

import javax.annotation.Nullable;

import defeatedcrow.hac.api.magic.CharmType;
import defeatedcrow.hac.api.magic.IJewel;
import defeatedcrow.hac.api.magic.MagicColor;
import defeatedcrow.hac.core.network.packet.message.MsgEffectToC;
import defeatedcrow.hac.magic.MagicUtil;
import defeatedcrow.hac.magic.material.MagicInit;
import defeatedcrow.hac.magic.material.entity.PuppyBallEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class PuppyBallItem extends MagicMaterialItemDC implements IJewel {

	public PuppyBallItem(MagicColor c, String s, TagKey<Item> pair) {
		super(new Item.Properties().rarity(Rarity.COMMON).stacksTo(1), c, s, pair);
		defeatedcrow.hac.core.material.tabs.CreativeTabDC.add(MagicInit.MAGIC, this);
	}

	@Override
	public void appendHoverText(ItemStack item, @Nullable Level level, List<Component> list, TooltipFlag flag) {
		MutableComponent t1 = Component.translatable("dcs.tip.magic.puppy_ball").withStyle(ChatFormatting.GRAY);
		list.add(t1);
	}

	@Override
	public Item getItem() {
		return this;
	}

	@Override
	public CharmType getCharmType() {
		return CharmType.INSTANT;
	}

	@Override
	public Rarity getTier() {
		return Rarity.COMMON;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);
		HitResult res = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
		if (res.getType() == HitResult.Type.BLOCK) {
			return onBlockHit(level, player, hand, itemstack, (BlockHitResult) res);
		} else {
			return onEmptyHit(level, player, hand, itemstack);
		}
	}

	public InteractionResultHolder<ItemStack> onBlockHit(Level level, Player player, InteractionHand hand, ItemStack card, BlockHitResult res) {
		player.startUsingItem(hand);
		if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
			float boost = MagicUtil.getMagicBooster(player);
			if (onUsing(level, player, res.getBlockPos(), res.getDirection(), card, boost)) {
				MsgEffectToC.sendToClient(serverLevel, res.getBlockPos(), 31);
				if (!player.getAbilities().instabuild) {
					card.shrink(1);
				}
				player.awardStat(Stats.ITEM_USED.get(this));
				player.swing(hand, true);
			}
			return InteractionResultHolder.success(card);
		}
		return InteractionResultHolder.success(card);
	}

	public InteractionResultHolder<ItemStack> onEmptyHit(Level level, Player player, InteractionHand hand, ItemStack card) {
		player.startUsingItem(hand);
		if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
			float boost = MagicUtil.getMagicBooster(player);
			if (onUsing(level, player, player.blockPosition(), player.getDirection(), card, boost)) {
				MsgEffectToC.sendToClient(serverLevel, player.position().add(0D, 1.0D, 0D), 31);
				if (!player.getAbilities().instabuild) {
					card.shrink(1);
				}
				player.awardStat(Stats.ITEM_USED.get(this));
				player.swing(hand, true);
			}
			return InteractionResultHolder.success(card);
		}
		return InteractionResultHolder.success(card);
	}

	public boolean onUsing(Level level, Player player, BlockPos pos, Direction dir, ItemStack card, float boost) {
		if (level instanceof ServerLevel sl) {
			PuppyBallEntity ball = MagicInit.PUPPY_BALL_ENTITY.get().create(level);
			float health = 10.0F * boost;
			ball.setMaxHealth(health);
			ball.setPos(Vec3.atBottomCenterOf(pos.above()));
			ball.setYRot(0.0F);
			ball.setDeltaMovement(0D, 0.05D, 0D);
			if (player != null) {
				ball.setYRot(player.yHeadRotO);
			}
			level.addFreshEntity(ball);
		}
		return true;
	}

}
