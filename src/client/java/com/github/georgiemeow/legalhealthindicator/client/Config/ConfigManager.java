package com.github.georgiemeow.legalhealthindicator.client.Config;

import com.mojang.blaze3d.platform.NativeImage;
import dev.isxander.yacl3.api.Binding;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.StateManager;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import java.awt.*;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.github.georgiemeow.legalhealthindicator.client.LegalHealthIndicatorClient.*;

public class ConfigManager implements ModMenuApi {

    static DynamicTexture heartTexture;
    static Identifier heartID = Identifier.fromNamespaceAndPath("minecraft", "textures/gui/sprites/hud/heart/full.png");
    public static final ConfigClassHandler<ConfigManager> HANDLER = ConfigClassHandler.createBuilder(ConfigManager.class)
            .id(Identifier.fromNamespaceAndPath("legalhealthindicatorclient", "config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("legalHealthConfig.json5"))
                    .setJson5(true)
                    .build())
            .build();

    @SerialEntry
    public float healthAmount = 10f;
    @SerialEntry
    public boolean isFlipped = false;
    @SerialEntry
    public boolean onlyHardcore = false;
    @SerialEntry
    public boolean overridesEffects = false;
    @SerialEntry
    public Map<String, Map<Integer, Integer>> heartColors = new HashMap<>();



    public static String getHeartResourcePack(){
        if(Minecraft.getInstance().getResourceManager().getResource(heartID).orElse(null) != null){
            return Objects.requireNonNull(Minecraft.getInstance().getResourceManager().getResource(heartID).orElse(null)).sourcePackId();
        }else{
            return "default";
        }
    }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {


        return parentScreen -> {
           ConfigCategory.Builder categories = ConfigCategory.createBuilder()
                   .name(Component.literal("Heart Colors"));

           List<Map.Entry<Integer, Integer>> entryList = new ArrayList<>(ConfigManager.HANDLER.instance().heartColors.get(getHeartResourcePack()).entrySet());
          for(int i = 0; i < ConfigManager.HANDLER.instance().heartColors.get(getHeartResourcePack()).size(); i++) {
                Map.Entry<Color, Color> colorEntry = new AbstractMap.SimpleEntry<>(new Color(entryList.get(i).getKey()), new Color(entryList.get(i).getValue()));
                categories.option(Option.<Color>createBuilder()
                                .name(Component.literal("Heart Color " + (i + 1)))
                                .description(OptionDescription.createBuilder()
                                        .image(fullHeartTexture,
                                                fullHeart.getWidth(),
                                                fullHeart.getHeight())
                                        .build())
                               .stateManager(StateManager.createInstant(Binding.generic(colorEntry.getKey(),
                                               () -> new Color(ConfigManager.HANDLER.instance().heartColors.get(getHeartResourcePack()).get(colorEntry.getKey().getRGB())),
                                               newVal -> ConfigManager.HANDLER.instance().heartColors.computeIfAbsent(getHeartResourcePack(), k -> new HashMap<>()).put(colorEntry.getKey().getRGB(), newVal.getRGB()))))

                        .addListener((option, event) ->{
                            setFullHeart(false);
                            setHalfHeart(false);
                            registerFullHeartTexture();
                            registerHalfHeartTexture();
                        })
                        .controller(ColorControllerBuilder::create)
                        .build());

            }
                return YetAnotherConfigLib.createBuilder()
                        .title(Component.literal("Legal Health Indicator Config"))
                        .save(() -> {
                            HANDLER.save();
                            setFullHeart(false);
                            setHalfHeart(false);
                            registerFullHeartTexture();
                            registerHalfHeartTexture();
                        })
                        .category(ConfigCategory.createBuilder()
                                .name(Component.literal("Health Options"))
                                .tooltip(Component.literal("The configuration for this mod."))
                                .group(OptionGroup.createBuilder()
                                        .name(Component.literal("Health Settings:"))
                                        .description(OptionDescription.of(Component.literal("How low you need to be for the health to change color.")))
                                        .option(Option.<Float>createBuilder()
                                                .name(Component.literal("Color Change Threshold"))
                                                .description(OptionDescription.of(Component.literal("How low you need to be for the health to change color.")))
                                                .binding(5f, () -> HANDLER.instance().healthAmount / 2, newVal -> HANDLER.instance().healthAmount = newVal * 2)
                                                .controller(option -> FloatSliderControllerBuilder.create(option)
                                                        .range(0f, 10f)
                                                        .step(0.5f))
                                                .build())
                                        .option(Option.<Boolean>createBuilder()
                                                .name(Component.literal("Change Color Only Above Threshold"))
                                                .description(OptionDescription.of(Component.literal("Change health color when your health is above the threshold")))
                                                .binding(false, () -> HANDLER.instance().isFlipped, newVal -> HANDLER.instance().isFlipped = newVal)
                                                .controller(BooleanControllerBuilder::create)
                                                .build())
                                        .option(Option.<Boolean>createBuilder()
                                                .name(Component.literal("Change Only In Hardcore Mode"))
                                                .description(OptionDescription.of(Component.literal("Change health color only when you are in hardcore mode")))
                                                .binding(false, () -> HANDLER.instance().onlyHardcore, newVal -> HANDLER.instance().onlyHardcore = newVal)
                                                .controller(BooleanControllerBuilder::create)
                                                .build())
                                        .option(Option.<Boolean>createBuilder()
                                                .name(Component.literal("Override effects"))
                                                .description(OptionDescription.of(Component.literal("Override sprite changes from effects")))
                                                .binding(false, () -> HANDLER.instance().overridesEffects, newVal -> HANDLER.instance().overridesEffects = newVal)
                                                .controller(BooleanControllerBuilder::create)
                                                .build())
                                        .build())
                                .build())
                        .category(categories.build())
            .build().generateScreen(parentScreen);

        };
    }
    public static final Identifier fullHeartTexture =
            Identifier.fromNamespaceAndPath(
                    "legalhealthindicatorclient",
                    "heart_replacement"
            );
    public static final Identifier halfHeartTexture =
            Identifier.fromNamespaceAndPath(
                    "legalhealthindicatorclient",
                    "half_heart_replacement"
            );



    public static void registerFullHeartTexture() {

        Minecraft.getInstance().execute(() -> {
            if(heartTexture != null){
                Minecraft.getInstance()
                        .getTextureManager().release(fullHeartTexture);
                heartTexture = null;
            }
            NativeImage textureImage = new NativeImage(
                    fullHeart.format(),
                    fullHeart.getWidth(),
                    fullHeart.getHeight(),
                    false
            );

            for (int x = 0; x < fullHeart.getWidth(); x++) {
                for (int y = 0; y < fullHeart.getHeight(); y++) {
                    textureImage.setPixel(x, y, fullHeart.getPixel(x, y));
                }
            }
            heartTexture = new DynamicTexture(
                    () -> "heart_replacement",
                    textureImage);

                Minecraft.getInstance()
                        .getTextureManager()
                        .register(fullHeartTexture, heartTexture);

        });
    }
    public static void registerHeartColors(NativeImage heartImage){
        Set<Color> colors = new HashSet<>();
        for(int x = 0; x <= heartImage.getWidth() -1; x++){
            for(int y = 0; y <= heartImage.getHeight() -1; y++){
                if((heartImage.getPixel(x,y) >>> 24) != 0)
                    colors.add(new Color(heartImage.getPixel(x, y), true));
            }
        }
        for(Color color : colors.stream().toList()) {
            if(ConfigManager.HANDLER.instance().heartColors.computeIfAbsent(getHeartResourcePack(), k -> new HashMap<>()).get(color.getRGB()) != null)
            {
                ConfigManager.HANDLER.instance().heartColors.computeIfAbsent(getHeartResourcePack(), k -> new HashMap<>())
                        .put(color.getRGB() ,ConfigManager.HANDLER.instance().heartColors.computeIfAbsent(getHeartResourcePack(), k -> new HashMap<>()).get(color.getRGB()));
            }else{
                ConfigManager.HANDLER.instance().heartColors.computeIfAbsent(getHeartResourcePack(), k -> new HashMap<>()).put(color.getRGB(), color.getRGB());
            }
        }
    }

    public static void registerHalfHeartTexture() {
        Minecraft.getInstance().execute(() -> {
        if(heartTexture != null){
            Minecraft.getInstance()
                    .getTextureManager().release(halfHeartTexture);
            heartTexture = null;
        }
        NativeImage textureImage = new NativeImage(
                halfHeart.format(),
                halfHeart.getWidth(),
                halfHeart.getHeight(),
                false
        );

        for (int x = 0; x < halfHeart.getWidth(); x++) {
            for (int y = 0; y < halfHeart.getHeight(); y++) {
                textureImage.setPixel(x, y, halfHeart.getPixel(x, y));
            }
        }
        heartTexture = new DynamicTexture(
                () -> "heart_replacement",
                textureImage);

        Minecraft.getInstance()
                .getTextureManager()
                .register(halfHeartTexture, heartTexture);

    });
    }
}
