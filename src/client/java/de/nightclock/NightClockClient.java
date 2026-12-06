package de.nightclock;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * Zeigt oben links im HUD an, wann die nächste Nacht beginnt
 * bzw. wann es wieder Tag wird (in echter Zeit, 20 Ticks = 1 Sekunde).
 */
public class NightClockClient implements ClientModInitializer {

	private static final long DAY_LENGTH = 24000L;
	/** Ab hier ist es dunkel (Mobs spawnen, Himmel ist dunkel). */
	private static final long NIGHT_START = 13000L;
	/** Ab hier ist wieder Morgen. */
	private static final long NIGHT_END = 23000L;
	/** Ab hier kann man im Bett schlafen. */
	private static final long SLEEP_START = 12542L;

	private static final int COLOR_DAY = 0xFFFFD84D;
	private static final int COLOR_NIGHT = 0xFF8EA8FF;
	private static final int COLOR_INFO = 0xFFCCCCCC;

	@Override
	public void onInitializeClient() {
		HudElementRegistry.addLast(
				Identifier.of("nightclock", "hud"),
				NightClockClient::render
		);
	}

	private static void render(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		ClientWorld world = client.world;
		if (world == null || client.player == null || client.options.hudHidden) {
			return;
		}

		// Tag/Nacht-Zyklus gibt es nur in der Oberwelt
		if (!world.getRegistryKey().equals(World.OVERWORLD)) {
			return;
		}

		long time = Math.floorMod(world.getTimeOfDay(), DAY_LENGTH);
		boolean night = time >= NIGHT_START && time < NIGHT_END;

		String line1;
		String line2 = null;
		int color;

		if (night) {
			long ticksLeft = NIGHT_END - time;
			line1 = "Nacht – Tag in " + format(ticksLeft);
			color = COLOR_NIGHT;
		} else {
			long ticksLeft = Math.floorMod(NIGHT_START - time, DAY_LENGTH);
			line1 = "Tag – Nacht in " + format(ticksLeft);
			color = COLOR_DAY;

			if (time < SLEEP_START) {
				line2 = "Schlafen möglich in " + format(SLEEP_START - time);
			} else {
				line2 = "Schlafen jetzt möglich";
			}
		}

		int x = 6;
		int y = 6;
		var font = client.textRenderer;
		context.drawTextWithShadow(font, Text.literal(line1), x, y, color);
		if (line2 != null) {
			context.drawTextWithShadow(font, Text.literal(line2), x, y + font.fontHeight + 2, COLOR_INFO);
		}
	}

	/** Ticks → "m:ss" in echter Zeit. */
	private static String format(long ticks) {
		long totalSeconds = ticks / 20L;
		long minutes = totalSeconds / 60L;
		long seconds = totalSeconds % 60L;
		return String.format("%d:%02d", minutes, seconds);
	}
}
