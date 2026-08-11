package com.prefab.neoforge.events;

import com.mojang.blaze3d.platform.InputConstants;
import com.prefab.ClientModRegistryBase;
import com.prefab.ModRegistryBase;
import com.prefab.PrefabBase;
import com.prefab.structures.render.StructureRenderHandler;
import com.prefab.config.ModConfiguration;
import com.prefab.config.RecipeMapGuiProvider;
import com.prefab.config.StructureOptionGuiProvider;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.AutoConfigClient;
import me.shedaniel.autoconfig.gui.registry.GuiRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterDebugRenderersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;


// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = PrefabBase.MODID, value = Dist.CLIENT)
public class ModClientEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ClientModRegistryBase.RegisterGuis();

        GuiRegistry registry = AutoConfigClient.getGuiRegistry(ModConfiguration.class);
        RecipeMapGuiProvider providerMap = new RecipeMapGuiProvider();
        StructureOptionGuiProvider structureOptionGuiProvider = new StructureOptionGuiProvider();

        registry.registerPredicateProvider(providerMap, (field) -> field.getDeclaringClass() == ModConfiguration.class
                && field.getName().equals("recipes"));
        registry.registerPredicateProvider(structureOptionGuiProvider, (field) -> field.getDeclaringClass()
                == ModConfiguration.class && field.getName().equals("structureOptions"));

        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class, () -> (container, parent)
                -> AutoConfigClient.getConfigScreen(ModConfiguration.class, parent).get());
    }

    /**
     * Contains the keybindings registered.
     */
    public static ArrayList<KeyMapping> keyBindings = new ArrayList<KeyMapping>();
    public static KeyMapping.Category category;

    @SubscribeEvent
    public static void KeyBindRegistrationEvent(RegisterKeyMappingsEvent event) {
        category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(PrefabBase.MODID, "structure_preview"));
        KeyMapping binding = new KeyMapping(
                "Build Current Structure", // The translation key of the keybinding's name
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                category // The translation key of the keybinding's category.
        );

        event.register(binding);

        ModClientEvents.keyBindings.add(binding);
    }

    /** Register Prefab grass blocks with the 26.x tint-source API. */
    @SubscribeEvent
    public static void registerBlockTintSources(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(
                List.of(BlockTintSources.grass()),
                ModRegistryBase.GrassWall, ModRegistryBase.GrassSlab, ModRegistryBase.GrassStairs);
    }

    /**
     * Registers Prefab's world-space structure preview through NeoForge's 26.2
     * debug-renderer API. This replaces the old DebugRenderer mixin and runs
     * inside Minecraft's active GizmoCollector during render-state extraction.
     */
    @SubscribeEvent
    public static void registerDebugRenderers(RegisterDebugRenderersEvent event) {
        event.register((camX, camY, camZ, debugValues, frustum, partialTicks) -> {
            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.player != null && !minecraft.player.isCrouching()) {
                StructureRenderHandler.renderStructureStartPositionBox();
                StructureRenderHandler.renderPreview(minecraft.player);
            }

            if (ClientModRegistryBase.structureScanners != null && !ClientModRegistryBase.structureScanners.isEmpty()) {
                StructureRenderHandler.renderScanningBoxes();
            }
        });
    }

}
