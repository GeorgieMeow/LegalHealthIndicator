package com.github.georgiemeow.legalhealthindicator.client;

import com.github.georgiemeow.legalhealthindicator.client.Config.ConfigManager;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.ClientModInitializer;

import java.io.IOException;
import java.util.Objects;

public class LegalHealthIndicatorClient implements ClientModInitializer {
	public ConfigManager configManager;
	@Override
	public void onInitializeClient() {
		configManager = new ConfigManager();
		ConfigManager.HANDLER.load();
		configManager.registerFullHeartTexture();
		configManager.registerHalfHeartTexture();
    }
	public static NativeImage setFullHeart() throws IOException {
		NativeImage image = NativeImage.read(Objects.requireNonNull(LegalHealthIndicatorClient.class.getResourceAsStream("/full.png")));
		for(int x = 0; x <= image.getWidth() - 1; x++){
			for(int y = 0; y <= image.getHeight() - 1; y++){
					if (image.getPixel(x, y) == 0xFFFF1313) {
						image.setPixel(x, y, ConfigManager.HANDLER.instance().primaryHealthColor.getRGB());
					}
					if (image.getPixel(x, y) == 0xFFBB1313) {
					image.setPixel(x, y, ConfigManager.HANDLER.instance().secondaryHealthColor.getRGB());
					}
				}
			}
			return image;
		}
	public static NativeImage setHalfHeart() throws IOException {
		NativeImage image = NativeImage.read(Objects.requireNonNull(LegalHealthIndicatorClient.class.getResourceAsStream("/half.png")));
		for(int x = 0; x <= image.getWidth() - 1; x++){
			for(int y = 0; y <= image.getHeight() - 1; y++){
				if (image.getPixel(x, y) == 0xFFFF1313) {
					image.setPixel(x, y, ConfigManager.HANDLER.instance().primaryHealthColor.getRGB());
				}
				if (image.getPixel(x, y) == 0xFFBB1313) {
					image.setPixel(x, y, ConfigManager.HANDLER.instance().secondaryHealthColor.getRGB());
				}
			}

		}
		return image;
	}
	}