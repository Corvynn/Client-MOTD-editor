package dev.vyn.motdlook;

import com.mojang.blaze3d.platform.NativeImage;
import dev.vyn.motdlook.mixin.JoinMultiplayerScreenAccessor;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public class EditLookScreen extends Screen {
	private final JoinMultiplayerScreen parent;
	private final ServerData server;

	private boolean enabled = true;
	private String line1 = "";
	private String line2 = "";
	private byte[] icon;

	private FaviconTexture previewIcon;
	private byte[] uploadedIcon;
	private String message = "";
	private boolean choosing;

	public EditLookScreen(JoinMultiplayerScreen parent, ServerData server) {
		super(Component.literal("Edit Look: " + server.name));
		this.parent = parent;
		this.server = server;
		Look saved = LookConfig.get(server.ip);
		if (saved != null) {
			this.enabled = saved.enabled;
			this.line1 = saved.line1;
			this.line2 = saved.line2;
			this.icon = saved.icon;
		}
	}

	@Override
	protected void init() {
		int left = this.width / 2 - 154;

		addRenderableWidget(CycleButton.onOffBuilder(this.enabled)
				.create(left, 66, 308, 20, Component.literal("Custom look"), (button, value) -> this.enabled = value));

		EditBox first = new EditBox(this.font, left, 99, 308, 20, Component.literal("MOTD line 1"));
		first.setMaxLength(256);
		first.setValue(this.line1);
		first.setResponder(value -> this.line1 = value);
		addRenderableWidget(first);

		EditBox second = new EditBox(this.font, left, 133, 308, 20, Component.literal("MOTD line 2"));
		second.setMaxLength(256);
		second.setValue(this.line2);
		second.setResponder(value -> this.line2 = value);
		addRenderableWidget(second);

		addRenderableWidget(Button.builder(Component.literal("Choose Icon..."), button -> chooseIcon())
				.bounds(left, 159, 152, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Remove Custom Icon"), button -> this.icon = null)
				.bounds(left + 156, 159, 152, 20).build());

		int bottom = this.height - 28;
		addRenderableWidget(Button.builder(Component.literal("Save"), button -> save())
				.bounds(left, bottom, 100, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Reset to Original"), button -> reset())
				.bounds(left + 104, bottom, 100, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose())
				.bounds(left + 208, bottom, 100, 20).build());
	}

	private void reset() {
		this.enabled = false;
		this.line1 = "";
		this.line2 = "";
		this.icon = null;
		rebuildWidgets();
		this.message = "Press Save to remove your changes for this server.";
	}

	private void save() {
		if (LookConfig.put(this.server.ip, new Look(this.enabled, this.line1, this.line2, this.icon))) {
			onClose();
		} else {
			this.message = "Could not save. Check the game log.";
		}
	}

	private void chooseIcon() {
		if (this.choosing) {
			return;
		}
		this.choosing = true;
		Thread thread = new Thread(() -> {
			byte[] result = null;
			String error = "";
			try (MemoryStack stack = MemoryStack.stackPush()) {
				PointerBuffer filters = stack.mallocPointer(3);
				filters.put(stack.UTF8("*.png")).put(stack.UTF8("*.jpg")).put(stack.UTF8("*.jpeg")).flip();
				String path = TinyFileDialogs.tinyfd_openFileDialog("Choose a server icon", "", filters, "PNG or JPG images", false);
				if (path != null) {
					result = Icons.fromFile(Path.of(path));
				}
			} catch (IOException | RuntimeException e) {
				error = "Could not load image: " + e.getMessage();
			}
			byte[] chosen = result;
			String text = error;
			this.minecraft.execute(() -> {
				this.choosing = false;
				this.message = text;
				if (chosen != null) {
					this.icon = chosen;
				}
			});
		}, "motdlook-file-dialog");
		thread.setDaemon(true);
		thread.start();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		int left = this.width / 2 - 154;
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
		drawPreview(graphics, this.width / 2 - 152, 24);
		graphics.drawString(this.font, "MOTD line 1 (&a = green, &l = bold, &r = reset)", left, 89, 0xFFA0A0A0);
		graphics.drawString(this.font, "MOTD line 2", left, 123, 0xFFA0A0A0);
		graphics.drawCenteredString(this.font, this.message, this.width / 2, 184, 0xFFFFFF55);
	}

	private void drawPreview(GuiGraphics graphics, int x, int y) {
		graphics.fill(x - 2, y - 2, x + 307, y + 38, 0xFF808080);
		graphics.fill(x - 1, y - 1, x + 306, y + 37, 0xFF000000);
		int cx = x + 2;
		int cy = y + 2;
		Look look = new Look(this.enabled, this.line1, this.line2, this.icon);

		updatePreviewIcon(Overrides.icon(look, this.server.getIconBytes()));
		graphics.blit(RenderPipelines.GUI_TEXTURED, this.previewIcon.textureLocation(), cx, cy, 0.0F, 0.0F, 32, 32, 32, 32);

		graphics.drawString(this.font, this.server.name, cx + 35, cy + 1, 0xFFFFFFFF);
		List<FormattedCharSequence> lines = this.font.split(Overrides.motd(look, this.server.motd == null ? Component.empty() : this.server.motd), Overrides.MOTD_WIDTH);
		for (int i = 0; i < Math.min(lines.size(), 2); i++) {
			graphics.drawString(this.font, lines.get(i), cx + 35, cy + 12 + 9 * i, 0xFF808080);
		}

		int pingX = x + 301 - 15;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, pingSprite(), pingX, cy, 10, 8);
		Component status = this.server.state() == ServerData.State.INCOMPATIBLE ? this.server.version : this.server.status;
		if (status != null) {
			graphics.drawString(this.font, status, pingX - this.font.width(status) - 5, cy + 1, 0xFF808080);
		}
	}

	private Identifier pingSprite() {
		long ping = this.server.ping;
		String name = switch (this.server.state()) {
			case INCOMPATIBLE -> "incompatible";
			case UNREACHABLE -> "unreachable";
			case SUCCESSFUL -> ping < 150 ? "ping_5" : ping < 300 ? "ping_4" : ping < 600 ? "ping_3" : ping < 1000 ? "ping_2" : "ping_1";
			default -> "pinging_1";
		};
		return Identifier.withDefaultNamespace("server_list/" + name);
	}

	private void updatePreviewIcon(byte[] bytes) {
		if (this.previewIcon == null) {
			this.previewIcon = FaviconTexture.forServer(this.minecraft.getTextureManager(), "motdlook:preview");
			this.uploadedIcon = null;
		}
		if (Arrays.equals(bytes, this.uploadedIcon)) {
			return;
		}
		this.uploadedIcon = bytes;
		if (bytes == null) {
			this.previewIcon.clear();
			return;
		}
		try {
			this.previewIcon.upload(NativeImage.read(bytes));
		} catch (IOException | RuntimeException e) {
			this.previewIcon.clear();
		}
	}

	@Override
	public void removed() {
		if (this.previewIcon != null) {
			this.previewIcon.close();
			this.previewIcon = null;
		}
	}

	@Override
	public void onClose() {
		JoinMultiplayerScreen fresh = new JoinMultiplayerScreen(((JoinMultiplayerScreenAccessor) this.parent).motdlook$getLastScreen());
		this.minecraft.setScreen(fresh);
		ServerSelectionList list = ((JoinMultiplayerScreenAccessor) fresh).motdlook$getList();
		for (ServerSelectionList.Entry entry : list.children()) {
			if (entry instanceof ServerSelectionList.OnlineServerEntry online && online.getServerData().ip.equals(this.server.ip)) {
				list.setSelected(entry);
				break;
			}
		}
	}
}
