package com.novz1221.hiddenblock.client;

import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Decides whether a compiled 16x16x16 render section is hidden from the player.
 *
 * <p>A section is hidden when it is outside the configured view cone, rejected by
 * the camera frustum, or completely blocked from the camera by opaque blocks
 * (line-of-sight occlusion). Nearby sections are always kept so that moving the
 * camera never reveals empty holes at the edge of near clipping planes.
 */
public final class VisibilityCuller {
	/** Number of sections hidden on the most recent frame (for diagnostics). */
	public static int lastCulledSections = 0;

	private static final double OCCLUSION_STEP = 0.5;

	private VisibilityCuller() {
	}

	public static boolean shouldHide(
			SectionRenderDispatcher.RenderSection section,
			ClientLevel level,
			Vec3 cameraPos,
			Vec3 forward,
			Frustum frustum,
			HiddenBlockConfig config) {
		AABB box = section.getBoundingBox();
		Vec3 center = box.getCenter();

		double dx = center.x - cameraPos.x;
		double dy = center.y - cameraPos.y;
		double dz = center.z - cameraPos.z;
		double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

		if (dist < Math.max(config.nearProtectionRadius, 4.0)) {
			return false;
		}

		if (config.viewConeDegrees < 360.0) {
			double halfCone = Math.toRadians(config.viewConeDegrees * 0.5);
			double width = box.maxX - box.minX;
			double height = box.maxY - box.minY;
			double depth = box.maxZ - box.minZ;
			double radius = 0.5 * Math.sqrt(width * width + height * height + depth * depth);
			double angularRadius = Math.atan(radius / Math.max(dist - radius, 1.0));
			double maxAngle = Math.min(Math.PI, halfCone + angularRadius);

			double dot = (dx * forward.x + dy * forward.y + dz * forward.z) / dist;
			if (dot < Math.cos(maxAngle)) {
				return true;
			}
		}

		if (config.strictFrustum && frustum != null && !frustum.isVisible(box)) {
			return true;
		}

		if (config.occlusionCulling && dist <= config.maxOcclusionDistance) {
			// If the camera itself is inside an opaque block, do not occlude anything.
			if (level.getBlockState(BlockPos.containing(cameraPos)).canOcclude()) {
				return false;
			}

			long targetNode = section.getSectionNode();
			if (isOccluded(level, cameraPos, center, dist, targetNode)
					&& isOccluded(level, cameraPos, corner(box, 0, 0), dist, targetNode)
					&& isOccluded(level, cameraPos, corner(box, 1, 0), dist, targetNode)
					&& isOccluded(level, cameraPos, corner(box, 0, 1), dist, targetNode)
					&& isOccluded(level, cameraPos, corner(box, 1, 1), dist, targetNode)) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Casts a sampled ray from the camera to {@code target}, returning true when an
	 * opaque, solid block is hit before entering the destination section.
	 */
	private static boolean isOccluded(ClientLevel level, Vec3 from, Vec3 target, double dist, long targetNode) {
		int steps = (int) Math.ceil(dist / OCCLUSION_STEP);
		double stepLength = dist / steps;

		for (int i = 2; i < steps - 1; i++) {
			double t = (i * stepLength) / dist;
			BlockPos pos = BlockPos.containing(
					from.x + (target.x - from.x) * t,
					from.y + (target.y - from.y) * t,
					from.z + (target.z - from.z) * t);

			long node = SectionPos.asLong(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
			if (node == targetNode) {
				return false;
			}

			BlockState state = level.getBlockState(pos);
			if (state.canOcclude() && state.isSolidRender()) {
				return true;
			}
		}

		return false;
	}

	/** Returns a sample point near one of the four horizontal corners of a section. */
	private static Vec3 corner(AABB box, int xSide, int zSide) {
		return new Vec3(
				xSide == 0 ? box.minX + 1.0 : box.maxX - 1.0,
				(box.minY + box.maxY) * 0.5,
				zSide == 0 ? box.minZ + 1.0 : box.maxZ - 1.0);
	}

	/** Builds the normalized look direction from yaw and pitch (in degrees). */
	public static Vec3 lookDirection(float yawDegrees, float pitchDegrees) {
		float yaw = Mth.PI * yawDegrees / 180.0F;
		float pitch = Mth.PI * pitchDegrees / 180.0F;
		float cosPitch = Mth.cos(pitch);
		return new Vec3(
				-Mth.sin(yaw) * cosPitch,
				-Mth.sin(pitch),
				Mth.cos(yaw) * cosPitch).normalize();
	}
}
