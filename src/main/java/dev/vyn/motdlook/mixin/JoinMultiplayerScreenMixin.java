package dev.vyn.motdlook.mixin;

import dev.vyn.motdlook.EditLookScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JoinMultiplayerScreen.class)
public abstract class JoinMultiplayerScreenMixin extends Screen {
	@Shadow
	protected ServerSelectionList serverSelectionList;

	@Unique
	private Button motdlook$button;

	protected JoinMultiplayerScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void motdlook$addButton(CallbackInfo ci) {
		this.motdlook$button = this.addRenderableWidget(Button.builder(Component.literal("Edit Look"), button -> {
			if (this.serverSelectionList.getSelected() instanceof ServerSelectionList.OnlineServerEntry entry) {
				this.minecraft.setScreen(new EditLookScreen((JoinMultiplayerScreen) (Object) this, entry.getServerData()));
			}
		}).bounds(this.width - 86, 6, 80, 20).build());
		this.motdlook$updateButton();
	}

	@Inject(method = "repositionElements", at = @At("TAIL"))
	private void motdlook$moveButton(CallbackInfo ci) {
		if (this.motdlook$button != null) {
			this.motdlook$button.setX(this.width - 86);
		}
	}

	@Inject(method = "onSelectedChange", at = @At("TAIL"))
	private void motdlook$selectionChanged(CallbackInfo ci) {
		this.motdlook$updateButton();
	}

	@Unique
	private void motdlook$updateButton() {
		if (this.motdlook$button != null) {
			this.motdlook$button.active = this.serverSelectionList.getSelected() instanceof ServerSelectionList.OnlineServerEntry;
		}
	}
}
