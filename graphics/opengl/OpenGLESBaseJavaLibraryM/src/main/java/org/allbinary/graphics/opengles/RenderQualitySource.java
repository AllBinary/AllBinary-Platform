package org.allbinary.graphics.opengles;

/** Game state and frame budget used by adaptive rendering. */
public interface RenderQualitySource {
    int scene();
    int targetMs();
}
