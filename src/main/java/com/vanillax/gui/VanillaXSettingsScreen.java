package com.vanillax.gui;

import com.vanillax.VanillaXConfig;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.InputType;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

public class VanillaXSettingsScreen extends OptionsSubScreen {
	private static final Component TITLE = Component.literal("VanillaX Settings");
	private boolean dirty;

	public VanillaXSettingsScreen(Screen lastScreen, Options options) {
		super(lastScreen, options, TITLE);
	}

	@Override
	protected void addOptions() {
		VanillaXConfig config = VanillaXConfig.get();
		this.addGeneralSection(config);
		this.addSection(
			"PvP Tweaks",
			this.createSlider("Shield Height", config.shieldHeight, value -> config.shieldHeight = value),
			this.createSlider("Fire Height", config.fireHeight, value -> config.fireHeight = value),
			this.createSlider("Totem Scale", config.totemScale, value -> config.totemScale = value),
			this.createSlider("Totem Pop Scale", config.totemPopScale, value -> config.totemPopScale = value)
		);
		this.addBugFixesSection(config);
	}

	@Override
	protected void addContents() {
		this.list = this.layout.addToContents(new VanillaXOptionsList(this.minecraft, this.width, this));
		this.addOptions();
	}

	private void addGeneralSection(VanillaXConfig config) {
		this.addSection(
			"General",
			createToggle("Fog", config.fog, value -> config.fog = value, config),
			createToggle("Food Info", config.foodInfo, value -> config.foodInfo = value, config),
			createToggle("Eating Particles", config.eatingParticles, value -> config.eatingParticles = value, config),
			createToggle("Explosion Particles", config.explosionParticles, value -> config.explosionParticles = value, config),
			createToggle("Clean Hitboxes", config.cleanHitboxes, value -> config.cleanHitboxes = value, config),
			createToggle("Container Preview", config.containerPreview, value -> config.containerPreview = value, config),
			createToggle("UI Navigation", config.uiNavigation, value -> {
				config.uiNavigation = value;
				if (!value && this.minecraft != null) {
					this.minecraft.mouseHandler.onInputTypeChanged(InputType.NONE);
				}
			}, config),
			this.createSlider("Pumpkin Opacity", config.pumpkinOpacity, value -> config.pumpkinOpacity = value)
		);
	}

	private void addBugFixesSection(VanillaXConfig config) {
		this.addSection(
			"Bug Fixes",
			createToggle("Crosshair Fix", config.crosshairFix, value -> config.crosshairFix = value, config),
			createToggle("Wither Hearts Fix", config.witherHeartsFix, value -> config.witherHeartsFix = value, config),
			createToggle("Jab Animation Fix", config.jabAnimationFix, value -> config.jabAnimationFix = value, config),
			createToggle("Riptide Fix", config.riptideFix, value -> config.riptideFix = value, config)
		);
	}

	private void addSection(String title, AbstractWidget... widgets) {
		this.addSectionHeader(title);
		this.list.addSmall(List.of(widgets));
	}

	private void addSectionHeader(String title) {
		this.list.addHeader(Component.literal(title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD));
	}

	private CycleButton<Boolean> createToggle(String label, boolean initialValue, Consumer<Boolean> setter, VanillaXConfig config) {
		return CycleButton.onOffBuilder(initialValue).create(Component.literal(label), (button, value) -> {
			setter.accept(value);
			config.save();
			this.dirty = false;
		});
	}

	private AbstractWidget createSlider(String label, int initialValue, IntConsumer setter) {
		OptionInstance<Integer> option = new OptionInstance<>(
			label,
			OptionInstance.noTooltip(),
			(caption, value) -> Component.literal(caption.getString() + ": " + value),
			new OptionInstance.IntRange(0, 100),
			initialValue,
			value -> {
				setter.accept(value);
				this.dirty = true;
			}
		);
		return option.createButton(this.options);
	}

	@Override
	public void removed() {
		super.removed();
		if (this.dirty) {
			VanillaXConfig.get().save();
			this.dirty = false;
		}
	}
}
