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

import java.util.Hashtable;

import org.freetype.FTBitmap;
import org.freetype.FTException;
import org.freetype.FTFace;
import org.freetype.FTGlyph;
import org.freetype.FTGrayRaster;
import org.freetype.FTOutline;
import org.freetype.FTStroker;

/**
 * A font at one size and style. Values with 64 in the name are 26.6 pixels, the
 * others are whole pixels. All sizes share one face, so the methods that use the
 * face lock it. Text can be measured while another thread draws.
 */
public class FreeTypeFont {

    public static final int STYLE_PLAIN = 0;
    public static final int STYLE_BOLD = 1;
    public static final int STYLE_ITALIC = 2;

    /** Glyphs are rendered at this many positions between two pixels. */
    public static final int SUBPIXELS = 4;

    private static final int SUBPIXEL_SIZE = 64 / FreeTypeFont.SUBPIXELS;
    private static final int MAX_CACHED_GLYPHS = 2048;
    private static final FreeTypeGlyph EMPTY_GLYPH = new FreeTypeGlyph(0, 0, 0, 0, new byte[0]);

    private final FTFace face;
    private final int size;
    private final boolean bold;
    private final boolean italic;

    private final int ascent;
    private final int descent;
    private final int height;

    private final FTGrayRaster raster = new FTGrayRaster();
    private final Hashtable<Integer, FreeTypeGlyph> glyphs = new Hashtable<Integer, FreeTypeGlyph>();
    private final Hashtable<Integer, FreeTypeGlyph> outlineGlyphs = new Hashtable<Integer, FreeTypeGlyph>();
    private int outlineRadius64;

    FreeTypeFont(final FTFace face, final int size, final int style) {
        this.face = face;
        this.size = size;
        this.bold = (style & FreeTypeFont.STYLE_BOLD) != 0 && !face.bold;
        this.italic = (style & FreeTypeFont.STYLE_ITALIC) != 0 && !face.italic;
        this.select();
        this.ascent = face.getScaledAscender() >> 6;
        this.descent = -face.getScaledDescender() >> 6;
        this.height = Math.max(face.getScaledHeight() >> 6, this.ascent + this.descent);
    }

    /** The face is shared by all sizes of the font. */
    private void select() {
        this.face.setPixelSize(this.size);
    }

    public int getSize() {
        return this.size;
    }

    /** Pixels from the top of a line to the baseline. */
    public int getAscent() {
        return this.ascent;
    }

    public int getDescent() {
        return this.descent;
    }

    /** Pixels between two lines. */
    public int getHeight() {
        return this.height;
    }

    /** Pixels from the baseline down to the top of an underline. */
    public int getUnderlineOffset() {
        synchronized (this.face) {
            this.select();
            final int position = -this.face.getScaledUnderlinePosition() - this.face.getScaledUnderlineThickness() / 2;
            return Math.max(1, (position + 32) >> 6);
        }
    }

    public int getUnderlineThickness() {
        synchronized (this.face) {
            this.select();
            return Math.max(1, (this.face.getScaledUnderlineThickness() + 32) >> 6);
        }
    }

    public int getGlyphIndex(final int codePoint) {
        return this.face.getCharIndex(codePoint);
    }

    public int getAdvance64(final int glyphIndex) {
        synchronized (this.face) {
            this.select();
            final int advance = this.face.getScaledAdvance(glyphIndex);
            return this.bold && advance != 0 ? advance + FTGlyph.getBoldStrength(this.size) : advance;
        }
    }

    /** Change of the advance between two glyphs. */
    public int getKerning64(final int leftGlyphIndex, final int rightGlyphIndex) {
        synchronized (this.face) {
            this.select();
            return this.face.getKerning(leftGlyphIndex, rightGlyphIndex);
        }
    }

    public int stringWidth64(final String string, final int offset, final int length) {
        final int end = offset + length;
        int width = 0;
        int previous = 0;
        int index = offset;
        while (index < end) {
            final int codePoint = FreeTypeFont.codePointAt(string, index, end);
            index += codePoint > 0xFFFF ? 2 : 1;
            final int glyphIndex = this.getGlyphIndex(codePoint);
            width += this.getKerning64(previous, glyphIndex) + this.getAdvance64(glyphIndex);
            previous = glyphIndex;
        }
        return width;
    }

    public int stringWidth(final String string) {
        return (this.stringWidth64(string, 0, string.length()) + 63) >> 6;
    }

    public static int codePointAt(final String string, final int index, final int end) {
        final char high = string.charAt(index);
        if (high >= 0xD800 && high < 0xDC00 && index + 1 < end) {
            final char low = string.charAt(index + 1);
            if (low >= 0xDC00 && low < 0xE000) {
                return 0x10000 + ((high - 0xD800) << 10) + low - 0xDC00;
            }
        }
        return high;
    }

    /** Index of the subpixel position of a pen. */
    public static int getSubpixel(final int pen64) {
        return ((pen64 + FreeTypeFont.SUBPIXEL_SIZE / 2) & 63) / FreeTypeFont.SUBPIXEL_SIZE;
    }

    /** Pixel of a pen. Use it together with getSubpixel. */
    public static int getPixel(final int pen64) {
        return (pen64 + FreeTypeFont.SUBPIXEL_SIZE / 2) >> 6;
    }

    public FreeTypeGlyph getGlyph(final int glyphIndex, final int subpixel) {
        synchronized (this.face) {
            final Integer key = Integer.valueOf(glyphIndex * FreeTypeFont.SUBPIXELS + subpixel);
            if (this.glyphs.containsKey(key)) {
                return this.glyphs.get(key);
            }
            return this.add(this.glyphs, key, this.render(glyphIndex, subpixel, 0));
        }
    }

    /** The glyph grown on all sides. Draw it below the glyph for an outline. */
    public FreeTypeGlyph getOutlineGlyph(final int glyphIndex, final int subpixel, final int radius64) {
        synchronized (this.face) {
            if (this.outlineRadius64 != radius64) {
                this.outlineGlyphs.clear();
                this.outlineRadius64 = radius64;
            }
            final Integer key = Integer.valueOf(glyphIndex * FreeTypeFont.SUBPIXELS + subpixel);
            if (this.outlineGlyphs.containsKey(key)) {
                return this.outlineGlyphs.get(key);
            }
            return this.add(this.outlineGlyphs, key, this.render(glyphIndex, subpixel, radius64));
        }
    }

    private FreeTypeGlyph add(final Hashtable<Integer, FreeTypeGlyph> cache, final Integer key,
        final FreeTypeGlyph glyph) {
        if (cache.size() >= FreeTypeFont.MAX_CACHED_GLYPHS) {
            cache.clear();
        }
        cache.put(key, glyph);
        return glyph;
    }

    private FreeTypeGlyph render(final int glyphIndex, final int subpixel, final int radius64) {
        try {
            this.select();
            final FTGlyph glyph = this.face.loadGlyph(glyphIndex);
            if (this.italic) {
                glyph.oblique();
            }
            if (this.bold) {
                glyph.embolden(this.size);
            }
            FTOutline outline = glyph.outline;
            if (radius64 > 0) {
                outline = new FTStroker(radius64, FTStroker.LINEJOIN_ROUND, 0x10000).strokeBorder(outline, false);
            }
            outline.translate(subpixel * FreeTypeFont.SUBPIXEL_SIZE, 0);
            final FTBitmap bitmap = this.raster.render(outline);
            return new FreeTypeGlyph(bitmap.left, bitmap.top, bitmap.width, bitmap.rows, bitmap.buffer);
        } catch (FTException e) {
            // A damaged glyph is left out. The rest of the text can still be read.
            return FreeTypeFont.EMPTY_GLYPH;
        }
    }
}
