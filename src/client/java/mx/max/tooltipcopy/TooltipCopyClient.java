package mx.max.tooltipcopy;

import java.util.stream.Collectors;
import mx.max.tooltipcopy.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class TooltipCopyClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof AbstractContainerScreen<?>) {
				ScreenKeyboardEvents.allowKeyPress(screen).register(TooltipCopyClient::onKey);
			}
		});
	}

	private static boolean onKey(Screen screen, KeyEvent event) {
		if (event.key() != GLFW.GLFW_KEY_C || !event.hasControlDown()) return true;
		Slot slot = ((AbstractContainerScreenAccessor) screen).tooltipcopy$getHoveredSlot();
		if (slot == null || !slot.hasItem()) return true;
		if (event.hasShiftDown()) ImageCopier.copy();
		else copyText(slot.getItem());
		return false;
	}

	private static void copyText(ItemStack stack) {
		Minecraft client = Minecraft.getInstance();
		String text = Screen.getTooltipFromItem(client, stack).stream()
				.map(line -> ChatFormatting.stripFormatting(line.getString()))
				.collect(Collectors.joining("\n"));
		client.keyboardHandler.setClipboard(text);
		notify("Tooltip copiado como texto");
	}

	static void notify(String message) {
		Minecraft.getInstance().gui.hud.getChat()
				.addClientSystemMessage(Component.literal("[TooltipCopy] " + message));
	}
}