package com.novz1221.hiddenblock.client;

/** Pure bounds math, independently testable without launching Minecraft. */
public final class SectionVisibilityMath {
	private SectionVisibilityMath() {
	}

	public static boolean outsideCone(double x, double y, double z,
			double forwardX, double forwardY, double forwardZ, double radius, double degrees) {
		double distance = Math.sqrt(x * x + y * y + z * z);
		double forwardLength = Math.sqrt(forwardX * forwardX + forwardY * forwardY + forwardZ * forwardZ);
		if (degrees >= 360.0 || distance <= radius || forwardLength == 0.0) {
			return false;
		}
		double dot = (x * forwardX + y * forwardY + z * forwardZ) / (distance * forwardLength);
		double angle = Math.acos(Math.max(-1.0, Math.min(1.0, dot)));
		double angularRadius = Math.asin(Math.min(1.0, radius / distance));
		return angle > Math.toRadians(degrees * 0.5) + angularRadius + 1.0e-7;
	}
}
