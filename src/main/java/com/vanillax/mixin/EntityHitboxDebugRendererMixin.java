package com.vanillax.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vanillax.VanillaXConfig;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxDebugRendererMixin {
	@WrapOperation(
		method = "showHitboxes",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/gizmos/Gizmos;point(Lnet/minecraft/world/phys/Vec3;IF)Lnet/minecraft/gizmos/GizmoProperties;"
		)
	)
	private GizmoProperties vanillax$hideCenterPoint(Vec3 pos, int color, float size, Operation<GizmoProperties> original) {
		return VanillaXConfig.get().cleanHitboxes ? null : original.call(pos, color, size);
	}

	@WrapOperation(
		method = "showHitboxes",
		at = {
			@At(
				value = "INVOKE",
				target = "Lnet/minecraft/gizmos/Gizmos;cuboid(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/gizmos/GizmoStyle;)Lnet/minecraft/gizmos/GizmoProperties;",
				ordinal = 1
			),
			@At(
				value = "INVOKE",
				target = "Lnet/minecraft/gizmos/Gizmos;cuboid(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/gizmos/GizmoStyle;)Lnet/minecraft/gizmos/GizmoProperties;",
				ordinal = 2
			)
		}
	)
	private GizmoProperties vanillax$hideExtraBoxes(AABB aabb, GizmoStyle style, Operation<GizmoProperties> original) {
		return VanillaXConfig.get().cleanHitboxes ? null : original.call(aabb, style);
	}

	@WrapOperation(
		method = "showHitboxes",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/gizmos/Gizmos;arrow(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)Lnet/minecraft/gizmos/GizmoProperties;"
		)
	)
	private GizmoProperties vanillax$hideArrows(Vec3 start, Vec3 end, int color, Operation<GizmoProperties> original) {
		return VanillaXConfig.get().cleanHitboxes ? null : original.call(start, end, color);
	}
}
