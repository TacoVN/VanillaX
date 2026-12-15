package com.vanillax;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum SprintMode implements StringRepresentable {
	HOLD("hold", Component.translatable("options.key.hold")),
	TOGGLE("toggle", Component.translatable("options.key.toggle")),
	PERMANENT("permanent", Component.literal("Permanent"));

	private static final Codec<SprintMode> CODEC = StringRepresentable.fromEnum(SprintMode::values);
	private static final OptionInstance.Enum<SprintMode> VALUE_SET = new OptionInstance.Enum<>(List.of(values()), CODEC);

	private final String serializedName;
	private final Component label;

	SprintMode(String serializedName, Component label) {
		this.serializedName = serializedName;
		this.label = label;
	}

	@Override
	public String getSerializedName() {
		return this.serializedName;
	}

	public static OptionInstance<SprintMode> createOption(Options options, SprintOptionsAccess access) {
		SprintMode initial = access.vanillax$isPermanentSprint()
			? PERMANENT
			: (options.toggleSprint().get() ? TOGGLE : HOLD);
		return new OptionInstance<>(
			"key.sprint",
			OptionInstance.noTooltip(),
			(caption, value) -> value.label,
			VALUE_SET,
			initial,
			value -> {
				access.vanillax$setPermanentSprint(value == PERMANENT);
				options.toggleSprint().set(value == TOGGLE);
				if (value != TOGGLE) {
					options.keySprint.setDown(false);
				}
			}
		);
	}
}
