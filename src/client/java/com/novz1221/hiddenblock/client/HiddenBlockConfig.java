package com.novz1221.hiddenblock.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simple JSON configuration stored in {@code config/hiddenblock.json}.
 */
public final class HiddenBlockConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("HiddenBlock");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("hiddenblock.json");

	private static HiddenBlockConfig instance = new HiddenBlockConfig();

	/** Master switch; can be toggled at runtime with the key bind or command. */
	public boolean enabled = true;

	/** Hide sections whose line of sight is blocked by opaque blocks. */
	public boolean occlusionCulling = true;

	/** Hide sections behind the camera / outside the vanilla frustum. */
	public boolean strictFrustum = true;

	/** Render only sections within this cone (in degrees) around the look direction. 360 = disabled. */
	public double viewConeDegrees = 120.0;

	/** Maximum distance (in blocks) for line-of-sight occlusion tests. */
	public double maxOcclusionDistance = 48.0;

	/** Sections closer than this distance (in blocks) are never culled, preventing clipping artifacts. */
	public double nearProtectionRadius = 12.0;

	private HiddenBlockConfig() {
	}

	public static HiddenBlockConfig get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			save();
			return;
		}

		try {
			String json = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
			HiddenBlockConfig loaded = GSON.fromJson(json, HiddenBlockConfig.class);
			if (loaded != null) {
				instance = loaded;
				instance.clamp();
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Failed to read Hidden Block config, using defaults: {}", e.getMessage());
		}
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(CONFIG_PATH, GSON.toJson(instance), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOGGER.warn("Failed to save Hidden Block config: {}", e.getMessage());
		}
	}

	public void clamp() {
		this.viewConeDegrees = clamp(this.viewConeDegrees, 30.0, 360.0);
		this.maxOcclusionDistance = clamp(this.maxOcclusionDistance, 8.0, 256.0);
		this.nearProtectionRadius = clamp(this.nearProtectionRadius, 4.0, 64.0);
	}

	private static double clamp(double value, double min, double max) {
		if (Double.isNaN(value)) return min;
		return Math.max(min, Math.min(max, value));
	}
}
