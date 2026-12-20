package org.allbinary.graphics.opengles;

/** No demo is active unless the game supplies one. */
public class BaseRenderQualitySource implements RenderQualitySource {
    @Override
    public int scene() {
        return FrameQuality.NONE;
    }

    @Override
    public int targetMs() {
        return 33;
    }
}
