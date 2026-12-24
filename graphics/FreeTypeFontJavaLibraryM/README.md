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

OpenGL programs without other font files can use Russo One (SIL Open Font License 1.1, free for commercial use):
add OpenGLESFreeTypeJavaLibrary to the pom, the font to the resources and call

    final OpenGLESFreeTypeResourceFont resourceFont = OpenGLESFreeTypeResourceFont.getInstance();
    resourceFont.install("Russo One", "/russo_one_regular_ttf");

Do not copy font files with Maven filtering, since that damages them.

Programs without FreeType draw the same font file with the text drawing of their platform. The legacy games do this:

| Program | Module | Call |
| --- | --- | --- |
| Swing | GameFontSwingJavaLibrary | SwingResourceFont.install |
| SWT, Avian | GameFontSwtJavaLibrary | SwtResourceFont.install |
| Android, with or without OpenGL | GameFontAndroidJavaLibrary | AndroidResourceFont.install, the font is an asset |
| PlayN War | none | FontAsStringUtil or PlaynHtmlFont.setFaceName, the page loads it from its fonts folder |

Each legacy game has its own font in its Resources/fonts folder, with the license next to it. All are free for
commercial use. The font is copied like the images, sounds and shaders:

| Build | Copied by | To |
| --- | --- | --- |
| Swing, SWT, Avian | copy-fonts of the project that writes the application | src/main/resources of the application |
| Android | copy-fonts of the project that writes the application | src/main/assets of the application |
| War | webResources of the War project or its parent | fonts folder of the War |

LegacyGameFreeTypeInstaller, LegacyGameAndroidFontInstaller and LegacyGameWebFontInstaller of LLMToolsJavaLibraryM
add the font code to a game, LegacyGameFontResourceInstaller the copying. LegacyGameFontSelector changes the font.

| Game | Font | License |
| --- | --- | --- |
| Santas World War, Evil Kitty 3D | Mountains of Christmas | Apache 2.0 |
| ZeptoRacer, ZeptoRacer 3D | Racing Sans One | OFL 1.1 |
| ZeptoTanks | Black Ops One | OFL 1.1 |
| Tank Massacre 3D | Saira Stencil One | OFL 1.1 |
| Zepto Wars | Quantico | OFL 1.1 |
| MiniSpaceWars Minimal and Sprites | Wallpoet | OFL 1.1 |
| Space War | Aldrich | OFL 1.1 |
| Neon Puck 3D | Audiowide | OFL 1.1 |
| Government Stimulus | Bangers | OFL 1.1 |
| Do Not Lose Your Balls | Titan One | OFL 1.1 |
| Zepto Towers | Russo One | OFL 1.1 |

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
