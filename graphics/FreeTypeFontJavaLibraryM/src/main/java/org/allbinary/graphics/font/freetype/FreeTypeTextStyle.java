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

/** Look of a part of a text. Colors are 0xRRGGBB. */
public class FreeTypeTextStyle {

    public String family;
    public int style;
    public int size;
    public int color;

    public int outlineColor;
    /** Width in pixels, 0 for no outline. */
    public int outlineWidth;

    public boolean shadow;
    public int shadowColor;
    public int shadowX;
    public int shadowY;

    /** Additional pixels between the characters. */
    public int spacing;

    public FreeTypeTextStyle(final String family, final int style, final int size, final int color) {
        this.family = family;
        this.style = style;
        this.size = size;
        this.color = color;
    }

    public FreeTypeTextStyle copy() {
        final FreeTypeTextStyle copy = new FreeTypeTextStyle(this.family, this.style, this.size, this.color);
        copy.outlineColor = this.outlineColor;
        copy.outlineWidth = this.outlineWidth;
        copy.shadow = this.shadow;
        copy.shadowColor = this.shadowColor;
        copy.shadowX = this.shadowX;
        copy.shadowY = this.shadowY;
        copy.spacing = this.spacing;
        return copy;
    }
}
