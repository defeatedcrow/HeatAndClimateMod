package defeatedcrow.hac.core.client.event;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;

import defeatedcrow.hac.api.ClimateAPI;
import defeatedcrow.hac.api.climate.DCAirflow;
import defeatedcrow.hac.api.climate.DCHeatTier;
import defeatedcrow.hac.api.climate.DCHumidity;
import defeatedcrow.hac.api.material.IFoodTaste;
import defeatedcrow.hac.api.util.TagKeyDC;
import defeatedcrow.hac.core.ClimateCore;
import defeatedcrow.hac.core.config.ConfigClientBuilder;
import defeatedcrow.hac.core.material.block.BlockDC;
import defeatedcrow.hac.core.material.block.BlockItemDC;
import defeatedcrow.hac.core.material.item.ItemDC;
import defeatedcrow.hac.core.tag.TagDC;
import defeatedcrow.hac.core.util.DCItemUtil;
import defeatedcrow.hac.core.util.DCUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class AdvTooltipEvent {

	@SubscribeEvent
	public static void render(RenderTooltipEvent.GatherComponents event) {
		ItemStack target = event.getItemStack();
		List<Component> list = Lists.newArrayList();
		List<Component> list2 = Lists.newArrayList();
		if (!target.isEmpty()) {
			if (ConfigClientBuilder.INSTANCE.showTasteTip.get() && target.is(TagDC.ItemTag.HAC_FOOD_FLAVOR) || target.getItem() instanceof IFoodTaste) {
				boolean unsafe = false;
				if (target.getTag() != null && target.getTag().contains(TagKeyDC.UNSAFE)) {
					if (target.getTag().getBoolean(TagKeyDC.UNSAFE)) {
						unsafe = true;
					}
				} else if (target.is(TagDC.ItemTag.HAC_UNSAFE_FOODS)) {
					unsafe = true;
				}
				if (unsafe) {
					list.add(Component.translatable("dcs.tip.unsafe_food").withStyle(ChatFormatting.RED));
				} else {
					int taste = DCUtil.getFoodTaste(target) + 3;
					if (taste > 0) {
						MutableComponent tasteName = Component.translatable("dcs.tip.foodtaste." + taste);
						tasteName.withStyle(ChatFormatting.YELLOW);
						list.add(tasteName);
					}
				}
			}

			if (target.is(TagDC.ItemTag.HAC_SEASONING)) {
				list.add(Component.translatable("dcs.tip.seasoning").withStyle(ChatFormatting.GREEN).withStyle(ChatFormatting.BOLD));
				list.add(Component.translatable("dcs.tip.seasoning.desc").withStyle(ChatFormatting.GRAY));
			}
		}

		List<Component> advanced = Lists.newArrayList();
		if (target.getItem() instanceof ItemDC item) {
			item.advTooltipText(target, Minecraft.getInstance().level, advanced, ClimateCore.proxy.keyShiftPushed());
		} else if (target.getItem() instanceof BlockItemDC blockitem) {
			if (blockitem.getBlock() instanceof BlockDC block) {
				block.advTooltipText(target, Minecraft.getInstance().level, advanced, ClimateCore.proxy.keyShiftPushed());
			}
		}

		if (!target.isEmpty() && ConfigClientBuilder.INSTANCE.showAltTip.get()) {

			float regH = DCItemUtil.getItemResistantData(target, false);
			float regC = DCItemUtil.getItemResistantData(target, true);
			if (regH != 0 || regC != 0) {
				MutableComponent ret = Component.translatable("dcs.tip.resistance").append(": " + String.format("%.1f", regH) + "/" + String.format("%.1f", regC));
				list.add(ret);
			}

			if (target.getItem() instanceof TieredItem tool) {
				Tier tier = tool.getTier();
				int a = tier.getLevel();
				MutableComponent ret = Component.literal("Tier").append(": " + a);
				list.add(ret);
			}

			if (target.getItem() instanceof ArmorItem armor) {
				ArmorMaterial mat = armor.getMaterial();
				int a = mat.getEnchantmentValue();
				float aff = a / 10F;
				MutableComponent ret = Component.translatable("dcs.tip.enchantability").append(": " + String.format("%.2f", aff));
				list.add(ret);
			}

			if (target.is(TagDC.ItemTag.ENHANCE_DRAINING)) {
				MutableComponent ret = Component.translatable("dcs.tip.soil_draining").withStyle(ChatFormatting.DARK_GREEN);
				list.add(ret);
			}

			if (target.is(TagDC.ItemTag.ENHANCE_MOIST)) {
				MutableComponent ret = Component.translatable("dcs.tip.soil_water_retention").withStyle(ChatFormatting.DARK_GREEN);
				list.add(ret);
			}

			if (target.is(TagDC.ItemTag.MULCH)) {
				MutableComponent ret = Component.translatable("dcs.tip.soil_mulch").withStyle(ChatFormatting.DARK_GREEN);
				list.add(ret);
			}

			if (target.is(TagDC.ItemTag.FERTILIZER)) {
				MutableComponent ret = Component.translatable("dcs.tip.soil_fertilizer").withStyle(ChatFormatting.DARK_GREEN);
				list.add(ret);
			}

			if (target.getItem() instanceof BlockItem blockitem) {
				Block block = blockitem.getBlock();
				ClimateAPI.registerBlock.getHeatTier(block.defaultBlockState()).ifPresent(heat -> {
					if (heat != DCHeatTier.NORMAL)
						list.add(DCHeatTier.basename2().append(": ").append(heat.localize()).withStyle(heat.getChatColor()));
				});
				ClimateAPI.registerBlock.getHumidity(block.defaultBlockState()).ifPresent(hum -> {
					if (hum != DCHumidity.NORMAL)
						list.add(DCHumidity.basename2().append(": ").append(hum.localize()).withStyle(hum.getChatColor()));
				});
				ClimateAPI.registerBlock.getAirflow(block.defaultBlockState()).ifPresent(air -> {
					if (air != DCAirflow.TIGHT)
						list.add(DCAirflow.basename2().append(": ").append(air.localize()).withStyle(air.getChatColor()));
				});
			}

			list2.addAll(advanced);

			if (!target.getTags().toList().isEmpty()) {
				list2.add(Component.literal("=== Tags ==="));
			}
			target.getTags().forEach(tag -> { list2.add(Component.literal(tag.location().toString())); });

		}

		if (!list.isEmpty()) {
			List<Either<FormattedText, TooltipComponent>> elements = list.stream().map((Function<FormattedText, Either<FormattedText, TooltipComponent>>) Either::left).collect(Collectors.toCollection(ArrayList::new));
			event.getTooltipElements().addAll(elements);
		}

		if (!list2.isEmpty()) {
			if (!ClimateCore.proxy.keyShiftPushed()) {
				list2.clear();
				list2.add(Component.translatable("dcs.tip.shift"));
			}

			List<Either<FormattedText, TooltipComponent>> elements = list2.stream().map((Function<FormattedText, Either<FormattedText, TooltipComponent>>) Either::left).collect(Collectors.toCollection(ArrayList::new));
			event.getTooltipElements().addAll(elements);
		}

	}

}
