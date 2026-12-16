package dev.vyn.motdlook.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.vyn.motdlook.LookConfig;
import dev.vyn.motdlook.Overrides;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerSelectionList.OnlineServerEntry.class)
public abstract class OnlineServerEntryMixin {
	@Shadow
	@Final
	private ServerData serverData;

	@ModifyExpressionValue(
			method = "renderContent",
			at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
					target = "Lnet/minecraft/client/multiplayer/ServerData;motd:Lnet/minecraft/network/chat/Component;"))
	private Component motdlook$motd(Component real) {
		return Overrides.motd(LookConfig.get(this.serverData.ip), real);
	}

	@ModifyExpressionValue(
			method = "renderContent",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ServerData;getIconBytes()[B"))
	private byte[] motdlook$icon(byte[] real) {
		return Overrides.icon(LookConfig.get(this.serverData.ip), real);
	}
}
