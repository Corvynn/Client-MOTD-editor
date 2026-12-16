package dev.vyn.motdlook;

import java.util.Locale;
public final class Text {
	private static final String CODES = "0123456789abcdefklmnor";

	private Text() {
	}

	public static String colorize(String in) {
		StringBuilder out = new StringBuilder(in);
		for (int i = 0; i + 1 < out.length(); i++) {
			if (out.charAt(i) == '&' && CODES.indexOf(Character.toLowerCase(out.charAt(i + 1))) >= 0) {
				out.setCharAt(i, '\u00a7');
			}
		}
		return out.toString();
	}
	public static String addressKey(String address) {
		String key = address.trim().toLowerCase(Locale.ROOT);
		if (key.endsWith(":25565")) {
			key = key.substring(0, key.length() - ":25565".length());
		}
		if (key.endsWith(".")) {
			key = key.substring(0, key.length() - 1);
		}
		return key;
	}
}
