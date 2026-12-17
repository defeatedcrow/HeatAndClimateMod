package defeatedcrow.hac.core.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import defeatedcrow.hac.core.DCLogger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

@Mixin(ClientboundDamageEventPacket.class)
public class DamagePacketMixin {

	@Inject(method = "getSource", at = @At("HEAD"))
	private void debugDamagePacket(Level level, CallbackInfoReturnable<DamageSource> cir) {
		ClientboundDamageEventPacket packet = (ClientboundDamageEventPacket) (Object) this;

		Registry<DamageType> registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
		var holder = registry.getHolder(packet.sourceTypeId());

		DCLogger.LOGGER.error("Damage Packet: entityId={}, sourceTypeId={}, causeId={}, directId={}, position={}, holder={}, level={}", packet.entityId(), packet.sourceTypeId(), packet.sourceCauseId(), packet.sourceDirectId(),
		    packet.sourcePosition(), holder, level.getClass().getName());
	}

}
