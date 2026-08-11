package com.prefab.gui;

import com.prefab.Utils;
import com.prefab.gui.controls.ExtendedButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class GuiUtils {
    private GuiUtils() {
    }

    public static void bindAndDrawTexture(Identifier resourceLocation, GuiGraphicsExtractor guiGraphics, int x, int y,
                                          int z, int width, int height, int textureWidth, int textureHeight) {
        drawTexture(resourceLocation, guiGraphics, x, y, z, width, height, textureWidth, textureHeight);
    }

    public static void bindAndDrawScaledTexture(Identifier resourceLocation, GuiGraphicsExtractor guiGraphics, int x,
                                                int y, int width, int height, int regionWidth, int regionHeight,
                                                int textureWidth, int textureHeight) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, resourceLocation,
                x, y, 0, 0, width, height, regionWidth, regionHeight,
                textureWidth, textureHeight);
    }

    /**
     * Draws a textured rectangle using the 26.x GUI extraction pipeline.
     */
    public static void drawTexture(Identifier resourceLocation, GuiGraphicsExtractor guiGraphics, int x, int y,
                                   int z, int width, int height, int textureWidth, int textureHeight) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, resourceLocation,
                x, y, 0, 0, width, height, textureWidth, textureHeight,
                textureWidth, textureHeight);
    }

    public static void setButtonText(ExtendedButton button, String message) {
        button.setMessage(Utils.createTextComponent(message));
    }
}
