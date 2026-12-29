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

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import org.allbinary.data.resource.ResourceUtil;
import org.allbinary.graphics.font.MyFontProcessor;
import org.allbinary.logic.communication.log.LogUtil;
import org.allbinary.string.CommonStrings;
import org.eclipse.swt.widgets.Display;
import org.microemu.app.ui.swt.SwtDeviceComponent;
import org.microemu.device.DeviceFactory;
import org.microemu.device.swt.SwtFontManager;

/** Draws the text of an SWT program without OpenGL with a font file from the resources of the program. */
public class SwtResourceFont {

    private static final SwtResourceFont instance = new SwtResourceFont();

    public static SwtResourceFont getInstance() {
        return SwtResourceFont.instance;
    }

    protected final LogUtil logUtil = LogUtil.getInstance();

    private final String INSTALL = "install";

    private SwtResourceFont() {
    }

    /**
     * Call this after ResourceUtil has its class loader and before any text is measured.
     * The program keeps the font of the platform when the file can not be used.
     */
    public void install(final String name, final String resource) {
        try {
            final String path = this.getFile(resource).getPath();
            final boolean[] loaded = {false};
            SwtDeviceComponent.syncExec(new Runnable() {
                public void run() {
                    loaded[0] = Display.getCurrent().loadFont(path);
                }
            });
            if (!loaded[0]) {
                throw new Exception(path);
            }
            SwtFontManager.setFaceName(name);
            MyFontProcessor.getInstance().setFontLoaded(true);
            ((SwtFontManager) DeviceFactory.getDevice().getFontManager()).init();
        } catch (Exception e) {
            this.logUtil.put(CommonStrings.getInstance().EXCEPTION, this, this.INSTALL, e);
        }
    }

    /** SWT only loads fonts from files. The same file is used each time, since it is in use until the program ends. */
    private File getFile(final String resource) throws Exception {
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final InputStream inputStream = ResourceUtil.getInstance().getResourceAsStream(resource);
        try {
            final byte[] buffer = new byte[8192];
            int size = inputStream.read(buffer);
            while (size > 0) {
                outputStream.write(buffer, 0, size);
                size = inputStream.read(buffer);
            }
        } finally {
            inputStream.close();
        }
        final byte[] fontAsBytes = outputStream.toByteArray();
        final File file = new File(System.getProperty("java.io.tmpdir"), "allbinary_" + resource.substring(1) + ".ttf");
        if (file.length() != fontAsBytes.length) {
            final FileOutputStream fileOutputStream = new FileOutputStream(file);
            try {
                fileOutputStream.write(fontAsBytes);
            } finally {
                fileOutputStream.close();
            }
        }
        return file;
    }
}
