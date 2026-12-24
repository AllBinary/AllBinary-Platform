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

/** Text drawn into transparent ARGB pixels. */
public class FreeTypeImage {

    public final int width;
    public final int height;
    public final int[] pixels;

    /** Pixels outside of the text box on each side, for outlines and shadows. */
    public final int margin;

    /** Number of text lines. */
    public final int lines;

    FreeTypeImage(final int width, final int height, final int margin, final int lines) {
        this.width = width;
        this.height = height;
        this.margin = margin;
        this.lines = lines;
        this.pixels = new int[width * height];
    }

    /** Blends a glyph with its left baseline point at x and y. */
    void blend(final FreeTypeGlyph glyph, final int x, final int y, final int color) {
        final int left = x + glyph.left;
        final int top = y - glyph.top;
        for (int row = Math.max(0, -top); row < glyph.height && top + row < this.height; row++) {
            int source = row * glyph.width + Math.max(0, -left);
            int target = (top + row) * this.width + Math.max(0, left);
            final int end = Math.min(glyph.width, this.width - left);
            for (int column = Math.max(0, -left); column < end; column++) {
                final int alpha = glyph.coverage[source] & 0xFF;
                if (alpha != 0) {
                    this.pixels[target] = FreeTypeImage.over(this.pixels[target], color, alpha);
                }
                source++;
                target++;
            }
        }
    }

    private static int over(final int below, final int color, final int alpha) {
        final int belowAlpha = below >>> 24;
        if (alpha == 255 || belowAlpha == 0) {
            return (alpha << 24) | (color & 0xFFFFFF);
        }
        final int belowPart = belowAlpha * (255 - alpha);
        final int total = alpha * 255 + belowPart;
        int result = ((total + 127) / 255) << 24;
        for (int shift = 0; shift <= 16; shift += 8) {
            final int channel = ((color >> shift) & 0xFF) * alpha * 255 + ((below >> shift) & 0xFF) * belowPart;
            result |= ((channel + total / 2) / total) << shift;
        }
        return result;
    }
}
