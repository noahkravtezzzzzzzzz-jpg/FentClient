package fentclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class Shapes {
	private static final int RINGS = 12;
	private static final int SLICES = 18;

	/** A smoothly shaded rounded shape. Sizes are in blocks, y points down. */
	public static void ellipsoid(PoseStack.Pose p, VertexConsumer v, float cx, float cy, float cz,
			float rx, float ry, float rz, int rgb, float brightness) {
		for (int i = 0; i < RINGS; i++) {
			for (int j = 0; j < SLICES; j++) {
				point(p, v, i, j, cx, cy, cz, rx, ry, rz, rgb, brightness);
				point(p, v, i + 1, j, cx, cy, cz, rx, ry, rz, rgb, brightness);
				point(p, v, i + 1, j + 1, cx, cy, cz, rx, ry, rz, rgb, brightness);
				point(p, v, i, j + 1, cx, cy, cz, rx, ry, rz, rgb, brightness);
			}
		}
	}

	private static void point(PoseStack.Pose p, VertexConsumer v, int i, int j, float cx, float cy, float cz,
			float rx, float ry, float rz, int rgb, float brightness) {
		double lat = Math.PI * i / RINGS - Math.PI / 2;
		double lon = 2 * Math.PI * j / SLICES;
		float nx = (float) (Math.cos(lat) * Math.sin(lon));
		float ny = (float) Math.sin(lat);
		float nz = (float) (-Math.cos(lat) * Math.cos(lon));
		// soft light from above and in front
		float light = (0.78f - 0.2f * ny - 0.08f * nz) * brightness;
		int r = Math.min(255, (int) (((rgb >> 16) & 255) * light));
		int g = Math.min(255, (int) (((rgb >> 8) & 255) * light));
		int b = Math.min(255, (int) ((rgb & 255) * light));
		v.addVertex(p, cx + rx * nx, cy + ry * ny, cz + rz * nz).setColor(0xFF000000 | r << 16 | g << 8 | b);
	}
}
