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
package org.allbinary.graphics.font.freetype;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Hashtable;

import org.freetype.FTFace;

/**
 * Fonts from TrueType and OpenType files. Register the font files of the game
 * at startup. The first one is the default font.
 */
public class FreeTypeFontFactory {
    private final Object lockObject = new Object();

    private static final FreeTypeFontFactory instance = new FreeTypeFontFactory();

    public static FreeTypeFontFactory getInstance() {
        return FreeTypeFontFactory.instance;
    }

    private static final int MAX_CACHED_FONTS = 64;
    private static final int STYLE_MASK = FreeTypeFont.STYLE_BOLD | FreeTypeFont.STYLE_ITALIC;

    private final Hashtable<String, FTFace> faces = new Hashtable<String, FTFace>();
    private final Hashtable<String, FreeTypeFont> fonts = new Hashtable<String, FreeTypeFont>();
    /** Fonts of the default name by size and style. */
    private final Hashtable<Integer, FreeTypeFont> defaultFonts = new Hashtable<Integer, FreeTypeFont>();
    private String defaultName = "";
    private int sizePercent = 100;

    private FreeTypeFontFactory() {
    }

    private void clear() {
        this.fonts.clear();
        this.defaultFonts.clear();
    }

    private static String key(final String name, final int style) {
        return new StringBuffer().append(style).append(name.toLowerCase()).toString();
    }

    /**
     * @param name family name to find the font with
     * @param style FreeTypeFont.STYLE_PLAIN or the styles that the file already has. Other styles are made from it.
     * @param data the font file
     */
    public void register(final String name, final int style, final byte[] data) throws Exception {
        synchronized (this.lockObject) {
        this.faces.put(FreeTypeFontFactory.key(name, style & FreeTypeFontFactory.STYLE_MASK), new FTFace(data));
        this.clear();
        if (this.defaultName.length() == 0) {
            this.defaultName = name;
        }
        }
    }

    /** Registers a font file and closes the stream. */
    public void register(final String name, final int style, final InputStream inputStream) throws Exception {
        try {
            final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            final byte[] buffer = new byte[16384];
            int count = inputStream.read(buffer);
            while (count >= 0) {
                outputStream.write(buffer, 0, count);
                count = inputStream.read(buffer);
            }
            this.register(name, style, outputStream.toByteArray());
        } finally {
            inputStream.close();
        }
    }

    public boolean isAvailable() {
        synchronized (this.lockObject) {
        return this.faces.size() > 0;
        }
    }

    public boolean isRegistered(final String name) {
        synchronized (this.lockObject) {
        return this.findStyle(name, FreeTypeFont.STYLE_PLAIN) >= 0;
        }
    }

    public void setDefaultName(final String name) {
        synchronized (this.lockObject) {
        this.defaultName = name;
        this.clear();
        }
    }

    /** Percent to change the size of all fonts by. Font sizes are the em size in pixels at 100. */
    public void setSizePercent(final int sizePercent) {
        synchronized (this.lockObject) {
        this.sizePercent = sizePercent;
        this.clear();
        }
    }

    /** Style of the file to make the style from, -1 when the name is not registered. */
    private int findStyle(final String name, final int style) {
        final int[] order = {
            style, style & FreeTypeFont.STYLE_BOLD, style & FreeTypeFont.STYLE_ITALIC, FreeTypeFont.STYLE_PLAIN,
            FreeTypeFont.STYLE_BOLD, FreeTypeFont.STYLE_ITALIC, FreeTypeFontFactory.STYLE_MASK
        };
        for (int index = 0; index < order.length; index++) {
            if (this.faces.containsKey(FreeTypeFontFactory.key(name, order[index]))) {
                return order[index];
            }
        }
        return -1;
    }

    /** The default font is used for names that are not registered. */
    public FreeTypeFont getFont(final String name, final int style, final int size) {
        synchronized (this.lockObject) {
        final int fontStyle = style & FreeTypeFontFactory.STYLE_MASK;
        final String fontKey = new StringBuffer().append(size).append(' ')
            .append(FreeTypeFontFactory.key(name, fontStyle)).toString();
        if (this.fonts.containsKey(fontKey)) {
            return this.fonts.get(fontKey);
        }

        String fileName = name;
        int fileStyle = this.findStyle(name, fontStyle);
        if (fileStyle < 0) {
            fileName = this.defaultName;
            fileStyle = this.findStyle(fileName, fontStyle);
        }
        if (fileStyle < 0) {
            throw new RuntimeException("Register a font before using FreeType text");
        }
        final FTFace face = this.faces.get(FreeTypeFontFactory.key(fileName, fileStyle));
        final int pixels = Math.max(1, (size * this.sizePercent + 50) / 100);
        final FreeTypeFont font = new FreeTypeFont(face, pixels, fontStyle);
        if (this.fonts.size() >= FreeTypeFontFactory.MAX_CACHED_FONTS) {
            this.clear();
        }
        this.fonts.put(fontKey, font);
        return font;
        }
    }

    public FreeTypeFont getFont(final int style, final int size) {
        synchronized (this.lockObject) {
        final Integer key = Integer.valueOf(size * 4 + (style & FreeTypeFontFactory.STYLE_MASK));
        if (this.defaultFonts.containsKey(key)) {
            return this.defaultFonts.get(key);
        }
        final FreeTypeFont font = this.getFont(this.defaultName, style, size);
        this.defaultFonts.put(key, font);
        return font;
        }
    }
}
