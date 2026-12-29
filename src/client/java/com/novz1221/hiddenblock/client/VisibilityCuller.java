package com.novz1221.hiddenblock.client;

import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Conservative section bounds checks; sampled rays cannot prove full occlusion. */
public final class VisibilityCuller {
	public static int lastCulledSections = 0;

	private VisibilityCuller() {
	}

	public static boolean shouldHide(SectionRenderDispatcher.RenderSection section,
			Vec3 cameraPos, Vec3 forward, Frustum frustum, HiddenBlockConfig config,
			ViewArea viewArea, EnclosureCheckBudget enclosureBudget) {
		AABB box = section.getBoundingBox();
		// Measure distance to the bounds, not the center: the camera may be inside
		// a corner of a section whose center is farther than the protection radius.
		double dx = Math.max(Math.max(box.minX - cameraPos.x, 0.0), cameraPos.x - box.maxX);
		double dy = Math.max(Math.max(box.minY - cameraPos.y, 0.0), cameraPos.y - box.maxY);
		double dz = Math.max(Math.max(box.minZ - cameraPos.z, 0.0), cameraPos.z - box.maxZ);
		if (dx * dx + dy * dy + dz * dz <= config.nearProtectionRadius * config.nearProtectionRadius) {
			return false;
		}

		Vec3 center = box.getCenter();
		double width = box.maxX - box.minX;
		double height = box.maxY - box.minY;
		double depth = box.maxZ - box.minZ;
		double radius = 0.5 * Math.sqrt(width * width + height * height + depth * depth);
		if (SectionVisibilityMath.outsideCone(center.x - cameraPos.x,
				center.y - cameraPos.y, center.z - cameraPos.z,
				forward.x, forward.y, forward.z, radius, config.viewConeDegrees)) {
			return true;
		}
		if (config.strictFrustum && frustum != null && !frustum.isVisible(box)) {
			return true;
		}
		return config.enclosedSectionCulling
				&& EnclosedSectionCuller.shouldHide(section, viewArea, enclosureBudget);
	}

	public static Vec3 lookDirection(float yawDegrees, float pitchDegrees) {
		float yaw = Mth.PI * yawDegrees / 180.0F;
		float pitch = Mth.PI * pitchDegrees / 180.0F;
		float cosPitch = Mth.cos(pitch);
		return new Vec3(-Mth.sin(yaw) * cosPitch, -Mth.sin(pitch),
				Mth.cos(yaw) * cosPitch).normalize();
	}
}
