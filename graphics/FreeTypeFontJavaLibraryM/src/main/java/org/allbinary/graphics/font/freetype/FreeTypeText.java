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

/**
 * Text with several styles, line breaks, alignment, outlines and shadows. Add
 * the parts and then draw it into an image.
 */
public class FreeTypeText {

    public static final int ALIGN_LEFT = 0;
    public static final int ALIGN_CENTER = 1;
    public static final int ALIGN_RIGHT = 2;

    private static final int MAX_SIZE = 4096;

    private int count;
    private int[] codePoints = new int[64];
    private int[] parts = new int[64];

    private FreeTypeTextStyle[] styles = new FreeTypeTextStyle[4];
    private FreeTypeFont[] fonts = new FreeTypeFont[4];
    private int partCount;

    private int[] glyphs = new int[0];
    /** Pen position of each character from the start of its line. */
    private int[] pens = new int[0];

    private int lineCount;
    private int[] lineStarts = new int[0];
    /** End of the characters to draw. It does not include the space at a line break. */
    private int[] lineEnds = new int[0];
    private int[] lineWidths = new int[0];
    private int[] baselines = new int[0];

    private int width;
    private int height;

    private static int[] grow(final int[] source, final int size) {
        final int[] result = new int[size];
        System.arraycopy(source, 0, result, 0, source.length);
        return result;
    }

    /** Adds text after the text that was already added. */
    public void add(final String string, final FreeTypeTextStyle style) {
        if (this.partCount == this.styles.length) {
            final FreeTypeTextStyle[] newStyles = new FreeTypeTextStyle[this.partCount * 2];
            final FreeTypeFont[] newFonts = new FreeTypeFont[this.partCount * 2];
            System.arraycopy(this.styles, 0, newStyles, 0, this.partCount);
            System.arraycopy(this.fonts, 0, newFonts, 0, this.partCount);
            this.styles = newStyles;
            this.fonts = newFonts;
        }
        this.styles[this.partCount] = style;
        this.fonts[this.partCount] =
            FreeTypeFontFactory.getInstance().getFont(style.family, style.style, style.size);

        final int end = string.length();
        if (this.count + end > this.codePoints.length) {
            final int size = Math.max(this.count + end, this.count * 2);
            this.codePoints = FreeTypeText.grow(this.codePoints, size);
            this.parts = FreeTypeText.grow(this.parts, size);
        }
        int index = 0;
        while (index < end) {
            final int codePoint = FreeTypeFont.codePointAt(string, index, end);
            index += codePoint > 0xFFFF ? 2 : 1;
            if (codePoint != '\r') {
                this.codePoints[this.count] = codePoint == '\t' ? ' ' : codePoint;
                this.parts[this.count] = this.partCount;
                this.count++;
            }
        }
        this.partCount++;
    }

    private void addLine(final int start, final int end, final int nextStart, final int lineWidth) {
        int ascent = 0;
        int below = 0;
        // An empty line has the height of its line break.
        final int last = Math.min(Math.max(nextStart, start + 1), this.count);
        for (int index = Math.min(start, this.count - 1); index < last; index++) {
            final FreeTypeFont font = this.fonts[this.parts[index]];
            ascent = Math.max(ascent, font.getAscent());
            below = Math.max(below, font.getHeight() - font.getAscent());
        }
        this.lineStarts[this.lineCount] = start;
        this.lineEnds[this.lineCount] = end;
        this.lineWidths[this.lineCount] = lineWidth;
        this.baselines[this.lineCount] = this.height + ascent;
        this.lineCount++;
        this.height += ascent + below;
        this.width = Math.max(this.width, (lineWidth + 63) >> 6);
    }

    /** Breaks the text into lines. A wrap of 0 only breaks at line feeds. */
    private void layout(final int wrap) {
        this.glyphs = new int[this.count];
        this.pens = new int[this.count];
        this.lineStarts = new int[this.count + 1];
        this.lineEnds = new int[this.count + 1];
        this.lineWidths = new int[this.count + 1];
        this.baselines = new int[this.count + 1];
        this.lineCount = 0;
        this.width = 0;
        this.height = 0;

        final int limit = wrap > 0 ? wrap * 64 : Integer.MAX_VALUE;
        int start = 0;
        int pen = 0;
        int previous = 0;
        // The last space of the line and the width up to it.
        int space = -1;
        int spaceWidth = 0;
        int index = 0;
        while (index < this.count) {
            final int codePoint = this.codePoints[index];
            if (codePoint == '\n') {
                this.addLine(start, index, index + 1, pen);
                index++;
                start = index;
                pen = 0;
                previous = 0;
                space = -1;
            } else {
                final int part = this.parts[index];
                final FreeTypeFont font = this.fonts[part];
                final int glyphIndex = font.getGlyphIndex(codePoint);
                int position = pen;
                if (index > start && this.parts[index - 1] == part) {
                    position += font.getKerning64(previous, glyphIndex);
                }
                final int next = position + font.getAdvance64(glyphIndex) + this.styles[part].spacing * 64;
                if (codePoint == ' ') {
                    space = index;
                    spaceWidth = pen;
                }
                if (next > limit && codePoint != ' ' && index > start) {
                    if (space >= 0) {
                        this.addLine(start, space, space + 1, spaceWidth);
                        index = space + 1;
                    } else {
                        // The word is longer than a line.
                        this.addLine(start, index, index, pen);
                    }
                    start = index;
                    pen = 0;
                    previous = 0;
                    space = -1;
                } else {
                    this.glyphs[index] = glyphIndex;
                    this.pens[index] = position;
                    pen = next;
                    previous = glyphIndex;
                    index++;
                }
            }
        }
        if (this.count > 0) {
            this.addLine(start, this.count, this.count, pen);
        }
    }

    /**
     * @param wrap width of a line in pixels, 0 for no wrapping
     * @param align one of the ALIGN values
     */
    public FreeTypeImage draw(final int wrap, final int align) {
        this.layout(wrap);
        int margin = 1;
        for (int part = 0; part < this.partCount; part++) {
            final FreeTypeTextStyle style = this.styles[part];
            int partMargin = style.outlineWidth + 1;
            if (style.shadow) {
                partMargin += Math.max(Math.abs(style.shadowX), Math.abs(style.shadowY));
            }
            // Slanted and accented glyphs can be larger than their box.
            margin = Math.max(margin, partMargin + style.size / 8);
        }
        final int boxWidth = Math.min(Math.max(1, wrap > 0 ? wrap : this.width), FreeTypeText.MAX_SIZE);
        final int boxHeight = Math.min(Math.max(1, this.height), FreeTypeText.MAX_SIZE);
        final FreeTypeImage image =
            new FreeTypeImage(boxWidth + margin * 2, boxHeight + margin * 2, margin, this.lineCount);

        for (int layer = 0; layer < 3; layer++) {
            for (int line = 0; line < this.lineCount; line++) {
                int start = margin * 64;
                if (align == FreeTypeText.ALIGN_CENTER) {
                    start += (boxWidth * 64 - this.lineWidths[line]) / 2;
                } else if (align == FreeTypeText.ALIGN_RIGHT) {
                    start += boxWidth * 64 - this.lineWidths[line];
                }
                for (int index = this.lineStarts[line]; index < this.lineEnds[line]; index++) {
                    this.drawGlyph(image, layer, index, start + this.pens[index], margin + this.baselines[line]);
                }
            }
        }
        return image;
    }

    private void drawGlyph(final FreeTypeImage image, final int layer, final int index, final int pen64,
        final int baseline) {
        final int part = this.parts[index];
        final FreeTypeTextStyle style = this.styles[part];
        final FreeTypeFont font = this.fonts[part];
        final int pixel = FreeTypeFont.getPixel(pen64);
        final int subpixel = FreeTypeFont.getSubpixel(pen64);
        final int glyphIndex = this.glyphs[index];
        if (layer == 2) {
            image.blend(font.getGlyph(glyphIndex, subpixel), pixel, baseline, style.color);
        } else if (layer == 0 && style.shadow || layer == 1 && style.outlineWidth > 0) {
            FreeTypeGlyph glyph = font.getGlyph(glyphIndex, subpixel);
            if (style.outlineWidth > 0) {
                glyph = font.getOutlineGlyph(glyphIndex, subpixel, style.outlineWidth * 64);
            }
            if (layer == 0) {
                image.blend(glyph, pixel + style.shadowX, baseline + style.shadowY, style.shadowColor);
            } else {
                image.blend(glyph, pixel, baseline, style.outlineColor);
            }
        }
    }
}
