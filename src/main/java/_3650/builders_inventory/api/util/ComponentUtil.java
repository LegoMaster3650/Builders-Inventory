package _3650.builders_inventory.api.util;

import java.util.List;
import java.util.Optional;

import com.google.common.collect.Lists;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public class ComponentUtil {
	
	public static List<Component> toFlatList(final Component component) {
		return toFlatList(component, Style.EMPTY);
	}
	
	public static List<Component> toFlatList(final Component component, Style parentStyle) {
		List<Component> result = Lists.newArrayList();
		component.visitUnbounded((style, string) -> {
			if (!string.isEmpty()) {
				result.add(Component.literal(string).withStyle(style));
			}
			
			return Optional.empty();
		}, parentStyle);
		return result;
	}
	
}
