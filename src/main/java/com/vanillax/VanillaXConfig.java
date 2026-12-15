package com.vanillax;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VanillaXConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("VanillaX");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static VanillaXConfig instance;

	public boolean fog = false;
	public boolean foodInfo = true;
	public boolean eatingParticles = false;
	public boolean explosionParticles = false;
	public boolean cleanHitboxes = true;
	public boolean containerPreview = true;
	public boolean uiNavigation = false;
	public int pumpkinOpacity = 70;
	public int shieldHeight = 50;
	public int fireHeight = 20;
	public int totemScale = 80;
	public int totemPopScale = 20;
	public boolean crosshairFix = true;
	public boolean witherHeartsFix = true;
	public boolean jabAnimationFix = true;
	public boolean riptideFix = true;

	public static VanillaXConfig get() {
		if (instance == null) {
			load();
		}
		return instance;
	}

	public static void load() {
		Path path = path();
		VanillaXConfig loaded = null;

		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				loaded = GSON.fromJson(reader, VanillaXConfig.class);
			} catch (IOException | RuntimeException exception) {
				LOGGER.warn("Could not read {}", path, exception);
			}
		}

		instance = loaded != null ? loaded : new VanillaXConfig();
		instance.clamp();
	}

	public void save() {
		clamp();
		Path path = path();

		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException exception) {
			LOGGER.warn("Could not save {}", path, exception);
		}
	}

	public float shieldHeightOffset() {
		return -0.5F * (1.0F - shieldHeight / 100.0F);
	}

	public float fireHeightOffset() {
		return -0.4F * (1.0F - fireHeight / 100.0F);
	}

	public float totemScaleFactor() {
		return totemScale / 100.0F;
	}

	public float totemPopScaleFactor() {
		return totemPopScale / 100.0F;
	}

	public float pumpkinAlpha() {
		return pumpkinOpacity / 100.0F;
	}

	private void clamp() {
		shieldHeight = Math.clamp(shieldHeight, 0, 100);
		fireHeight = Math.clamp(fireHeight, 0, 100);
		totemScale = Math.clamp(totemScale, 0, 100);
		totemPopScale = Math.clamp(totemPopScale, 0, 100);
		pumpkinOpacity = Math.clamp(pumpkinOpacity, 0, 100);
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("vanillax.json");
	}
}
