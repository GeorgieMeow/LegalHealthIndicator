package com.github.georgiemeow.legalhealthindicator.client;

import com.github.georgiemeow.legalhealthindicator.client.Config.ConfigManager;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.ClientModInitializer;
import java.util.HashMap;
import java.util.Map;

import static com.github.georgiemeow.legalhealthindicator.client.Config.ConfigManager.getHeartResourcePack;

public class LegalHealthIndicatorClient implements ClientModInitializer {
	public static NativeImage fullHeart;
	public static NativeImage halfHeart;
	public static NativeImage ogFullHeart;
	public static NativeImage ogHalfHeart;
	@Override
	public void onInitializeClient() {
		ConfigManager.HANDLER.load();

    }

	public static NativeImage setFullHeart(boolean isReloading) {
		if(ogFullHeart == null || isReloading){
			ogFullHeart = new NativeImage(
					fullHeart.format(),
					fullHeart.getWidth(),
					fullHeart.getHeight(),
					false
			);

			for (int x = 0; x < fullHeart.getWidth(); x++) {
				for (int y = 0; y < fullHeart.getHeight(); y++) {
					ogFullHeart.setPixel(x, y, fullHeart.getPixel(x, y));
				}
			}
		}
		if(fullHeart !=null) {
			for (int x = 0; x < fullHeart.getWidth() -1; x++) {
				for (int y = 0; y < fullHeart.getHeight() -1; y++) {
					for (Map.Entry<Integer, Integer> color : ConfigManager.HANDLER.instance().heartColors.computeIfAbsent(getHeartResourcePack(), k -> new HashMap<>()).entrySet()) {
						if (ogFullHeart.getPixel(x, y) == color.getKey())
							fullHeart.setPixel(x, y, color.getValue());
					}
				}
			}
		}
		return fullHeart;
	}
	public static NativeImage setHalfHeart(boolean isReloading) {

		if(ogHalfHeart == null || isReloading){
			ogHalfHeart = new NativeImage(
					halfHeart.format(),
					halfHeart.getWidth(),
					halfHeart.getHeight(),
					false
			);

			for (int x = 0; x < halfHeart.getWidth(); x++) {
				for (int y = 0; y < halfHeart.getHeight(); y++) {
					ogHalfHeart.setPixel(x, y, halfHeart.getPixel(x, y));
				}
			}
		}
		if(halfHeart != null) {
			for (int x = 0; x < ogHalfHeart.getWidth(); x++) {
				for (int y = 0; y < ogHalfHeart.getHeight(); y++) {
					for (Map.Entry<Integer, Integer> color : ConfigManager.HANDLER.instance().heartColors.computeIfAbsent(getHeartResourcePack(), k -> new HashMap<>()).entrySet()) {
						if (ogHalfHeart.getPixel(x, y) == color.getKey())
							halfHeart.setPixel(x, y, color.getValue());
					}
				}
			}
		}
		return halfHeart;
	}
}