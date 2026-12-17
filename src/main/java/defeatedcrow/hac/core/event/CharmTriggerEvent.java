package defeatedcrow.hac.core.event;

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.google.common.collect.Lists;

import defeatedcrow.hac.api.magic.CharmType;
import defeatedcrow.hac.api.magic.IJewelCharm;
import defeatedcrow.hac.api.magic.MagicColor;
import defeatedcrow.hac.core.ClimateCore;
import defeatedcrow.hac.core.config.ConfigCommonBuilder;
import defeatedcrow.hac.core.material.CoreInit;
import defeatedcrow.hac.core.network.packet.message.MsgLeftClickToS;
import defeatedcrow.hac.core.util.DCItemUtil;
import defeatedcrow.hac.core.util.DCUtil;
import defeatedcrow.hac.food.material.FoodInit;
import defeatedcrow.hac.magic.MagicUtil;
import defeatedcrow.hac.magic.material.MagicInit;
import defeatedcrow.hac.magic.material.entity.MagicPictureEntity;
import defeatedcrow.hac.magic.material.item.InertElementItem;
import defeatedcrow.hac.magic.material.item.jems.RodBlack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.PotionColorCalculationEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CharmTriggerEvent {

	public static void onAttack(LivingAttackEvent event) {
		LivingEntity living = event.getEntity();
		DamageSource source = event.getSource();
		float amount = event.getAmount();
		boolean b2 = false;
		if (living == null || !living.isAlive())
			return;

		if (source.getEntity() instanceof LivingEntity attacker) {
			ArrayList<ItemStack> attCharms = MagicUtil.getCharms(attacker, CharmType.ATTACK);
			for (ItemStack c2 : attCharms) {
				if (!c2.isEmpty() && c2.getItem() instanceof IJewelCharm charm) {
					if (charm.isActive(attacker, c2)) {
						if (charm.onAttacking(attacker, living, source, amount, c2)) {
							b2 = true;
							charm.onConsumeResource(attacker, c2);
						}
					}
				}
			}

			// tracer
			if (living.hasEffect(CoreInit.TRACER.get())) {
				int f = living.getEffect(CoreInit.TRACER.get()).getAmplifier() + 1;
				MobEffectInstance glow = new MobEffectInstance(MobEffects.GLOWING, 600 * f, 0);
				attacker.addEffect(glow);
			}

			// villager
			if (living instanceof Villager villager && attacker.getMobType() == MobType.UNDEAD) {
				ItemStack offHand = villager.getItemBySlot(EquipmentSlot.OFFHAND);
				if (!DCUtil.isEmpty(offHand) && offHand.is(MagicInit.POMANDER.get())) {
					b2 = true;
				}
			}
		}

		if (b2) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onHurt(LivingHurtEvent event) {
		LivingEntity living = event.getEntity();
		DamageSource source = event.getSource();
		float amount = event.getAmount();
		if (living == null || !living.isAlive())
			return;

		boolean b1 = false;
		float dif = 1.0F;

		if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) {
			if (MagicUtil.hasHandCharms(living, new ItemStack(MagicInit.BRACELET_SILVER_GREEN.get()))) {
				living.heal(event.getAmount());
				event.setCanceled(true);
				return;
			}
		}

		if (source.is(DamageTypes.LIGHTNING_BOLT)) {
			if (!DCUtil.isEmpty(living.getMainHandItem())) {
				if (living.getMainHandItem().getItem() == MagicInit.ROD_RED.get()) {
					ItemStack activated = new ItemStack(MagicInit.ROD_RED_ACTIVE.get());
					if (living.getMainHandItem().getTag() != null) {
						CompoundTag tag = living.getMainHandItem().getTag();
						activated.setTag(tag);
					}
					living.setItemInHand(InteractionHand.MAIN_HAND, activated);
					event.setCanceled(true);
					return;
				} else if (living.getMainHandItem().getItem() == MagicInit.ROD_RED_ACTIVE.get()) {
					event.setCanceled(true);
					return;
				}
			}
		}

		ArrayList<ItemStack> difCharms = MagicUtil.getCharms(living, CharmType.DEFFENCE);
		for (ItemStack c1 : difCharms) {
			if (!c1.isEmpty() && c1.getItem() instanceof IJewelCharm charm) {
				if (charm.isActive(living, c1)) {
					if (charm.onDiffence(living, source, amount, c1)) {
						b1 = true;
						charm.onConsumeResource(living, c1);
					} else {
						float am2 = amount;
						dif *= charm.reduceDamage(living, source, am2, c1);
					}
				}
			}
		}

		float atk = 1.0F;
		if (source.getEntity() instanceof LivingEntity attacker) {
			ArrayList<ItemStack> attCharms = MagicUtil.getCharms(attacker, CharmType.ATTACK);
			for (ItemStack c2 : attCharms) {
				if (!c2.isEmpty() && c2.getItem() instanceof IJewelCharm charm) {
					if (charm.isActive(attacker, c2)) {
						float am2 = amount;
						atk *= charm.increaceDamage(attacker, living, source, am2, c2);
					}
				}
			}

			if (living instanceof Player player && (attacker instanceof Phantom || attacker.getMobType() == MobType.ARTHROPOD)) {
				SimpleEntry<Integer, ItemStack> coil = DCItemUtil.getItem(player, Ingredient.of(CoreInit.COIL_CASE.get()));
				if (!coil.getValue().isEmpty()) {
					if (!living.level().isClientSide && coil.getValue().hurt(1, living.getRandom(), null)) {
						player.getInventory().setItem(coil.getKey(), new ItemStack(CoreInit.EMPTY_COIL_CASE.get()));
						player.getInventory().setChanged();
					}
					attacker.hurt(living.level().damageSources().playerAttack(player), 20F);
					event.setAmount(0F);

					if (player != null && attacker instanceof Phantom) {
						ClimateCore.proxy.triggerAdvancement(player, "main/mosquito_coil");
					}

					event.setCanceled(true);
				}
			}
		}

		// potion
		float f2 = 1.0F;
		if (source.is(DamageTypeTags.IS_PROJECTILE)) {
			if (living.hasEffect(CoreInit.PROJ_RESISTANCE.get())) {
				MobEffectInstance eff = living.getEffect(CoreInit.PROJ_RESISTANCE.get());
				f2 = 1F - eff.getAmplifier() * 0.20F;
				if (f2 < 0F)
					f2 = 0F;
			}
		}

		if (source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.DAMAGES_HELMET)) {
			if (DCItemUtil.isWearArmorItem(CoreInit.HAT_SAFETY.get(), living, EquipmentSlot.HEAD)) {
				f2 *= 0.5F;
			}
		}

		if (source.is(DamageTypes.FREEZE)) {
			float armor = DCItemUtil.getArmorResistant(living, true);
			if (armor > 1.0F) {
				amount -= armor;
			}
			if (living.hasEffect(CoreInit.COLD_RESISTANCE.get())) {
				int f = living.getEffect(CoreInit.COLD_RESISTANCE.get()).getAmplifier() + 1;
				f2 -= 4.0F * f;
			}
			if (DCItemUtil.isWearArmorItem(CoreInit.LEGGINS_WADERS.get(), living, EquipmentSlot.CHEST)) {
				f2 = 0F;
			}
		}

		if (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH) || source.is(DamageTypes.HOT_FLOOR) || source.is(DamageTypes.STALAGMITE)) {
			if (DCItemUtil.isWearArmorItem(CoreInit.BOOTS_SAFETY.get(), living, EquipmentSlot.FEET)) {
				f2 = 0F;
			}
		}

		if (source.is(DamageTypeTags.IS_FALL)) {
			if (living.hasEffect(CoreInit.BIRD.get()) || living.hasEffect(MobEffects.JUMP) || MagicUtil.hasHandCharms(living, new ItemStack(MagicInit.BRACELET_SILVER_RED.get()))) {
				f2 = 0F;
			}
			if (DCItemUtil.isWearArmorItem(CoreInit.BOOTS_SAFETY.get(), living, EquipmentSlot.FEET)) {
				f2 *= 0.5F;
			}
		}

		float finalAmo = amount * dif * atk * f2;
		if (b1 || amount < 0.5F || finalAmo < 0.5F) {
			event.setCanceled(true);
			return;
		}

		event.setAmount(finalAmo);
	}

	@SubscribeEvent
	public static void onXpPickup(PlayerXpEvent.XpChange event) {
		Player player = event.getEntity();
		int amount = event.getAmount();
		int v = amount;

		if (amount > 0) {
			int count = MagicUtil.hasCharmItem(player, new ItemStack(MagicInit.PENDANT_GOLD_BLUE.get()));
			if (count > 0) {
				amount = Math.min(amount * (count + 1), Short.MAX_VALUE);
				v = amount;
			}
			event.setAmount(amount);

			for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
				ItemStack item = player.getInventory().getItem(i);
				if (!item.isEmpty()) {
					if (!player.level().isClientSide && item.getItem() instanceof InertElementItem element) {
						if (element.isSuitablePlace(player) && element.charge(v, item) && element.getActivatedElement().get() != Items.AIR) {
							player.getInventory().setItem(i, new ItemStack(element.getActivatedElement().get()));
						}
						player.getInventory().setChanged();
					}
				}
			}
		}

	}

	@SubscribeEvent
	public static void onDeath(LivingDeathEvent event) {
		LivingEntity living = event.getEntity();
		if (living != null) {
			int count = 0;

			if (living instanceof Npc || living instanceof OwnableEntity ownable && ownable.getOwner() != null) {
				List<MagicPictureEntity> picList = MagicPictureEvent.getList();
				if (picList.stream().anyMatch(MagicPictureEvent.checkColor(MagicColor.GREEN_WHITE))) {
					count += 3;
				}
			}

			ArrayList<ItemStack> charms = MagicUtil.getCharms(living, CharmType.DEFFENCE);
			for (ItemStack c : charms) {
				if (!c.isEmpty() && c.getItem() == MagicInit.BADGE_SILVER_GREEN.get()) {
					IJewelCharm charm = (IJewelCharm) c.getItem();
					if (charm.isActive(living, c)) {
						count++;
						charm.onConsumeResource(living, c);
					}
				}
			}

			if (count > 0) {
				living.setHealth(count * 2.0F);
				event.setCanceled(true);
			}

			if (ConfigCommonBuilder.INSTANCE.enMobTarget.get() && (living instanceof Animal || living instanceof WaterAnimal)) {
				DamageSource source = event.getSource();
				if (source != null && source.getEntity() instanceof PathfinderMob attacker) {
					attacker.heal(attacker.getMaxHealth() * 0.5F);
					int i = ConfigCommonBuilder.INSTANCE.vMobTargetInterval.get() * 60;
					attacker.getPersistentData().putInt("dcs_fulfill_interval", i);
				}
			}

			if (living instanceof ServerPlayer && living.getDisplayName().getString().contains("defeatedcrow")) {
				ItemStack chicken = new ItemStack(FoodInit.STICK_CHICKEN_COOKED.get());
				ItemEntity drop = new ItemEntity(living.level(), living.getX(), living.getEyeY(), living.getZ(), chicken);
				drop.setDefaultPickUpDelay();
				living.level().addFreshEntity(drop);
			}
		}
	}

	@SubscribeEvent
	public static void onDig(BlockEvent.BreakEvent event) {
		Player player = event.getPlayer();
		BlockState state = event.getState();
		BlockPos pos = event.getPos();
		Level level = player.level();
		if (level.isClientSide || player.isCrouching() || !level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS))
			return;

		boolean ret = false;
		ArrayList<ItemStack> charms = MagicUtil.getCharms(player, CharmType.DIG);
		for (ItemStack c : charms) {
			if (!c.isEmpty() && c.getItem() instanceof IJewelCharm charm) {
				if (charm.isActive(player, c)) {
					if (charm.onToolUsing(player, pos, state, c)) {
						charm.onConsumeResource(player, c);
						event.setCanceled(true);
						ret = true;
						break;
					}
				}
			}
		}
		if (ret)
			return;

		ItemStack held = DCUtil.isEmpty(player.getMainHandItem()) ? ItemStack.EMPTY : player.getMainHandItem().copy();
		if (!CollectBlackList(state) && !state.hasBlockEntity() && !player.getMainHandItem().isEmpty() && MagicUtil.hasHandCharms(player, new ItemStack(MagicInit.BRACELET_SILVER_BLACK.get())) && level instanceof ServerLevel serverLevel) {
			int lim = ConfigCommonBuilder.INSTANCE.vTimberLimit.get();
			Set<BlockPos> set = DCUtil.getConnectedTargetList(level, pos, state.getBlock(), lim);
			set.add(pos);
			set.forEach(p2 -> {
				BlockState s2 = level.getBlockState(p2);
				BlockEntity e2 = level.getBlockEntity(p2);
				LootParams.Builder builder = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(p2)).withParameter(LootContextParams.TOOL, held)
				    .withOptionalParameter(LootContextParams.THIS_ENTITY, player).withOptionalParameter(LootContextParams.BLOCK_ENTITY, e2);
				s2.getDrops(builder).forEach(item -> { Block.popResource(serverLevel, player.blockPosition(), item); });
				s2.getBlock().destroy(serverLevel, p2, s2);
				serverLevel.setBlock(p2, Blocks.AIR.defaultBlockState(), 2);
			});

			player.getMainHandItem().hurtAndBreak(2, player, p -> { p.broadcastBreakEvent(EquipmentSlot.MAINHAND); });
			ret = true;

		} else {
			int range = 0;
			int count = 2 * MagicUtil.hasCharmItem(player, new ItemStack(MagicInit.BADGE_SILVER_RED.get()));
			if (count > 0 && level instanceof ServerLevel serverLevel) {
				Direction dir = player.getDirection();
				if (player.getXRot() > 45F) {
					dir = Direction.UP;
				}
				if (player.getXRot() < -45F) {
					dir = Direction.DOWN;
				}

				List<BlockPos> targetPosList = getTargetPos(pos, dir, count);
				targetPosList.forEach(p2 -> {
					BlockState s2 = level.getBlockState(p2);
					BlockEntity e2 = level.getBlockEntity(p2);
					LootParams.Builder builder = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(p2)).withParameter(LootContextParams.TOOL, held)
					    .withOptionalParameter(LootContextParams.THIS_ENTITY, player).withOptionalParameter(LootContextParams.BLOCK_ENTITY, e2);
					s2.getDrops(builder).forEach(item -> { Block.popResource(serverLevel, p2, item); });
					s2.getBlock().destroy(serverLevel, p2, s2);
					serverLevel.setBlock(p2, Blocks.AIR.defaultBlockState(), 2);
				});

				player.getMainHandItem().hurtAndBreak(2, player, p -> { p.broadcastBreakEvent(EquipmentSlot.MAINHAND); });

				ret = true;
			}
		}
		if (ret) {
			event.setCanceled(true);
		}
	}

	static List<BlockPos> getTargetPos(BlockPos pos, Direction face, int r) {
		List<BlockPos> ret = Lists.newArrayList();
		if (face.getAxis() == Direction.Axis.X) {
			for (int z = -r; z <= r; z++) {
				for (int y = -r; y <= r; y++) {
					BlockPos p = pos.offset(0, y, z);
					ret.add(p);
				}
			}
			return ret;
		} else if (face.getAxis() == Direction.Axis.Z) {
			for (int x = -r; x <= r; x++) {
				for (int y = -r; y <= r; y++) {
					BlockPos p = pos.offset(x, y, 0);
					ret.add(p);
				}
			}
			return ret;
		} else {
			for (int z = -r; z <= r; z++) {
				for (int x = -r; x <= r; x++) {
					BlockPos p = pos.offset(x, 0, z);
					ret.add(p);
				}
			}
			return ret;
		}
	}

	private static boolean CollectBlackList(BlockState state) {
		return state.is(Blocks.GRASS_BLOCK) || state.is(BlockTags.DIRT) || state.is(Tags.Blocks.STONE) || state.is(Tags.Blocks.SAND);
	}

	@SubscribeEvent
	public static void onPotionEffectColor(PotionColorCalculationEvent event) {
		if (event.getEffects() != null && !event.getEffects().isEmpty()) {
			if (event.getEffects().size() < 2 && event.getEffects().stream().anyMatch(e -> e.getEffect() == CoreInit.WET.get())) {
				event.shouldHideParticles(true);
			}
		}
	}

	@SubscribeEvent
	public static void onBlockLeftClick(PlayerInteractEvent.LeftClickBlock event) {
		Player player = event.getEntity();
		if (player != null && player.isAlive()) {
			ItemStack held = event.getItemStack();
			BlockPos pos = event.getPos();
			Direction dir = event.getFace();
			if (!DCUtil.isEmpty(held) && held.getItem() instanceof RodBlack rod) {
				if (player.level() instanceof ServerLevel level) {
					rod.onBlockHit(level, player, event.getHand(), held, pos, dir);
				}
				event.setCanceled(true);
			}
		}
	}

	@SubscribeEvent
	public static void onEmptyLeftClick(PlayerInteractEvent.LeftClickEmpty event) {
		Player player = event.getEntity();
		if (player != null && player.isAlive()) {
			ItemStack held = event.getItemStack();
			if (!DCUtil.isEmpty(held) && held.getItem() instanceof RodBlack rod) {
				MsgLeftClickToS.sendToServer(player, event.getHand(), 0);
			}
		}
	}

	@SubscribeEvent
	public static void onEntityConvert(LivingConversionEvent.Pre event) {
		LivingEntity target = event.getEntity();
		if (target instanceof Villager villager) {
			ItemStack offHand = villager.getItemBySlot(EquipmentSlot.OFFHAND);
			if (!DCUtil.isEmpty(offHand) && offHand.is(MagicInit.POMANDER.get())) {
				event.setCanceled(true);
			}
		}
	}

}
