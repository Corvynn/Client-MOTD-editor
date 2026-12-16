package dev.vyn.motdlook;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LookConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("motdlook");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("motdlook.json");
	private static Map<String, Look> looks;

	private static final class Stored {
		boolean enabled;
		String line1;
		String line2;
		String icon;
	}

	private LookConfig() {
	}

	public static Look get(String address) {
		return looks().get(Text.addressKey(address));
	}

	public static boolean put(String address, Look look) {
		Map<String, Look> updated = new HashMap<>(looks());
		if (look.isEmpty()) {
			updated.remove(Text.addressKey(address));
		} else {
			updated.put(Text.addressKey(address), look);
		}
		if (!write(updated)) {
			return false;
		}
		looks = updated;
		return true;
	}

	private static Map<String, Look> looks() {
		if (looks == null) {
			looks = read();
		}
		return looks;
	}

	private static Map<String, Look> read() {
		Map<String, Look> result = new HashMap<>();
		if (!Files.exists(FILE)) {
			return result;
		}
		try {
			Map<String, Stored> stored = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8),
					new TypeToken<Map<String, Stored>>() { }.getType());
			if (stored != null) {
				stored.forEach((key, s) -> {
					if (s != null) {
						result.put(key, new Look(s.enabled, s.line1, s.line2, decodeIcon(s.icon)));
					}
				});
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.error("Could not read {}, keeping a copy as motdlook.json.bak", FILE, e);
			try {
				Files.copy(FILE, FILE.resolveSibling("motdlook.json.bak"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException copyError) {
				LOGGER.error("Backup failed", copyError);
			}
		}
		return result;
	}

	private static byte[] decodeIcon(String base64) {
		if (base64 == null) {
			return null;
		}
		try {
			byte[] bytes = Base64.getDecoder().decode(base64);
			return Icons.isValid(bytes) ? bytes : null;
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private static boolean write(Map<String, Look> data) {
		Map<String, Stored> stored = new HashMap<>();
		data.forEach((key, look) -> {
			Stored s = new Stored();
			s.enabled = look.enabled;
			s.line1 = look.line1;
			s.line2 = look.line2;
			s.icon = look.icon == null ? null : Base64.getEncoder().encodeToString(look.icon);
			stored.put(key, s);
		});
		try {
			Files.createDirectories(FILE.getParent());
			Path temp = FILE.resolveSibling("motdlook.json.tmp");
			Files.writeString(temp, GSON.toJson(stored), StandardCharsets.UTF_8);
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
			return true;
		} catch (IOException e) {
			LOGGER.error("Could not save {}", FILE, e);
			return false;
		}
	}
}
