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

import org.allbinary.graphics.opengles.FrameQuality;
import org.allbinary.graphics.opengles.StoredQuality;

/**
 * Quality level of a world with shaders where the renderer of the platform does not measure one itself (Android, browser).
 */
public class ModernQuality extends StoredQuality
{
    private static final ModernQuality[] NONE = new ModernQuality[0];
    //Made by the first scene, the record store needs a running application
    private static ModernQuality[] activeArray = NONE;

    private ModernQuality()
    {
        super(DemoQualitySource.getInstance(), "ModernGL", "ModernQualityV1");
    }

    public static void setDemo(final boolean demo)
    {
        DemoQualitySource.getInstance().setDemo(demo);
        if (activeArray.length == 0)
        {
            activeArray = new ModernQuality[] {new ModernQuality()};
        }
    }

    public static int getLevel()
    {
        return activeArray.length == 0 ? FrameQuality.ULTRA : activeArray[0].qualityLevel();
    }

    /**
     * Once for each frame that shows the world
     *
     * @param milliseconds of a clock that only runs forward
     */
    public static void measure(final long milliseconds)
    {
        if (activeArray.length > 0 && activeArray[0].samplingDemo())
        {
            activeArray[0].measure(milliseconds, true, false);
        }
    }
}
