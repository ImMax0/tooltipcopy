package mx.max.tooltipcopy;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

final class ImageCopier {
	private static final int BORDER = 4;

	static void copy() {
		Minecraft client = Minecraft.getInstance();
		TooltipBounds bounds = TooltipBounds.recent();
		if (bounds == null) {
			TooltipCopyClient.notify("No hay tooltip visible");
			return;
		}
		int scale = (int) client.getWindow().getGuiScale();
		Path folder = client.gameDirectory.toPath().resolve("screenshots").resolve("tooltips");
		Screenshot.takeScreenshot(client.gameRenderer.mainRenderTarget(), full -> {
			try (full) {
				int left = Math.max(0, (bounds.x() - BORDER) * scale);
				int top = Math.max(0, (bounds.y() - BORDER) * scale);
				int right = Math.min(full.getWidth(), (bounds.x() + bounds.width() + BORDER) * scale);
				int bottom = Math.min(full.getHeight(), (bounds.y() + bounds.height() + BORDER) * scale);
				if (right <= left || bottom <= top) return;
				Files.createDirectories(folder);
				Path file = folder.resolve("tooltip-" + System.currentTimeMillis() + ".png").toAbsolutePath();
				try (NativeImage crop = new NativeImage(right - left, bottom - top, false)) {
					for (int y = top; y < bottom; y++) {
						for (int x = left; x < right; x++) crop.setPixel(x - left, y - top, full.getPixel(x, y));
					}
					crop.writeToFile(file);
				}
				CompletableFuture.supplyAsync(() -> toClipboard(file)).thenAccept(ok -> client.execute(() ->
						TooltipCopyClient.notify(ok ? "Imagen copiada"
								: "No se pudo copiar; quedo en screenshots/tooltips")));
			} catch (IOException e) {
				TooltipCopyClient.notify("Error al guardar la imagen: " + e.getMessage());
			}
		});
	}

	private static boolean toClipboard(Path file) {
		String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
		String path = file.toString();
		if (os.contains("win")) {
			String script = "Add-Type -AssemblyName System.Windows.Forms,System.Drawing; "
					+ "$i=[System.Drawing.Image]::FromFile('" + path.replace("'", "''") + "'); "
					+ "[System.Windows.Forms.Clipboard]::SetImage($i); $i.Dispose()";
			return run(null, "powershell", "-NoProfile", "-STA", "-Command", script);
		}
		if (os.contains("mac")) {
			String escaped = path.replace("\\", "\\\\").replace("\"", "\\\"");
			return run(null, "osascript", "-e",
					"set the clipboard to (read (POSIX file \"" + escaped + "\") as «class PNGf»)");
		}
		return run(file.toFile(), "wl-copy", "--type", "image/png")
				|| run(null, "xclip", "-selection", "clipboard", "-t", "image/png", "-i", path);
	}

	private static boolean run(File input, String... command) {
		try {
			ProcessBuilder builder = new ProcessBuilder(command)
					.redirectOutput(ProcessBuilder.Redirect.DISCARD)
					.redirectError(ProcessBuilder.Redirect.DISCARD);
			if (input != null) builder.redirectInput(input);
			Process process = builder.start();
			return process.waitFor(15, TimeUnit.SECONDS) && process.exitValue() == 0;
		} catch (IOException e) {
			return false;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		}
	}
}