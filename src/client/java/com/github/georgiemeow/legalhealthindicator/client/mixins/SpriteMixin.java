package com.github.georgiemeow.legalhealthindicator.client.mixins;

import com.github.georgiemeow.legalhealthindicator.client.Config.ConfigManager;
import com.github.georgiemeow.legalhealthindicator.client.LegalHealthIndicatorClient;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.github.georgiemeow.legalhealthindicator.client.LegalHealthIndicatorClient.setFullHeart;
import static com.github.georgiemeow.legalhealthindicator.client.LegalHealthIndicatorClient.setHalfHeart;

@Mixin(SpriteContents.class)
public abstract class SpriteMixin {
    
    @Shadow
    @Final
    Identifier name;

    @Shadow
    @Final
    private NativeImage originalImage;

    @Inject(method = "<init>*", at = @At("TAIL"))
    private void captureHeart(CallbackInfo ci) {
        if (name.equals(Identifier.fromNamespaceAndPath("minecraft", "hud/heart/full"))) {
            LegalHealthIndicatorClient.fullHeart = new NativeImage(originalImage.format(), originalImage.getWidth(), originalImage.getHeight(), false);

            for (int x = 0; x < originalImage.getWidth(); x++) {
                for (int y = 0; y < originalImage.getHeight(); y++) {
                    LegalHealthIndicatorClient.fullHeart.setPixel(x, y, originalImage.getPixel(x, y));
                }
            }
            ConfigManager.HANDLER.load();
            ConfigManager.registerHeartColors(LegalHealthIndicatorClient.fullHeart);
            setFullHeart(true);
            ConfigManager.registerFullHeartTexture();
        } else if (name.equals(Identifier.fromNamespaceAndPath("minecraft", "hud/heart/half")))
        {
            LegalHealthIndicatorClient.halfHeart = new NativeImage(originalImage.format(), originalImage.getWidth(), originalImage.getHeight(), false);
            for (int x = 0; x < originalImage.getWidth(); x++) {
                for (int y = 0; y < originalImage.getHeight(); y++) {
                    LegalHealthIndicatorClient.halfHeart.setPixel(x, y, originalImage.getPixel(x, y));
                }
            }
            setHalfHeart(true);
            ConfigManager.registerHalfHeartTexture();
        }
    }
}