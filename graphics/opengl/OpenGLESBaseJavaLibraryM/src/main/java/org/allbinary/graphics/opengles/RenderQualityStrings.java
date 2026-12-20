package org.allbinary.graphics.opengles;

public final class RenderQualityStrings {
    private static final RenderQualityStrings INSTANCE = new RenderQualityStrings();

    private RenderQualityStrings() { }

    public static RenderQualityStrings getInstance() {
        return RenderQualityStrings.INSTANCE;
    }

    public final String JOGL = "JOGL";
    public final String DETAIL = "detail";
    public final String CAMERA_BACK = "cameraBack";
    public final String CAR_GLOW = "carGlow";
    public final String SAMPLER = "myTexture";
    public final String LIGHT_POSITION = "lightPos";
    public final String LIGHT_COLOR = "lightColor";
    public final String CAMERA_POSITION = "cameraPos";
    public final String DIMENSION_SEPARATOR = "x";
    public final String BEGIN_METHOD = "begin";
    public final String LINKED_PROGRAM = " linked=true program=";
    public final String SHADER_LABEL = " shader=";
    public final String CREATE_METHOD = "create";
    public final String LINK_FAILURE = "Failed to link ";
    public final String ES3_REQUIRED = "Expected an ES 3 context, got major version ";
    public final String LEGACY_CACHED = " quality=Legacy cached=true";
    public final String AUTOMATIC_METHOD = "automatic";
}
