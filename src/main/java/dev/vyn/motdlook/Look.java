package dev.vyn.motdlook;
public final class Look {
	public final boolean enabled;
	public final String line1;
	public final String line2;
	public final byte[] icon;
	public Look(boolean enabled, String line1, String line2, byte[] icon) {
		this.enabled = enabled;
		this.line1 = line1 == null ? "" : line1;
		this.line2 = line2 == null ? "" : line2;
		this.icon = icon;
	}
	public boolean hasMotd() {
		return !line1.isBlank() || !line2.isBlank();
	}
	public boolean isEmpty() {
		return !hasMotd() && icon == null;
	}
}
