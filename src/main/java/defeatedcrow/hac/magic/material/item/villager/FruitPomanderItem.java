package defeatedcrow.hac.magic.material.item.villager;

import java.util.List;

import javax.annotation.Nullable;

import defeatedcrow.hac.api.magic.CharmType;
import defeatedcrow.hac.api.magic.IJewel;
import defeatedcrow.hac.api.magic.MagicColor;
import defeatedcrow.hac.core.network.packet.message.MsgEffectToC;
import defeatedcrow.hac.core.util.DCUtil;
import defeatedcrow.hac.magic.material.MagicInit;
import defeatedcrow.hac.magic.material.item.MagicMaterialItemDC;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class FruitPomanderItem extends MagicMaterialItemDC implements IJewel {

	public FruitPomanderItem(MagicColor c, String s, TagKey<Item> pair) {
		super(new Item.Properties().rarity(Rarity.COMMON), c, s, pair);
		defeatedcrow.hac.core.material.tabs.CreativeTabDC.add(MagicInit.MAGIC, this);
	}

	@Override
	public void appendHoverText(ItemStack item, @Nullable Level level, List<Component> list, TooltipFlag flag) {
		MutableComponent t1 = Component.translatable("dcs.tip.magic.villager.desc").withStyle(ChatFormatting.DARK_GREEN);
		MutableComponent t2 = Component.translatable("dcs.tip.magic.villager.pomander").withStyle(ChatFormatting.GRAY);
		list.add(t1);
		list.add(t2);
	}

	@Override
	public Item getItem() {
		return this;
	}

	@Override
	public CharmType getCharmType() {
		return CharmType.DEFFENCE;
	}

	@Override
	public Rarity getTier() {
		return Rarity.COMMON;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);
		HitResult res = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
		if (player != null && player.isCrouching() && res.getType() == HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(itemstack);
		} else if (res.getType() == HitResult.Type.ENTITY) {
			Entity target = ((EntityHitResult) res).getEntity();
			if (target instanceof LivingEntity living) {
				InteractionResult ret = interactLivingEntity(itemstack, player, living, hand);
				return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide);
			} else {
				return InteractionResultHolder.pass(itemstack);
			}
		} else {
			return InteractionResultHolder.pass(itemstack);
		}
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack charm, Player player, LivingEntity entity, InteractionHand hand) {
		if (entity instanceof Villager villager && player.level() instanceof ServerLevel serverLevel) {
			ItemStack offHand = villager.getItemBySlot(EquipmentSlot.OFFHAND);
			if (!DCUtil.isEmpty(offHand)) {
				villager.spawnAtLocation(offHand.copy());
				villager.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
			}
			villager.setItemSlot(EquipmentSlot.OFFHAND, charm.split(1));
			MsgEffectToC.sendToClient(serverLevel, villager.position(), 31);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

}
