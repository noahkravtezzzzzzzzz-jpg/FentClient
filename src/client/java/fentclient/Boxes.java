package fentclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class Boxes {
	/** Draws a solid box, shading each side differently so it looks 3D. */
	public static void draw(PoseStack.Pose p, VertexConsumer v, float x1, float y1, float z1, float x2, float y2, float z2, int rgb) {
		int front = shade(rgb, 1.0f), back = shade(rgb, 0.75f), side = shade(rgb, 0.85f), top = shade(rgb, 0.95f), bottom = shade(rgb, 0.65f);
		quad(p, v, front, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1);
		quad(p, v, back, x2, y1, z2, x1, y1, z2, x1, y2, z2, x2, y2, z2);
		quad(p, v, side, x1, y1, z2, x1, y1, z1, x1, y2, z1, x1, y2, z2);
		quad(p, v, side, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1);
		quad(p, v, bottom, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2);
		quad(p, v, top, x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1);
	}

	private static void quad(PoseStack.Pose p, VertexConsumer v, int color, float... c) {
		for (int i = 0; i < 12; i += 3) {
			v.addVertex(p, c[i], c[i + 1], c[i + 2]).setColor(color);
		}
	}

	private static int shade(int rgb, float f) {
		int r = (int) (((rgb >> 16) & 255) * f);
		int g = (int) (((rgb >> 8) & 255) * f);
		int b = (int) ((rgb & 255) * f);
		return 0xFF000000 | r << 16 | g << 8 | b;
	}
}
