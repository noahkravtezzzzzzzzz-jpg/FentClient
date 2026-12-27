package fentclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

public class Modules {
	/** True while connected to DonutSMP, whose rules ban showing health vanilla hides. */
	public static boolean onDonut() {
		ServerData server = Minecraft.getInstance().getCurrentServer();
		return server != null && server.ip.toLowerCase().contains("donutsmp");
	}

	public static boolean fullbright() {
		return Config.get().fullbright && !onDonut();
	}

	public static boolean damageNumbers() {
		return Config.get().damageNumbers && !onDonut();
	}

	/** Text in the font chosen for the CPS and keystroke boxes. */
	public static Component text(String value, Config.TextFont font) {
		Style style = switch (font) {
			case BOLD -> Style.EMPTY.withBold(true);
			case ITALIC -> Style.EMPTY.withItalic(true);
			case THIN -> Style.EMPTY.withFont(new FontDescription.Resource(Identifier.withDefaultNamespace("uniform")));
			default -> Style.EMPTY;
		};
		return Component.literal(value).withStyle(style);
	}
}
