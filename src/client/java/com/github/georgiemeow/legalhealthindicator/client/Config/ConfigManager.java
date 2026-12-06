package com.github.georgiemeow.legalhealthindicator.client.Config;

import com.github.georgiemeow.legalhealthindicator.client.LegalHealthIndicatorClient;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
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
import java.io.IOException;

public class ConfigManager implements ModMenuApi {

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
    public Color primaryHealthColor = Color.ORANGE;
    @SerialEntry
    public Color secondaryHealthColor = Color.ORANGE.darker();
    @SerialEntry
    public boolean overridesEffects = false;



    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parentScreen -> YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Legal Health Indicator Config"))
                .save(() -> {
                    HANDLER.save();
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
                        .group(OptionGroup.createBuilder()
                                .name(Component.literal("Health Color Options:"))
                                .description(OptionDescription.of(Component.literal("How low you need to be for the health to change color.")))
                                .option(Option.<Color>createBuilder().name(Component.literal("Primary Health Color"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("The Primary Color your health changes when your health goes below Health Color Change threshold"))
                                                .image(fullHeartTexture, 9, 9)
                                                .build())
                                        .binding(Color.ORANGE, () -> HANDLER.instance().primaryHealthColor, newVal -> HANDLER.instance().primaryHealthColor = newVal)
                                        .controller(ColorControllerBuilder::create)
                                        .build())
                                .option(Option.<Color>createBuilder().name(Component.literal("Secondary Health Color"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("The Secondary Color your health changes to when your health goes below Health Color Change threshold"))
                                                .image(fullHeartTexture, 9, 9)
                                                .build())
                                        .binding(Color.ORANGE.darker(), () -> HANDLER.instance().secondaryHealthColor, newVal -> HANDLER.instance().secondaryHealthColor = newVal)
                                        .controller(ColorControllerBuilder::create)
                                        .build())
                                .build())
                        .build())
                .build().generateScreen(parentScreen);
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

    public void registerFullHeartTexture() {
        Minecraft.getInstance().execute(() -> {
            try {
                DynamicTexture texture = new DynamicTexture(
                        () -> "heart_replacement",
                        LegalHealthIndicatorClient.setFullHeart()
                );

                Minecraft.getInstance()
                        .getTextureManager()
                        .register(fullHeartTexture, texture);

            } catch (IOException e) {

            }
        });
    }

    public void registerHalfHeartTexture() {
        Minecraft.getInstance().execute(() -> {
            try {
                DynamicTexture texture = new DynamicTexture(
                        () -> "half_heart_replacement",
                        LegalHealthIndicatorClient.setHalfHeart()
                );

                Minecraft.getInstance()
                        .getTextureManager()
                        .register(halfHeartTexture, texture);

            } catch (IOException e) {

            }
        });
    }
}
