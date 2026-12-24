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

import org.allbinary.graphics.opengles.BaseRenderQualitySource;
import org.allbinary.graphics.opengles.FrameQuality;

/**
 * Tells the adaptive quality whether a scene is shown that plays by itself.
 */
public class DemoQualitySource extends BaseRenderQualitySource
{
    private static final DemoQualitySource instance = new DemoQualitySource();

    /**
     * @return the instance
     */
    public static DemoQualitySource getInstance()
    {
        return DemoQualitySource.instance;
    }

    private boolean demo;

    public void setDemo(final boolean demo)
    {
        this.demo = demo;
    }

    @Override
    public int scene()
    {
        return this.demo ? FrameQuality.DEMO : FrameQuality.NONE;
    }
}
