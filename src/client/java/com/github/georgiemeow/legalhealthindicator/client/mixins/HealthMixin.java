package com.github.georgiemeow.legalhealthindicator.client.mixins;

import com.github.georgiemeow.legalhealthindicator.client.Config.ConfigManager;
import com.github.georgiemeow.legalhealthindicator.client.LegalHealthIndicatorClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

import static com.github.georgiemeow.legalhealthindicator.client.LegalHealthIndicatorClient.configManager;


@Mixin(Gui.class)
public abstract class HealthMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "renderHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui$HeartType;getSprite(ZZZ)Lnet/minecraft/resources/Identifier;"), cancellable = true)
	private void replaceHeart(GuiGraphics guiGraphics, @Coerce Object heartType, int x, int y, boolean hardcore, boolean blinking, boolean half, CallbackInfo info) {
		if (!heartType.toString().equals("NORMAL")) return;

		if(!hardcore && ConfigManager.HANDLER.instance().onlyHardcore) return;

		if (minecraft.player.getHealth() <= ConfigManager.HANDLER.instance().healthAmount && ConfigManager.HANDLER.instance().isFlipped) {
			return;
		}else if(minecraft.player.getHealth() >= ConfigManager.HANDLER.instance().healthAmount && !ConfigManager.HANDLER.instance().isFlipped) return;

		if(half){
			guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ConfigManager.HANDLER.instance().halfHeartTexture, x, y, 0.0f, 0.0f, 4, 9, 9, 9);
			info.cancel();
		}else{
			guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ConfigManager.HANDLER.instance().fullHeartTexture, x, y, 0.0f, 0.0f, 9, 9, 9, 9);
			info.cancel();
		}


	}


}