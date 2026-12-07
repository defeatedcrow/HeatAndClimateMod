package defeatedcrow.hac.magic.material.entity;

import java.util.List;

import javax.annotation.Nullable;

import defeatedcrow.hac.api.damage.DamageTypeClimate;
import defeatedcrow.hac.core.tag.TagDC;
import defeatedcrow.hac.core.util.CustomExplosion;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;

public class PuppyBallEntity extends LivingEntity {

	public static final EntityDataAccessor<Float> EXPLOSION_POWER = SynchedEntityData.defineId(PuppyBallEntity.class, EntityDataSerializers.FLOAT);

	private final NonNullList<ItemStack> handItems = NonNullList.withSize(2, ItemStack.EMPTY);
	private final NonNullList<ItemStack> armorItems = NonNullList.withSize(4, ItemStack.EMPTY);

	private boolean invisible;
	public long lastHit;

	public PuppyBallEntity(EntityType<? extends LivingEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(EXPLOSION_POWER, 3.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 10.0D);
	}

	public void setMaxHealth(float max) {
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(max);
		this.setHealth(max);
	}

	@Override
	public boolean canTakeItem(ItemStack stack) {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean shouldDropExperience() {
		return false;
	}

	@Override
	protected boolean shouldDropLoot() {
		return false;
	}

	@Override
	public ItemStack getItemBySlot(EquipmentSlot slot) {
		return switch (slot.getType()) {
		case HAND -> this.handItems.get(slot.getIndex());
		case ARMOR -> this.armorItems.get(slot.getIndex());
		default -> ItemStack.EMPTY;
		};
	}

	@Override
	public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
		this.verifyEquippedItem(stack);
		switch (slot.getType()) {
		case HAND -> this.onEquipItem(slot, this.handItems.set(slot.getIndex(), stack), stack);
		case ARMOR -> this.onEquipItem(slot, this.armorItems.set(slot.getIndex(), stack), stack);
		}

	}

	@Override
	public Iterable<ItemStack> getHandSlots() {
		return this.handItems;
	}

	@Override
	public Iterable<ItemStack> getArmorSlots() {
		return this.armorItems;
	}

	@Override
	public HumanoidArm getMainArm() {
		return HumanoidArm.RIGHT;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		ListTag listtag = new ListTag();
		for (ItemStack itemstack : this.armorItems) {
			CompoundTag armTag = new CompoundTag();
			if (!itemstack.isEmpty()) {
				itemstack.save(armTag);
			}
			listtag.add(armTag);
		}
		tag.put("ArmorItems", listtag);

		ListTag listtag1 = new ListTag();
		for (ItemStack itemstack1 : this.handItems) {
			CompoundTag heldTag = new CompoundTag();
			if (!itemstack1.isEmpty()) {
				itemstack1.save(heldTag);
			}
			listtag1.add(heldTag);
		}
		tag.put("HandItems", listtag1);

		tag.putBoolean("Invisible", this.isInvisible());

		tag.putFloat("Explosion", getRange());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("ArmorItems", 9)) {
			ListTag listtag = tag.getList("ArmorItems", 10);
			for (int i = 0; i < this.armorItems.size(); ++i) {
				this.armorItems.set(i, ItemStack.of(listtag.getCompound(i)));
			}
		}

		if (tag.contains("HandItems", 9)) {
			ListTag listtag1 = tag.getList("HandItems", 10);
			for (int j = 0; j < this.handItems.size(); ++j) {
				this.handItems.set(j, ItemStack.of(listtag1.getCompound(j)));
			}
		}

		this.setInvisible(tag.getBoolean("Invisible"));

		if (tag.contains("Explosion")) {
			setRange(tag.getFloat("Explosion"));
		}
	}

	public void setRange(float r) {
		this.entityData.set(EXPLOSION_POWER, r);
	}

	public float getRange() {
		return this.entityData.get(EXPLOSION_POWER);
	}

	@Override
	public LivingEntity.Fallsounds getFallSounds() {
		return new LivingEntity.Fallsounds(SoundEvents.RABBIT_HURT, SoundEvents.RABBIT_HURT);
	}

	@Override
	@Nullable
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.RABBIT_HURT;
	}

	@Override
	@Nullable
	protected SoundEvent getDeathSound() {
		return SoundEvents.RABBIT_HURT;
	}

	@Override
	public boolean isAffectedByPotions() {
		return false;
	}

	@Override
	public boolean canBeSeenByAnyone() {
		return !this.isInvisible();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (!net.minecraftforge.common.ForgeHooks.onLivingAttack(this, source, amount))
			return false;
		if (!this.level().isClientSide) {
			if (this.isInvulnerableTo(source)) {
				return false;
			} else if (this.isDeadOrDying()) {
				return false;
			} else if (source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
				this.kill();
				return false;
			} else {
				// 火に弱い
				if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.LAVA)) {
					if (!this.isOnFire()) {
						this.setSecondsOnFire(5);
					}
					return causeDamage(source, 2.0F);
				} else if (source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.HOT_FLOOR)) {
					return causeDamage(source, 2.0F);
				} else if (source.is(DamageTypeClimate.CLIMATE_HEAT) && amount >= 1.0F) {
					return causeDamage(source, amount);
				} else if (source.getEntity() instanceof LivingEntity liv) {
					if (liv instanceof Player player) {
						double dx = player.getX() - this.getX();
						double dz = player.getZ() - this.getZ();
						this.knockback(1.0D, dx, dz);
						return false;
					} else {
						return super.hurt(source, 1.0F);
					}
				}
				return false;
			}
		}
		return false;
	}

	private boolean causeDamage(DamageSource source, float dam) {
		if (this.invulnerableTime > 10.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
			return false;
		} else {
			this.lastHurt = dam;
			this.invulnerableTime = 20;
			this.actuallyHurt(source, dam);
			this.hurtDuration = 10;
			this.hurtTime = this.hurtDuration;
			return true;
		}
	}

	private void onBroken(boolean flag) {
		this.playBrokenSound();
		if (flag) {
			CustomExplosion explosion = new CustomExplosion(level(), this, this.getX(), this.getY(), this.getZ(), 6.0F, true);
			explosion.explode();
			explosion.finalizeExplosion(true);
		}
		this.kill();
	}

	@Override
	public void kill() {
		this.remove(Entity.RemovalReason.KILLED);
		this.gameEvent(GameEvent.ENTITY_DIE);
	}

	private void playBrokenSound() {
		this.level().playSound((Player) null, this.getX(), this.getY(), this.getZ(), getDeathSound(), this.getSoundSource(), 1.0F, 1.0F);
	}

	@Override
	public void handleEntityEvent(byte b0) {
		if (b0 == 32) {
			if (this.level().isClientSide) {
				this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.RABBIT_HURT, this.getSoundSource(), 0.3F, 1.5F, false);
				this.lastHit = this.level().getGameTime();
			}
		} else {
			super.handleEntityEvent(b0);
		}
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (player != null && player instanceof ServerPlayer sp) {
			ItemStack held = player.getItemInHand(hand);
			if (held.is(TagDC.ItemTag.FIRESTARTER)) {
				this.setSecondsOnFire(8);
				held.hurt(1, getRandom(), sp);
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.sidedSuccess(this.level().isClientSide);
	}

	@Override
	public PushReaction getPistonPushReaction() {
		return PushReaction.IGNORE;
	}

	int count = 5;

	@Override
	public void tick() {
		super.tick();

		if (this.touchingUnloadedChunk())
			return;

		if (count <= 0) {
			if (!level().isClientSide) {
				double d = 32D;
				List<Mob> list = this.level().getNearbyEntities(Mob.class, TargetingConditions.forCombat().range(d).ignoreLineOfSight().ignoreInvisibilityTesting(), this, this.getBoundingBox().inflate(d));
				list.stream().filter(this::notNeutral).forEach(mob -> { mob.setTarget(this); });
			}
			count = 5;
		} else {
			count--;
		}

	}

	private boolean notNeutral(Mob mob) {
		return mob != null && !mob.getClass().isInstance(this) && mob instanceof Enemy && !(mob instanceof NeutralMob);
	}

}
