package defeatedcrow.hac.core.material.effects;

import java.util.Map;

import com.google.common.collect.Maps;

import defeatedcrow.hac.core.material.CoreInit;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class MobEffectHeatResistance extends MobEffectDC {

	final boolean isCold;
	private final Map<Attribute, AttributeModifier> attributeModifierMap = Maps.newHashMap();

	public MobEffectHeatResistance(boolean cold, String n, MobEffectCategory cat, int color) {
		super(n, cat, color);
		isCold = cold;
	}

	@Override
	public Map<Attribute, AttributeModifier> getAttributeModifiers() {
		if (isCold && attributeModifierMap.isEmpty() && CoreInit.ATTRIBUTE_COLD_RESISTANCE.isPresent()) {
			AttributeModifier attribute = new AttributeModifier(MobEffectDC.COLD_RESISTANCE_MODIFIER, this::getDescriptionId, 4.0F, AttributeModifier.Operation.ADDITION);
			this.attributeModifierMap.put(CoreInit.ATTRIBUTE_COLD_RESISTANCE.get(), attribute);
		} else if (attributeModifierMap.isEmpty() && CoreInit.ATTRIBUTE_HEAT_RESISTANCE.isPresent()) {
			AttributeModifier attribute = new AttributeModifier(MobEffectDC.HEAT_RESISTANCE_MODIFIER, this::getDescriptionId, 4.0F, AttributeModifier.Operation.ADDITION);
			this.attributeModifierMap.put(CoreInit.ATTRIBUTE_HEAT_RESISTANCE.get(), attribute);
		}
		return this.attributeModifierMap;
	}

	@Override
	public void removeAttributeModifiers(LivingEntity living, AttributeMap map, int i) {
		for (Map.Entry<Attribute, AttributeModifier> entry : getAttributeModifiers().entrySet()) {
			AttributeInstance attributeinstance = map.getInstance(entry.getKey());
			if (attributeinstance != null) {
				attributeinstance.removeModifier(entry.getValue());
			}
		}

	}

	@Override
	public void addAttributeModifiers(LivingEntity living, AttributeMap map, int i) {
		for (Map.Entry<Attribute, AttributeModifier> entry : getAttributeModifiers().entrySet()) {
			AttributeInstance attributeinstance = map.getInstance(entry.getKey());
			if (attributeinstance != null) {
				AttributeModifier attributemodifier = entry.getValue();
				attributeinstance.removeModifier(attributemodifier);
				attributeinstance.addPermanentModifier(new AttributeModifier(attributemodifier.getId(), this.getDescriptionId() + " " + i, this.getAttributeModifierValue(i, attributemodifier), attributemodifier.getOperation()));
			}
		}

	}

	@Override
	public boolean isDurationEffectTick(int dur, int amp) {
		return true;
	}
}
