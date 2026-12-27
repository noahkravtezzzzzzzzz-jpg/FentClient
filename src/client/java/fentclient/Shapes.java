package fentclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Draws faceted, many-sided shapes. All sizes are in model pixels, y points down. */
public class Shapes {
	private static final int SIDES = 32;

	private final PoseStack.Pose pose;
	private final VertexConsumer out;
	private final float bright;

	public Shapes(PoseStack.Pose pose, VertexConsumer out, float bright) {
		this.pose = pose;
		this.out = out;
		this.bright = bright;
	}

	/** A many-sided solid built from rings. Each ring is {y, radiusX, radiusZ}. */
	public void loft(float cx, float cz, int color, float[]... rings) {
		for (int i = 0; i + 1 < rings.length; i++) {
			float[] a = rings[i], b = rings[i + 1];
			float slope = ((b[1] + b[2]) - (a[1] + a[2])) / 2 / Math.max(0.3f, Math.abs(b[0] - a[0]));
			for (int s = 0; s < SIDES; s++) {
				double mid = 2 * Math.PI * (s + 0.5) / SIDES;
				float front = (float) Math.cos(mid);
				float light = 0.76f + 0.18f * front + 0.09f * (float) Math.sin(mid) + 0.18f * Math.max(-1, Math.min(1, slope));
				light += (s % 4 == 0 ? 0.055f : s % 2 == 0 ? 0.018f : -0.025f); // shows every side
				int c = shade(color, light);
				vertex(cx, cz, a, s, c);
				vertex(cx, cz, b, s, c);
				vertex(cx, cz, b, s + 1, c);
				vertex(cx, cz, a, s + 1, c);
			}
		}
		cap(cx, cz, rings[0], shade(color, 1.05f));
		cap(cx, cz, rings[rings.length - 1], shade(color, 0.6f));
	}

	/** A faceted ball. */
	public void ball(float x, float y, float z, float rx, float ry, float rz, int color) {
		float[][] rings = new float[7][];
		for (int i = 0; i < 7; i++) {
			double lat = -Math.PI / 2 + Math.PI * i / 6;
			float w = (float) Math.max(0.12, Math.cos(lat));
			rings[i] = new float[] {y + ry * (float) Math.sin(lat), rx * w, rz * w};
		}
		loft(x, z, color, rings);
	}

	public void box(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
		Boxes.draw(pose, out, x1 / 16, y1 / 16, z1 / 16, x2 / 16, y2 / 16, z2 / 16, shade(color, 1) & 0xFFFFFF);
	}

	private void cap(float cx, float cz, float[] ring, int c) {
		for (int s = 0; s < SIDES; s++) {
			out.addVertex(pose, cx / 16, ring[0] / 16, cz / 16).setColor(c);
			vertex(cx, cz, ring, s, c);
			vertex(cx, cz, ring, s + 1, c);
			out.addVertex(pose, cx / 16, ring[0] / 16, cz / 16).setColor(c);
		}
	}

	private void vertex(float cx, float cz, float[] ring, int s, int c) {
		double angle = 2 * Math.PI * s / SIDES;
		out.addVertex(pose, (cx + ring[1] * (float) Math.sin(angle)) / 16, ring[0] / 16,
				(cz - ring[2] * (float) Math.cos(angle)) / 16).setColor(c);
	}

	private int shade(int rgb, float f) {
		f *= bright;
		int r = Math.min(255, (int) (((rgb >> 16) & 255) * f));
		int g = Math.min(255, (int) (((rgb >> 8) & 255) * f));
		int b = Math.min(255, (int) ((rgb & 255) * f));
		return 0xFF000000 | r << 16 | g << 8 | b;
	}
}
