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

/** An antialiased glyph. The position is relative to the pen on the baseline. */
public class FreeTypeGlyph {

    public final int left;
    /** Distance from the baseline up to the first row. */
    public final int top;
    public final int width;
    public final int height;
    /** One byte of coverage for each pixel. */
    public final byte[] coverage;

    /** Place in a texture atlas. It is only valid for the atlas version. */
    public int atlasX;
    public int atlasY;
    public int atlasVersion;

    public FreeTypeGlyph(final int left, final int top, final int width, final int height, final byte[] coverage) {
        this.left = left;
        this.top = top;
        this.width = width;
        this.height = height;
        this.coverage = coverage;
    }
}
