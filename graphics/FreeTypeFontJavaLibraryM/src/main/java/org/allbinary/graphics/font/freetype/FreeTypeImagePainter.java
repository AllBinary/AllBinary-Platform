/*
 * AllBinary Open License Version 1
 * Copyright (c) 2026 AllBinary
 * 
 * By agreeing to this license you and any business entity you represent are
 * legally bound to the AllBinary Open License Version 1 legal agreement.
 * 
 * You may obtain the AllBinary Open License Version 1 legal agreement from
 * AllBinary or the root directory of AllBinary's AllBinary Platform repository.
 * 
 * Created By: Travis Berthelot
 * 
 */
package org.allbinary.graphics.font.freetype;

import javax.microedition.lcdui.Graphics;

/** Paints text images. A platform without drawRGB, such as OpenGL, installs its own painter. */
public class FreeTypeImagePainter {

    private static FreeTypeImagePainter instance = new FreeTypeImagePainter();

    public static FreeTypeImagePainter getInstance() {
        return FreeTypeImagePainter.instance;
    }

    public static void setInstance(final FreeTypeImagePainter painter) {
        FreeTypeImagePainter.instance = painter;
    }

    private int[] pixels = new int[0];

    /**
     * Paints the image with the top left of the text box at x and y.
     *
     * @param alpha 0 to 255
     */
    public void paint(final Graphics graphics, final FreeTypeImage image, final int x, final int y, final int alpha) {
        if (alpha <= 0) {
            return;
        }
        int[] source = image.pixels;
        if (alpha < 255) {
            if (this.pixels.length < source.length) {
                this.pixels = new int[source.length];
            }
            for (int index = 0; index < source.length; index++) {
                final int pixel = source[index];
                this.pixels[index] = ((((pixel >>> 24) * alpha) / 255) << 24) | (pixel & 0xFFFFFF);
            }
            source = this.pixels;
        }
        graphics.drawRGB(source, 0, image.width, x - image.margin, y - image.margin, image.width, image.height, true);
    }
}
