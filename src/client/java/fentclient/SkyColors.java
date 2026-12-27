package fentclient;

public class SkyColors {
	/** Returns {top of sky, horizon}, or null to leave the sky alone. */
	public static int[] current() {
		return switch (Config.get().sky) {
			case SUNSET -> new int[] {0x4B3A8C, 0xFF8A4C};
			case PINK -> new int[] {0xF28AC4, 0xFFD6E8};
			case GALAXY -> new int[] {0x0D0630, 0x4A2388};
			case BLOOD -> new int[] {0x2A0508, 0xA8202A};
			case MINT -> new int[] {0x3FC9B0, 0xD8FFF0};
			default -> null;
		};
	}
}
