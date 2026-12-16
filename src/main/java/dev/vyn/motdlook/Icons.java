package dev.vyn.motdlook;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public final class Icons {
	private Icons() {
	}

	public static byte[] fromFile(Path file) throws IOException {
		if (Files.size(file) > 20_000_000) {
			throw new IOException("File is larger than 20 MB");
		}
		BufferedImage src = ImageIO.read(file.toFile());
		if (src == null) {
			throw new IOException("Not a readable PNG or JPG");
		}
		int side = Math.min(src.getWidth(), src.getHeight());
		BufferedImage img = scale(src.getSubimage((src.getWidth() - side) / 2, (src.getHeight() - side) / 2, side, side), side);
		while (img.getWidth() / 2 >= 64) {
			img = scale(img, img.getWidth() / 2);
		}
		if (img.getWidth() != 64) {
			img = scale(img, 64);
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(img, "png", out);
		return out.toByteArray();
	}

	private static BufferedImage scale(BufferedImage src, int size) {
		BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.drawImage(src, 0, 0, size, size, null);
		g.dispose();
		return out;
	}

	public static boolean isValid(byte[] png) {
		if (png == null || png.length < 8 || (png[0] & 0xFF) != 0x89 || png[1] != 'P' || png[2] != 'N' || png[3] != 'G') {
			return false;
		}
		try {
			BufferedImage img = ImageIO.read(new ByteArrayInputStream(png));
			return img != null && img.getWidth() == 64 && img.getHeight() == 64;
		} catch (IOException | RuntimeException e) {
			return false;
		}
	}
}
