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
 * Holds the object of the platform; until there is one it is the null object.
 */
public class ModernGLFactory
{
    private static final ModernGLFactory instance = new ModernGLFactory();

    /**
     * @return the instance
     */
    public static ModernGLFactory getInstance()
    {
        return ModernGLFactory.instance;
    }

    private ModernGL modernGL = ModernGL.NULL_OBJECT;

    private ModernGLFactory()
    {
    }

    public ModernGL get()
    {
        return this.modernGL;
    }

    public void set(final ModernGL modernGL)
    {
        this.modernGL = modernGL;
    }
}
