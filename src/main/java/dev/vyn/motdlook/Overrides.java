package dev.vyn.motdlook;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Overrides {
	public static final int MOTD_WIDTH = 267;
	private Overrides() {
	}
	public static Component motd(Look look, Component real) {
		return look != null && look.enabled && look.hasMotd() ? build(look.line1, look.line2) : real;
	}
	public static byte[] icon(Look look, byte[] real) {
		return look != null && look.enabled && look.icon != null ? look.icon : real;
	}
	private static Component build(String line1, String line2) {
		return Component.literal(clip(line1) + "\u00a7r\n" + clip(line2));
	}
	private static String clip(String line) {
		return Minecraft.getInstance().font.plainSubstrByWidth(Text.colorize(line), MOTD_WIDTH);
	}
}
