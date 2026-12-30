package mx.max.tooltipcopy.mixin;

import java.util.List;
import mx.max.tooltipcopy.ImageCopier;
import mx.max.tooltipcopy.TooltipBounds;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Guarda donde se dibujo el ultimo tooltip, para recortar la imagen. */
@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsExtractorMixin {
	@Inject(method = "tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;)V", at = @At("HEAD"))
	private void tooltipcopy$record(Font font, List<ClientTooltipComponent> lines, int xo, int yo,
			ClientTooltipPositioner positioner, Identifier style, CallbackInfo ci) {
		GuiGraphicsExtractor self = (GuiGraphicsExtractor) (Object) this;
		int width = 0;
		int height = lines.size() == 1 ? -2 : 0;
		for (ClientTooltipComponent line : lines) {
			width = Math.max(width, line.getWidth(font));
			height += line.getHeight(font);
		}
		Vector2ic pos = positioner.positionTooltip(self.guiWidth(), self.guiHeight(), xo, yo, width, height);
		TooltipBounds.record(pos.x(), pos.y(), width, height);
		ImageCopier.onTooltip(self);
	}
}
