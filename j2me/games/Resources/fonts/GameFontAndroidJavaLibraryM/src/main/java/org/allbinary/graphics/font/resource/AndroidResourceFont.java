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
package org.allbinary.graphics.font.resource;

import java.io.InputStream;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Typeface;

import org.allbinary.graphics.font.freetype.FreeTypeFont;
import org.allbinary.graphics.font.freetype.FreeTypeFontFactory;
import org.allbinary.graphics.opengles.freetype.OpenGLESFreeType;
import org.allbinary.graphics.opengles.freetype.OpenGLESStringsFromFreeType;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.string.CommonStrings;
import org.microemu.android.device.AndroidFontToPaintMapping;

/** Draws the text of an Android program with a font file from the assets of the program, with and without OpenGL. */
public class AndroidResourceFont {

    private static final AndroidResourceFont instance = new AndroidResourceFont();

    public static AndroidResourceFont getInstance() {
        return AndroidResourceFont.instance;
    }

    /** TrueTypeFontUtil draws the default font, which has a size of 12, with 18 pixels. */
    private static final int OPENGL_SIZE_PERCENT = 150;

    protected final LogUtil logUtil = LogUtil.getInstance();

    private final String INSTALL = "install";

    private AndroidResourceFont() {
    }

    /**
     * Call this in initViewIds of the activity, before the views are created and before any text is measured.
     * The program keeps the font of the platform when the file can not be used.
     */
    public void install(final Context context, final String name, final String asset) {
        try {
            final AssetManager assetManager = context.getAssets();
            AndroidFontToPaintMapping.instance.setTypeface(Typeface.createFromAsset(assetManager, asset));

            final InputStream inputStream = assetManager.open(asset);
            try {
                FreeTypeFontFactory.getInstance().register(name, FreeTypeFont.STYLE_PLAIN, inputStream);
            } finally {
                inputStream.close();
            }
            OpenGLESStringsFromFreeType.setSizePercent(AndroidResourceFont.OPENGL_SIZE_PERCENT);
            OpenGLESFreeType.install();
        } catch (Exception e) {
            this.logUtil.put(CommonStrings.getInstance().EXCEPTION, this, this.INSTALL, e);
        }
    }
}
