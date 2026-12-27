package fentclient;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

public class Modules {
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
