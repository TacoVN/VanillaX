package com.vanillax;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

public final class ZoomController {
	private static final double DEFAULT_ZOOM = 4.0;
	private static final double MIN_ZOOM = 1.5;
	private static final double MAX_ZOOM = 25.0;
	private static final double SCROLL_STEP = 1.18;
	private static final double SMOOTH_SPEED = 18.0;
	private static final long SOUND_COOLDOWN_MS = 120L;

	private static boolean zooming;
	private static double targetZoom = DEFAULT_ZOOM;
	private static double currentFovScale = 1.0;
	private static long lastFrameNanos;
	private static long lastSoundMs;
	private static WeakReference<Object> lastLevel = new WeakReference<>(null);

	private ZoomController() {
	}

	public static boolean isZooming() {
		return zooming;
	}

	public static boolean isActive() {
		return zooming || currentFovScale < 0.9995;
	}

	public static double fovScale() {
		return currentFovScale;
	}

	public static double sensitivityScale() {
		return currentFovScale;
	}

	public static void reset() {
		zooming = false;
		targetZoom = DEFAULT_ZOOM;
		currentFovScale = 1.0;
		lastFrameNanos = 0L;
		lastLevel = new WeakReference<>(null);
	}

	public static boolean handleKey(@Nullable Minecraft minecraft, InputConstants.@Nullable Key key, int action) {
		if (minecraft == null || key == null || action == 2) {
			return false;
		}

		InputConstants.Key bound = VanillaXConfig.get().zoomKey();
		if (bound.equals(InputConstants.UNKNOWN) || !bound.equals(key)) {
			return false;
		}

		if (action == 0) {
			if (zooming) {
				setZooming(minecraft, false, true);
				return true;
			}
			return false;
		}

		if (action == 1 && !minecraft.options.keyDebugModifier.isDown() && canZoom(minecraft)) {
			targetZoom = DEFAULT_ZOOM;
			setZooming(minecraft, true, true);
			return true;
		}

		return false;
	}

	public static boolean handleScroll(int wheel) {
		if (!zooming || wheel == 0) {
			return false;
		}

		targetZoom = Math.clamp(targetZoom * Math.pow(SCROLL_STEP, wheel), MIN_ZOOM, MAX_ZOOM);
		return true;
	}

	public static void update(@Nullable Minecraft minecraft) {
		if (minecraft == null || minecraft.level == null || minecraft.player == null) {
			reset();
			return;
		}

		if (lastLevel.get() != minecraft.level) {
			reset();
			lastLevel = new WeakReference<>(minecraft.level);
			return;
		}

		if (zooming && (!canZoom(minecraft) || VanillaXConfig.get().zoomKey().equals(InputConstants.UNKNOWN))) {
			setZooming(minecraft, false, true);
		}

		long now = System.nanoTime();
		double dt = lastFrameNanos == 0L ? 0.0 : Math.clamp((now - lastFrameNanos) / 1.0e9, 0.0, 0.1);
		lastFrameNanos = now;

		double goalScale = zooming ? (1.0 / targetZoom) : 1.0;
		if (Math.abs(currentFovScale - goalScale) < 0.0005) {
			currentFovScale = goalScale;
		} else {
			double alpha = 1.0 - Math.exp(-SMOOTH_SPEED * dt);
			currentFovScale += (goalScale - currentFovScale) * alpha;
		}
	}

	private static boolean canZoom(@Nullable Minecraft minecraft) {
		return minecraft != null
			&& minecraft.level != null
			&& minecraft.player != null
			&& minecraft.gui != null
			&& minecraft.gui.screen() == null
			&& minecraft.gui.overlay() == null
			&& minecraft.isWindowActive();
	}

	private static void setZooming(@Nullable Minecraft minecraft, boolean active, boolean playSound) {
		if (zooming == active) {
			return;
		}

		zooming = active;
		if (!active) {
			targetZoom = DEFAULT_ZOOM;
		}

		if (playSound && minecraft != null && minecraft.player != null) {
			long nowMs = Util.getMillis();
			if (nowMs - lastSoundMs >= SOUND_COOLDOWN_MS) {
				lastSoundMs = nowMs;
				minecraft.player.playSound(active ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F);
			}
		}
	}
}
