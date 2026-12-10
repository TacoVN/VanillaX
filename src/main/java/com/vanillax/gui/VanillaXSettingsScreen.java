package com.vanillax.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.vanillax.VanillaXConfig;
import com.vanillax.ZoomController;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class VanillaXSettingsScreen extends OptionsSubScreen {
	private static final Component TITLE = Component.literal("VanillaX Settings");
	private VanillaXOptionsList vanillaXList;
	private boolean selectingZoomKey;

	public VanillaXSettingsScreen(Screen lastScreen, Options options) {
		super(lastScreen, options, TITLE);
	}

	@Override
	protected void addOptions() {
		VanillaXConfig config = VanillaXConfig.get();
		this.addGeneralSection(config);
		this.addSliderSection(
			"PvP Tweaks",
			config,
			VanillaXConfig.Setting.SHIELD_HEIGHT,
			VanillaXConfig.Setting.FIRE_HEIGHT,
			VanillaXConfig.Setting.TOTEM_SCALE,
			VanillaXConfig.Setting.TOTEM_POP_SCALE
		);
		this.addSliderSection("Overlay", config, VanillaXConfig.Setting.PUMPKIN_OPACITY);
		this.addBugFixesSection(config);
		this.vanillaXList.refreshKeyBinds();
	}

	@Override
	protected void addContents() {
		this.vanillaXList = this.layout.addToContents(new VanillaXOptionsList(this.minecraft, this.width, this));
		this.list = this.vanillaXList;
		this.addOptions();
	}

	private void addGeneralSection(VanillaXConfig config) {
		this.addSectionHeader("General");
		this.list.addSmall(List.of(
			createToggle("Fog", config.fog, value -> config.fog = value, config),
			createToggle("Food Info", config.foodInfo, value -> config.foodInfo = value, config),
			createToggle("Eating Particles", config.eatingParticles, value -> config.eatingParticles = value, config),
			createToggle("Explosion Particles", config.explosionParticles, value -> config.explosionParticles = value, config),
			createToggle("Clean Hitboxes", config.cleanHitboxes, value -> config.cleanHitboxes = value, config),
			createToggle("Container Preview", config.containerPreview, value -> config.containerPreview = value, config),
			createToggle("Keyboard Navigation", config.keyboardNavigation, value -> config.keyboardNavigation = value, config)
		));
		this.vanillaXList.addKeyBind(
			Component.literal("Zoom"),
			InputConstants.UNKNOWN,
			config::zoomKey,
			() -> this.selectingZoomKey,
			() -> {
				this.selectingZoomKey = true;
				this.vanillaXList.refreshKeyBinds();
			},
			() -> this.applyZoomKey(InputConstants.UNKNOWN)
		);
	}

	private void addBugFixesSection(VanillaXConfig config) {
		this.addToggleSection(
			"Bug Fixes",
			createToggle("Crosshair Fix", config.crosshairFix, value -> config.crosshairFix = value, config),
			createToggle("Wither Hearts Fix", config.witherHeartsFix, value -> config.witherHeartsFix = value, config),
			createToggle("Jab Animation Fix", config.jabAnimationFix, value -> config.jabAnimationFix = value, config),
			createToggle("Riptide Fix", config.riptideFix, value -> config.riptideFix = value, config)
		);
	}

	private void addToggleSection(String title, AbstractWidget... widgets) {
		this.addSectionHeader(title);
		this.list.addSmall(List.of(widgets));
	}

	private void addSliderSection(String title, VanillaXConfig config, VanillaXConfig.Setting... settings) {
		this.addSectionHeader(title);
		List<AbstractWidget> widgets = new ArrayList<>(settings.length);
		for (VanillaXConfig.Setting setting : settings) {
			widgets.add(this.createSlider(setting, config));
		}
		this.list.addSmall(widgets);
	}

	private void addSectionHeader(String title) {
		this.list.addHeader(Component.literal(title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD));
	}

	private CycleButton<Boolean> createToggle(String label, boolean initialValue, Consumer<Boolean> setter, VanillaXConfig config) {
		return CycleButton.onOffBuilder(initialValue).create(Component.literal(label), (button, value) -> {
			setter.accept(value);
			config.save();
		});
	}

	private AbstractWidget createSlider(VanillaXConfig.Setting setting, VanillaXConfig config) {
		OptionInstance<Integer> option = new OptionInstance<>(
			setting.label(),
			OptionInstance.noTooltip(),
			(caption, value) -> Component.literal(caption.getString() + ": " + value),
			new OptionInstance.IntRange(0, 100),
			setting.get(config),
			value -> setting.set(config, value)
		);
		return option.createButton(this.options);
	}

	private void applyZoomKey(InputConstants.Key key) {
		VanillaXConfig config = VanillaXConfig.get();
		this.selectingZoomKey = false;
		config.setZoomKey(key);
		ZoomController.reset();
		config.save();
		this.vanillaXList.refreshKeyBinds();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.selectingZoomKey) {
			this.applyZoomKey(InputConstants.Type.MOUSE.getOrCreate(event.button()));
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.selectingZoomKey) {
			this.applyZoomKey(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void removed() {
		super.removed();
		VanillaXConfig.get().save();
	}
}
