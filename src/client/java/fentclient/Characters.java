package fentclient;

/** What each character looks like, part by part. */
public class Characters {
	private static final int GOLD = 0xF2C230;
	private static final int BLACK = 0x15151C;
	private static final int WHITE = 0xFFFFFF;

	private static float[] r(float y, float rx, float rz) {
		return new float[] {y, rx, rz};
	}

	private static Config c() { return Config.get(); }

	private static int skin() {
		return Config.color(c().bodyColor, switch (c().look) {
			case SHEEP -> 0xF3CDB4;
			case ALIEN -> 0x7BE07A;
			case SKELETON -> 0xE9E4D4;
			default -> 0xD99A72;
		});
	}

	private static int cloth() { return Config.color(c().outfitColor, 0x3566E0); }

	private static int accent() { return Config.color(c().accentColor, 0xF2C230); }

	private static boolean blinking() { return System.currentTimeMillis() % 3600 < 150; }

	private static void eye(Shapes s, float x, float y, float z, float rx, float ry, int white, int iris) {
		if (blinking()) {
			s.box(x - rx, y - 0.2f, z - 0.7f, x + rx, y + 0.3f, z, BLACK);
			return;
		}
		s.ball(x, y, z, rx, ry, 0.6f, white);
		s.ball(x, y + 0.1f, z - 0.45f, rx * 0.62f, ry * 0.68f, 0.35f, iris);
		s.ball(x, y + 0.1f, z - 0.7f, rx * 0.3f, ry * 0.36f, 0.2f, BLACK);
		s.box(x + 0.15f, y - ry * 0.45f, z - 1f, x + 0.65f, y - ry * 0.45f + 0.5f, z - 0.85f, WHITE);
	}

	public static void head(Shapes s) {
		if (c().look.ordinal() >= Config.Look.HAND_GUY.ordinal()) {
			if (c().look != Config.Look.HAND_GUY) { SpeciesGeometry.head(s, c().look); SculptedCharacters.head(s); }
			return;
		}
		int skin = skin();
		float top, eyeY, faceZ;
		switch (c().look) {
			case SHEEP -> {
				int wool = 0xFBF8F0;
				s.loft(0, 0, skin, r(-9, 2.5f, 2.5f), r(-8, 5, 4.5f), r(-4, 5.6f, 5), r(-1.5f, 4.4f, 4.4f), r(0.5f, 2.4f, 2.8f));
				for (int i = -2; i <= 2; i++) s.ball(i * 2.3f, -8.6f + Math.abs(i) * 0.6f, -1.2f, 2.1f, 2, 2.4f, i % 2 == 0 ? wool : 0xEDE8DC);
				for (int i = -1; i <= 1; i++) s.ball(i * 3, -5.5f, 3.4f, 3, 3.6f, 2.8f, wool);
				for (int side = -1; side <= 1; side += 2) {
					s.ball(side * 7, -4.4f, 0, 2.8f, 1.5f, 1.2f, skin);
					s.ball(side * 7.2f, -4.4f, -0.8f, 1.8f, 0.8f, 0.6f, 0xF29AA8);
					s.ball(side * 3.6f, -2.3f, -4.4f, 1.1f, 0.7f, 0.6f, 0xF4929E);
					eye(s, side * 2.2f, -4.6f, -4.9f, 1.4f, 1.6f, WHITE, 0x4A8FD0);
				}
				s.ball(0, -2, -5.1f, 1.1f, 0.7f, 0.6f, 0x7A4B48);
				s.box(-1.3f, -0.8f, -4.7f, 1.3f, -0.4f, -4.4f, 0x7A4B48);
				top = -10; eyeY = -4.6f; faceZ = -6.2f;
			}
			case ALIEN -> {
				s.loft(0, 0, skin, r(-13, 3, 3), r(-12, 6, 5), r(-9, 8, 6.2f), r(-6, 7, 5.8f), r(-3, 4, 4), r(0, 1.8f, 2.4f));
				for (int i = 0; i < 4; i++) s.ball(-4.5f + i * 3, -11.2f + (i % 3 == 0 ? 0.8f : 0), -3.6f, 0.8f, 0.8f, 0.8f, 0x3FAE55);
				for (int side = -1; side <= 1; side += 2) {
					eye(s, side * 3.3f, -6, -5.6f, 2.5f, 2.6f, 0x20202C, 0x7A3DF0);
					s.box(side * 0.9f - 0.3f, -3.2f, -4.4f, side * 0.9f + 0.3f, -2.6f, -4, 0x2E7D43);
					s.ball(side * 4, -16.4f, 0, 1.3f, 1.3f, 1.3f, side < 0 ? 0xFF5CA8 : 0x46E0F0);
					s.box(side * 2.6f - 0.25f, -15.4f, -0.25f, side * 2.6f + 0.25f, -12, 0.25f, 0x565D6E);
				}
				s.box(-1.4f, -1.6f, -3.9f, 1.4f, -1.1f, -3.4f, 0x2E7D43);
				top = -13; eyeY = -6; faceZ = -7;
			}
			case SKELETON -> {
				s.loft(0, 0, skin, r(-9, 3, 3), r(-8, 4.8f, 4.6f), r(-4.5f, 5, 4.8f), r(-2.5f, 3.6f, 3.8f));
				s.loft(0, -0.4f, skin, r(-2.2f, 3, 3.2f), r(0, 2.4f, 2.6f));
				for (int side = -1; side <= 1; side += 2) {
					s.ball(side * 2.1f, -4.8f, -4.4f, 1.7f, 1.8f, 0.7f, BLACK);
					if (!blinking()) s.ball(side * 2.1f, -4.8f, -5.1f, 0.55f, 0.55f, 0.35f, 0xFF4040);
				}
				s.ball(0, -2.8f, -4.5f, 0.7f, 0.9f, 0.4f, BLACK);
				for (int i = -2; i <= 2; i++) s.box(i * 1.05f - 0.4f, -1.5f, -3.9f, i * 1.05f + 0.4f, -0.2f, -3.3f, WHITE);
				top = -9; eyeY = -4.8f; faceZ = -5.8f;
			}
			default -> {
				s.loft(0, 0, skin, r(-8.8f, 2.6f, 2.6f), r(-7.6f, 4.4f, 4.2f), r(-4, 4.8f, 4.5f), r(-1.5f, 4.6f, 4.4f), r(0.8f, 3, 3));
				int hair = 0x4A2F1E;
				for (int side = -1; side <= 1; side += 2) {
					s.ball(side * 4.9f, -4, 0, 1, 1.5f, 1.1f, skin);
					eye(s, side * 1.9f, -4.8f, -4.3f, 1.1f, 1.1f, WHITE, 0x6B4226);
					s.box(side * 1.9f - 1.2f, -6.7f, -4.9f, side * 1.9f + 1.2f, -6.1f, -4.4f, hair);
					s.ball(side * 3.1f, -2.7f, -3.9f, 1, 0.7f, 0.6f, 0xD9796B);
					s.ball(side * 1.3f, -1.7f, -4.6f, 1.6f, 0.7f, 0.7f, hair); // mustache
				}
				s.ball(0, -3, -4.8f, 1, 1.1f, 1.1f, 0xC9805C);
				s.ball(0, -0.3f, -3.2f, 2.8f, 1.5f, 1.8f, hair); // beard
				s.ball(0, -8.4f, 0.6f, 3.8f, 1.2f, 3.8f, hair);
				top = -9; eyeY = -4.8f; faceZ = -5.6f;
			}
		}

		switch (c().hat) {
			case TOP_HAT -> {
				s.loft(0, 0, BLACK, r(top - 0.3f, 6, 6), r(top + 0.6f, 6, 6));
				s.loft(0, 0, BLACK, r(top - 7, 3.8f, 3.8f), r(top, 3.4f, 3.4f));
				s.loft(0, 0, accent(), r(top - 2.2f, 3.8f, 3.8f), r(top - 0.8f, 3.7f, 3.7f));
			}
			case CAP -> {
				s.loft(0, 0, cloth(), r(top - 2.4f, 1.5f, 1.5f), r(top - 1.4f, 4, 4), r(top + 1, 4.8f, 4.8f));
				s.loft(0, -5.5f, accent(), r(top + 0.2f, 3.2f, 3), r(top + 1, 3.2f, 3));
				s.ball(0, top - 2.6f, 0, 0.7f, 0.6f, 0.7f, accent());
			}
			case CROWN -> {
				s.loft(0, 0, GOLD, r(top - 2, 4.4f, 4.4f), r(top + 0.6f, 4, 4));
				for (int i = 0; i < 6; i++) {
					double a = i * Math.PI / 3;
					float x = 3.9f * (float) Math.sin(a), z = -3.9f * (float) Math.cos(a);
					s.loft(x, z, GOLD, r(top - 4.6f, 0.2f, 0.2f), r(top - 2, 1.1f, 1.1f));
					s.ball(x, top - 0.8f, z * 1.12f, 0.6f, 0.7f, 0.6f, i % 2 == 0 ? 0xE0393E : 0x3566E0);
				}
			}
			default -> { }
		}

		float spread = c().look == Config.Look.ALIEN ? 3.3f : 2.2f;
		if (c().glasses == Config.Glasses.SHADES) {
			for (int side = -1; side <= 1; side += 2) {
				s.box(side * spread - 2, eyeY - 1.2f, faceZ - 0.4f, side * spread + 2, eyeY + 1.1f, faceZ, BLACK);
				s.box(side * spread - 1.6f, eyeY - 0.8f, faceZ - 0.5f, side * spread - 0.6f, eyeY - 0.3f, faceZ - 0.4f, 0x8FD8FF);
			}
			s.box(-spread, eyeY - 1, faceZ - 0.3f, spread, eyeY - 0.5f, faceZ, BLACK);
		} else if (c().glasses == Config.Glasses.ROUND) {
			for (int side = -1; side <= 1; side += 2) {
				for (int i = 0; i < 12; i++) {
					double a = i * Math.PI / 6;
					float x = side * spread + 1.8f * (float) Math.cos(a), y = eyeY + 1.8f * (float) Math.sin(a);
					s.box(x - 0.35f, y - 0.35f, faceZ - 0.4f, x + 0.35f, y + 0.35f, faceZ, accent());
				}
			}
			s.box(-spread + 1.6f, eyeY - 0.3f, faceZ - 0.3f, spread - 1.6f, eyeY + 0.2f, faceZ, accent());
		}
	}

	public static void body(Shapes s) {
		if (c().look == Config.Look.HAND_GUY) { SculptedCharacters.handBody(s, skin()); return; }
		if (c().look.ordinal() >= Config.Look.CURLY.ordinal()) { SpeciesGeometry.body(s, c().look); return; }
		int skin = skin(), cloth = cloth(), accent = accent();
		Config.Outfit outfit = c().outfit;
		float front; // how far the chest sticks out

		if (c().look == Config.Look.SKELETON) {
			for (int i = 0; i < 6; i++) s.ball(0, 1.5f + i * 2, 1, 1.1f, 0.9f, 1.1f, skin);
			for (int i = 0; i < 4; i++) {
				float w = 4.6f - i * 0.4f, y = 1.2f + i * 1.9f;
				for (int side = -1; side <= 1; side += 2) {
					s.box(Math.min(0, side * w), y, -2.4f, Math.max(0, side * w), y + 0.8f, -1.4f, skin);
					s.box(Math.min(side * w, side * (w - 0.8f)), y, -2.4f, Math.max(side * w, side * (w - 0.8f)), y + 0.8f, 1.6f, skin);
				}
			}
			s.box(-0.5f, 1, -2.6f, 0.5f, 8, -1.6f, skin);
			s.loft(0, 0, skin, r(10, 3.8f, 2.2f), r(12.5f, 2.4f, 1.8f));
			front = 2.8f;
			if (outfit == Config.Outfit.NONE) {
				chain(s, front);
				return;
			}
		}

		boolean big = c().look == Config.Look.BIG_GUY;
		int base = switch (outfit) {
			case NONE -> c().look == Config.Look.SHEEP ? 0xFBF8F0 : skin;
			case SUIT -> 0x23232E;
			case OVERALLS -> 0xF4F4F4;
			default -> cloth;
		};

		if (c().look != Config.Look.SKELETON) {
			if (big) {
				s.loft(0, -0.8f, base, r(-0.3f, 3.8f, 2.6f), r(2, 5.8f, 3.8f), r(5, 6.8f, 6), r(8, 7.6f, 7.4f), r(10.5f, 6.8f, 6.2f), r(12.5f, 4.4f, 3.6f));
				front = 8.6f;
				if (outfit == Config.Outfit.NONE) s.ball(0, 8.6f, -8.2f, 0.7f, 0.9f, 0.4f, 0x9A5F45); // belly button
			} else {
				s.loft(0, 0, base, r(-0.3f, 2.6f, 2), r(1.5f, 4.8f, 3.2f), r(6, 4.6f, 3.6f), r(10, 5, 3.8f), r(12.5f, 3.6f, 2.8f));
				front = 3.9f;
			}
		} else {
			s.loft(0, 0, base, r(0, 3, 2.4f), r(1.5f, 5, 3), r(9, 4.6f, 3), r(10.5f, 4, 2.6f));
			front = 3.3f;
		}
		float z = -front;

		switch (outfit) {
			case HOODIE -> {
				s.ball(0, 1, 3.2f, 3.8f, 2.4f, 2.2f, cloth);
				s.box(-3, 7, z - 0.3f, 3, 10, z + 1, darker(cloth));
				for (int side = -1; side <= 1; side += 2) {
					s.box(side * 1.2f - 0.25f, 1.5f, z - 0.4f, side * 1.2f + 0.25f, 5, z + 0.4f, WHITE);
					s.ball(side * 1.2f, 5.3f, z - 0.2f, 0.5f, 0.6f, 0.4f, accent);
				}
			}
			case SUIT -> {
				s.box(-1.6f, 0.8f, z - 0.2f, 1.6f, 7, z + 1, WHITE);
				s.box(-0.6f, 1.6f, z - 0.45f, 0.6f, 7.5f, z - 0.2f, accent);
				s.ball(0, 1.4f, z - 0.3f, 1, 0.8f, 0.6f, accent);
				for (int i = 0; i < 2; i++) s.ball(1.9f, 8 + i * 1.8f, z, 0.5f, 0.5f, 0.4f, GOLD);
				s.box(-3.6f, 3, z, -2.2f, 3.6f, z + 0.8f, WHITE);
			}
			case OVERALLS -> {
				s.box(-3.4f, 4, z - 0.3f, 3.4f, 10, z + 1, cloth);
				s.box(-2, 6, z - 0.5f, 2, 8.5f, z - 0.3f, darker(cloth));
				for (int side = -1; side <= 1; side += 2) {
					s.box(side * 2.8f - 0.6f, 0.3f, z, side * 2.8f + 0.6f, 4.2f, z + 1.6f, cloth);
					s.ball(side * 2.8f, 4.6f, z - 0.3f, 0.7f, 0.7f, 0.4f, GOLD);
				}
				s.loft(0, big ? -0.8f : 0, cloth, r(10, big ? 7.2f : 5.2f, big ? 6.8f : 4), r(12.8f, big ? 4.6f : 3.8f, big ? 3.8f : 3));
			}
			default -> {
				if (c().look == Config.Look.SHEEP) {
					for (int i = 0; i < 8; i++) {
						double a = i * Math.PI / 4;
						float x = 4 * (float) Math.sin(a), wz = 3 * (float) Math.cos(a);
						s.ball(x, 4, wz, 2.4f, 2.4f, 2.2f, i % 2 == 0 ? 0xFBF8F0 : 0xEDE8DC);
						s.ball(x, 9, wz, 2.4f, 2.4f, 2.2f, i % 2 == 0 ? 0xEDE8DC : 0xFBF8F0);
					}
					front = 5.2f;
				}
			}
		}
		if (c().look == Config.Look.SHEEP) s.ball(0, 11, 4.6f, 2, 2, 2, 0xFBF8F0); // tail
		if (outfit != Config.Outfit.NONE && c().look != Config.Look.SKELETON) {
			s.loft(0, big ? -0.8f : 0, 0x3A2A20, r(10.2f, big ? 7.3f : 5.2f, big ? 6.9f : 4), r(11.2f, big ? 6.4f : 4.6f, big ? 5.8f : 3.6f));
			s.box(-1, 10.1f, big ? -8 : -4.4f, 1, 11.3f, big ? -7 : -3.4f, GOLD);
		}
		chain(s, front);
	}

	private static void chain(Shapes s, float front) {
		if (!c().chain) return;
		for (int i = -5; i <= 5; i++) {
			float y = 5.5f - i * i * 0.18f;
			s.ball(i * 0.62f, y, -front - 0.3f + i * i * 0.04f, 0.5f, 0.5f, 0.4f, GOLD);
		}
		s.ball(0, 6.7f, -front - 0.4f, 1.1f, 1.2f, 0.5f, accent());
	}

	/** side is -1 for the right arm and 1 for the left. */
	public static void arm(Shapes s, int side) {
		if (c().look == Config.Look.HAND_GUY) return;
		if (c().look.ordinal() >= Config.Look.CURLY.ordinal()) { SpeciesGeometry.arm(s, c().look, side); return; }
		int skin = skin();
		float x = side * 1.4f;
		boolean clothed = c().outfit != Config.Outfit.NONE;
		int sleeve = c().outfit == Config.Outfit.SUIT ? 0x23232E : c().outfit == Config.Outfit.OVERALLS ? 0xF4F4F4 : cloth();

		if (c().look == Config.Look.SKELETON && !clothed) {
			s.ball(x, 0, 0, 1.4f, 1.4f, 1.4f, skin);
			s.loft(x, 0, skin, r(0.5f, 0.7f, 0.7f), r(3.8f, 0.6f, 0.6f));
			s.ball(x, 4, 0, 1, 0.9f, 1, skin);
			s.loft(x, 0, skin, r(4.4f, 0.6f, 0.6f), r(7.8f, 0.7f, 0.7f));
		} else {
			float w = c().look == Config.Look.BIG_GUY ? 2.8f : c().look == Config.Look.ALIEN ? 1.8f : 2.2f;
			if (!clothed && c().look == Config.Look.SHEEP) skin = 0xFBF8F0;
			s.loft(x, 0, clothed ? sleeve : skin, r(-2, w * 0.5f, w * 0.5f), r(-0.8f, w, w), r(4, w * 0.92f, w * 0.92f), r(7.4f, w * 0.75f, w * 0.75f));
			if (clothed) s.loft(x, 0, accent(), r(6.6f, w * 0.92f, w * 0.92f), r(7.6f, w * 0.88f, w * 0.88f));
		}

		int hand = c().look == Config.Look.SHEEP ? 0x6B554A : skin();
		s.ball(x, 8.7f, 0, 1.7f, 1.6f, 1.7f, hand);
		if (c().look == Config.Look.SHEEP) {
			s.box(x - 0.2f, 9.4f, -1.9f, x + 0.2f, 10.4f, -1.2f, 0x2C201B); // hoof split
		} else {
			for (int i = -1; i <= 1; i++) s.ball(x + i, 10.2f, -0.4f, 0.5f, 1, 0.55f, hand);
			s.ball(x - side * 1.7f, 8.8f, -0.8f, 0.55f, 0.9f, 0.55f, hand); // thumb
		}
	}

	public static void leg(Shapes s) {
		if (c().look == Config.Look.HAND_GUY) return;
		if (c().look.ordinal() >= Config.Look.CURLY.ordinal()) { SpeciesGeometry.leg(s, c().look); return; }
		int skin = skin();
		boolean clothed = c().outfit != Config.Outfit.NONE;
		int pants = c().outfit == Config.Outfit.SUIT ? 0x23232E : c().outfit == Config.Outfit.OVERALLS ? cloth() : 0x34405E;

		if (c().look == Config.Look.SKELETON && !clothed) {
			s.loft(0, 0, skin, r(0, 0.8f, 0.8f), r(4.8f, 0.7f, 0.7f));
			s.ball(0, 5.2f, -0.1f, 1.1f, 1, 1.1f, skin);
			s.loft(0, 0, skin, r(5.6f, 0.7f, 0.7f), r(10, 0.8f, 0.8f));
		} else {
			float w = c().look == Config.Look.BIG_GUY ? 2.8f : 2.1f;
			s.loft(0, 0, clothed ? pants : skin, r(0, w, w), r(5, w * 0.9f, w * 0.9f), r(10, w * 0.8f, w * 0.8f));
		}
		int shoe = c().look == Config.Look.SHEEP ? 0x6B554A : c().look == Config.Look.SKELETON && !clothed ? skin : accent();
		s.loft(0, -0.8f, shoe, r(9.4f, 1.8f, 2.2f), r(10.6f, 2.4f, 3.3f), r(11.6f, 2.4f, 3.3f));
		if (c().look != Config.Look.SHEEP && clothed) s.loft(0, -0.8f, WHITE, r(11.4f, 2.6f, 3.5f), r(12.1f, 2.6f, 3.5f));
	}

	private static int darker(int c) {
		return ((c >> 1) & 0x7F7F7F) + ((c >> 2) & 0x3F3F3F);
	}
}
