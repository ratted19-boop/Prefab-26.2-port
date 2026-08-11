package com.prefab.gui.controls;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.awt.*;
import java.util.function.BiFunction;

/**
 * Prefab's text box wrapper.
 *
 * Minecraft 26.x rewrote EditBox input/render extraction.  Rather than carrying
 * a fork of the old vanilla implementation, Prefab now subclasses the current
 * vanilla EditBox and keeps only the small compatibility surface the mod uses.
 */
public class GuiTextBox extends EditBox {
    /** Kept for source compatibility with Prefab's existing screen setup. */
    public int backgroundColor = Color.WHITE.getRGB();

    /** Kept for source compatibility; forwarded to EditBox#setTextShadow. */
    public boolean drawsTextShadow = false;

    public GuiTextBox(Font font, int x, int y, int width, int height, Component text) {
        super(font, x, y, width, height, text);
        this.setTextShadow(this.drawsTextShadow);
    }

    public GuiTextBox(Font font, int x, int y, int width, int height, GuiTextBox copyFrom, Component text) {
        super(font, x, y, width, height, copyFrom, text);
        this.setTextShadow(this.drawsTextShadow);
    }

    /**
     * Compatibility adapter for the formatter API used by older Prefab code.
     */
    public void setFormatter(BiFunction<String, Integer, FormattedCharSequence> formatter) {
        this.addFormatter(formatter::apply);
    }

    /** Older Prefab name retained as an alias for setFocused. */
    public void setFocus(boolean focused) {
        this.setFocused(focused);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.setTextShadow(this.drawsTextShadow);
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
