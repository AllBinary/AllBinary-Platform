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

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/**
 * The part of OpenGL 3.3 and OpenGL ES 3.0 that a renderer with shaders and instancing needs. This class is the null object for platforms
 * and contexts without it: nothing is available and nothing happens. A platform extends it and puts its object into ModernGLFactory.
 * 
 * Only call the methods while the context is current.
 */
public class ModernGL
{
    public static final ModernGL NULL_OBJECT = new ModernGL();

    //What the color part of a target holds
    public static final int NO_COLOR = 0;
    public static final int RGBA8 = 1;
    public static final int RGB10 = 2;

    protected ModernGL()
    {
    }

    /**
     * Whether the context has everything that is in this class.
     */
    public boolean isAvailable()
    {
        return false;
    }

    /**
     * The first lines of every shader: version and precision.
     */
    public String getShaderHeader(final boolean fragment)
    {
        return "";
    }

    /**
     * The attributes get the locations 0, 1, 2...
     * @return 0 and a log entry when a shader has an error
     */
    public int createProgram(final String vertexShader, final String fragmentShader, final String[] attributeArray)
    {
        return 0;
    }

    /**
     * A hint that createProgram comes later with the same texts. A browser compiles in the background until then; others need not do anything.
     */
    public void startProgram(final String vertexShader, final String fragmentShader, final String[] attributeArray)
    {
    }

    /**
     * @return false while a program of startProgram is not compiled yet, so that createProgram would have to wait
     */
    public boolean isProgramReady(final String vertexShader, final String fragmentShader)
    {
        return true;
    }

    public void deleteProgram(final int program)
    {
    }

    public void useProgram(final int program)
    {
    }

    public int getUniform(final int program, final String name)
    {
        return -1;
    }

    public void setInt(final int location, final int value)
    {
    }

    public void setFloat(final int location, final float value)
    {
    }

    public void setVector(final int location, final float x, final float y)
    {
    }

    public void setVector(final int location, final float x, final float y, final float z)
    {
    }

    public void setVector(final int location, final float x, final float y, final float z, final float w)
    {
    }

    public void setMatrix(final int location, final float[] matrixArray)
    {
    }

    public int createVertexArray()
    {
        return 0;
    }

    public void bindVertexArray(final int vertexArray)
    {
    }

    public void deleteVertexArray(final int vertexArray)
    {
    }

    public int createBuffer()
    {
        return 0;
    }

    public void deleteBuffer(final int buffer)
    {
    }

    /**
     * Makes it the array buffer and fills it from the position of the data on.
     * @param dynamic the content changes every frame
     */
    public void loadArrayBuffer(final int buffer, final FloatBuffer data, final int floats, final boolean dynamic)
    {
    }

    /**
     * Part of the bound vertex array
     */
    public void loadIndexBuffer(final int buffer, final IntBuffer data, final int indices)
    {
    }

    /**
     * Reads floats of the current array buffer.
     * @param divisor 0 one per vertex, 1 one per instance
     */
    public void setAttribute(final int index, final int size, final int strideBytes, final int offsetBytes, final int divisor)
    {
    }

    public void bindArrayBuffer(final int buffer)
    {
    }

    public void drawInstanced(final int indices, final int instances)
    {
    }

    /**
     * One triangle over the whole viewport; the vertex shader makes the corners from gl_VertexID.
     */
    public void drawScreen()
    {
    }

    /**
     * Decodes a png or jpg file.
     * @param linear the values are no colors
     */
    public int createTexture(final InputStream inputStream, final boolean repeat, final boolean linear) throws Exception
    {
        return 0;
    }

    /**
     * @param data red, green, blue and alpha, upper row first
     */
    public int createTexture(final int width, final int height, final ByteBuffer data, final boolean repeat, final boolean linear)
    {
        return 0;
    }

    public void deleteTexture(final int texture)
    {
    }

    public void bindTexture(final int unit, final int texture)
    {
    }

    /**
     * Smaller sizes of the color of a target
     */
    public void createMipmap(final int texture)
    {
    }

    /**
     * Square depth texture that a sampler2DShadow reads.
     */
    public ModernTarget createShadowTarget(final int size)
    {
        return ModernTarget.NULL_OBJECT;
    }

    /**
     * @param color NO_COLOR, RGBA8 or RGB10
     * @param samples above 1 the target only has render buffers and must be resolved into another one
     */
    public ModernTarget createTarget(final int width, final int height, final int color, final boolean depth, final int samples)
    {
        return ModernTarget.NULL_OBJECT;
    }

    public void deleteTarget(final ModernTarget target)
    {
    }

    /**
     * Also sets the viewport to all of it
     */
    public void bindTarget(final ModernTarget target)
    {
    }

    public void bindFramebuffer(final int framebuffer, final int x, final int y, final int width, final int height)
    {
    }

    /**
     * Copies color and depth of a target with samples.
     */
    public void resolve(final ModernTarget from, final ModernTarget to)
    {
    }

    public void clear(final boolean color, final boolean depth)
    {
    }

    /**
     * @param always draw without looking at the depth
     */
    public void setDepth(final boolean write, final boolean always)
    {
    }

    public void setCulling(final boolean on)
    {
    }

    public void setPolygonOffset(final float factor, final float units)
    {
    }

    /**
     * The alpha value is the share of samples that a fragment covers.
     */
    public void setAlphaToCoverage(final boolean on)
    {
    }

    /**
     * x, y, width and height
     */
    public void getViewport(final int[] viewportArray)
    {
    }

    public int getFramebuffer()
    {
        return 0;
    }

    /**
     * The graphics mode of the adaptive quality of the platform: 0 legacy, 1 low, 2 medium, 3 high, 4 ultra (FrameQuality)
     */
    public int getQualityLevel()
    {
        return 4;
    }

    /**
     * The adaptive quality measures the frames while a scene is shown that plays by itself.
     */
    public void setDemo(final boolean demo)
    {
    }

    /**
     * Lets the graphics card begin with the commands so far while the program does other things or sleeps
     */
    public void flush()
    {
    }

    /**
     * Remembers what the methods of this class change and starts with: depth test on, blending, scissors and culling off.
     */
    public void saveState()
    {
    }

    /**
     * Everything is as it was at saveState.
     */
    public void restoreState()
    {
    }
}
