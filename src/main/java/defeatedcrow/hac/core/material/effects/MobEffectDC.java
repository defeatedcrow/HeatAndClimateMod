package defeatedcrow.hac.core.material.effects;

import java.util.UUID;

import defeatedcrow.hac.core.ClimateCore;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class MobEffectDC extends MobEffect {

	public static final UUID NOCKBACK_MODIFIER = UUID.fromString("BD6D692F-B923-4221-B2A8-3500022D2A9C");
	public static final UUID ATTACK_SPEED_MODIFIER = UUID.fromString("8195234b-0d1f-4920-b21e-1a632660969f");
	public static final UUID HEAT_RESISTANCE_MODIFIER = UUID.fromString("7068cb8f-2e36-43ec-bfaf-97685e11ba74");
	public static final UUID COLD_RESISTANCE_MODIFIER = UUID.fromString("2a46fb41-7d00-451c-bc04-95a44c62017a");

	int iconX = 0;
	int iconY = 0;
	final String name;

	public MobEffectDC(String n, MobEffectCategory cat, int color) {
		super(cat, color);
		name = n;
	}

	public String getEffectName() {
		return ClimateCore.MOD_ID + ":" + name;
	}

	public MobEffectDC setIconIndex(int x, int y) {
		iconX = x;
		iconY = y;
		return this;
	}

	public int getIconX() {
		return iconX * 18;
	}

	public int getIconY() {
		return iconY * 18 + 198;
	}

	private static final defeatedcrow.hac.core.client.effect.DCEffectRenderer renderer = new defeatedcrow.hac.core.client.effect.DCEffectRenderer();

	@Override
	public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientMobEffectExtensions> consumer) {
		consumer.accept(renderer);
	}

}
