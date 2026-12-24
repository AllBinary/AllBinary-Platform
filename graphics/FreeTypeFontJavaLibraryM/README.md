# FreeType fonts for the game engine

The option is off until a program turns it on. Without it nothing changes.

| Module | Use |
| --- | --- |
| AllBinary-Platform-Integration/graphics/font/FreeTypeJavaLibraryM | Reads and renders font files |
| working/graphics/FreeTypeFontJavaLibraryM | Fonts by name, style and size, text with wrapping, outlines and shadows |
| work/graphics/opengl/OpenGLESFreeTypeJavaLibraryM | Replaces the font texture of the OpenGL graphics |
| GDGamesP/GDGameFreeTypeJavaLibraryM | BBText and styled labels of GDGames |

## Turn it on

Add the module to the pom of the program and a font file (.ttf or .otf) to its resources. The license of the font
must allow this. Then call this at the start of init() of the MIDlet, after ResourceUtil has its class loader and
before the OpenGL view is created:

    FreeTypeFontFactory.getInstance().register("Arial", FreeTypeFont.STYLE_PLAIN, inputStream);

    // OpenGL programs: all Graphics.drawString calls and the Font measurements
    OpenGLESFreeType.install();

    // GDGames: BBText and styled labels, with or without OpenGL
    GDFreeTypeRichText.install();

- The first registered font is used for all names that are not registered.
- Register the bold and italic files with their styles when there are any. Otherwise they are made from the plain font.
- On Android OpenGL text is drawn with FreeType, but Font.stringWidth still measures the platform font, since
  Android uses an older microemu-midp. Centered or right aligned text should use the anchors of drawString there.
- The size of a javax.microedition.lcdui.Font is the em size in pixels. FreeTypeFontFactory.setSizePercent changes all sizes.

## Text with effects

    final FreeTypeText text = new FreeTypeText();
    text.add("Game over", style);
    final FreeTypeImage image = text.draw(wrapWidth, FreeTypeText.ALIGN_CENTER);
    FreeTypeImagePainter.getInstance().paint(graphics, image, x, y, 255);

Keep the image and draw it again only when the text changes.
