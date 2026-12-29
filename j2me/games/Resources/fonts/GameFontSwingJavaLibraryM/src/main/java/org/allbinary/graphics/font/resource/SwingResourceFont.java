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

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.InputStream;

import org.allbinary.data.resource.ResourceUtil;
import org.allbinary.graphics.font.MyFontProcessor;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.string.CommonStrings;
import org.microemu.device.DeviceFactory;
import org.microemu.device.j2se.J2SEFontManager;

/** Draws the text of a Swing program with a font file from the resources of the program. */
public class SwingResourceFont {

    private static final SwingResourceFont instance = new SwingResourceFont();

    public static SwingResourceFont getInstance() {
        return SwingResourceFont.instance;
    }

    protected final LogUtil logUtil = LogUtil.getInstance();

    private final String INSTALL = "install";

    private SwingResourceFont() {
    }

    /**
     * Call this after ResourceUtil has its class loader and before any text is measured.
     * The program keeps the font of the platform when the file can not be used.
     */
    public void install(final String name, final String resource) {
        try {
            final InputStream inputStream = ResourceUtil.getInstance().getResourceAsStream(resource);
            final Font font;
            try {
                font = Font.createFont(Font.TRUETYPE_FONT, inputStream);
            } finally {
                inputStream.close();
            }
            //This is false when the font is installed on the computer, then the name finds that font.
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            J2SEFontManager.setFaceName(name);
            MyFontProcessor.getInstance().setFontLoaded(true);
            ((J2SEFontManager) DeviceFactory.getDevice().getFontManager()).init();
        } catch (Exception e) {
            this.logUtil.put(CommonStrings.getInstance().EXCEPTION, this, this.INSTALL, e);
        }
    }
}
