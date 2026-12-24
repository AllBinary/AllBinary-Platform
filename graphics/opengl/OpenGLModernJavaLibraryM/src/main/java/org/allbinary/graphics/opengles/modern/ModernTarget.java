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
package org.allbinary.graphics.opengles.modern;

/**
 * A framebuffer to draw into. The texture names are 0 when the target has render buffers or no such part.
 */
public class ModernTarget
{
    public static final ModernTarget NULL_OBJECT = new ModernTarget(0, 0, 0, 0, 0, 0);

    public final int framebuffer;
    public final int width;
    public final int height;
    public final int colorTexture;
    public final int depthTexture;
    public final int samples;
    //Render buffers for color and depth, 0 when there are textures
    public final int[] renderbufferArray = new int[2];

    public ModernTarget(final int framebuffer, final int width, final int height, final int colorTexture, final int depthTexture, final int samples)
    {
        this.framebuffer = framebuffer;
        this.width = width;
        this.height = height;
        this.colorTexture = colorTexture;
        this.depthTexture = depthTexture;
        this.samples = samples;
    }

    public boolean isSize(final int width, final int height)
    {
        return this.framebuffer != 0 && this.width == width && this.height == height;
    }
}
