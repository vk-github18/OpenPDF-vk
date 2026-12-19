
/*
 * This code is part of the 'OpenPDF Tutorial'.
 * You can find the complete tutorial at the following address:
 * https://github.com/LibrePDF/OpenPDF/wiki/Tutorial
 *
 * This code is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 *
 * Volker Kunert 2026
 */
package org.openpdf.test.glyphlayout;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.GlyphLayoutFontManager;
import org.openpdf.text.pdf.GlyphLayoutFontManager.FontLoadException;

/**
 * Test of caching.
 * Without caching every creation of an awt.Font object creates a temporary file,
 * temp space is filling up for long-running programs.
 * <p>
 * With caching, only one awt.Font is created for a font and the font attributes,
 * only few temp files are needed.
 *
 * @author Volker Kunert
 */
class GlyphLayoutAwtFontCacheTest
{
    /**
     * The test checks, that loading the same font results in the same font object,
     * and Font.createFont is called only once.
     *
     * @throws IOException
     * @throws FontFormatException
     */
    @Test
    void testCachingSameFont() throws IOException, FontFormatException, FontLoadException {
        final int n = 2;
        Font[] awtFonts = new Font[n];
        for (int i=0; i<n; i++)
        {
            GlyphLayoutFontManager fontManager = new GlyphLayoutFontManager();
            String fontDir = "/org/openpdf/examples/fonts/noto/";
            String fontName = "NotoSerif-Regular.ttf";
            String fontPath = fontDir + fontName;
            float fontSize = 12.0f;

            try (InputStream fontStream = GlyphLayoutAwtFontCacheTest.class.getResourceAsStream(fontPath))
            {
                org.openpdf.text.Font font = fontManager.loadFont(fontName, fontStream, fontSize);
                awtFonts[i] = fontManager.getCachedAwtFont(font.getBaseFont());
            }
        }
        assertSame(awtFonts[0], awtFonts[1], "Equal fonts are not identical, cache is not working");
    }

    /**
     * The test checks, that loading the same font results in the same font object,
     * and Font.createFont is called only once.
     *
     * @throws IOException
     * @throws FontFormatException
     */
    @Test
    void testCachingDifferentFont() throws IOException, FontFormatException, FontLoadException {
        String fontDir = "/org/openpdf/examples/fonts/noto/";
        float fontSize = 12.0f;

        final int n = 4;
        String[] fontPaths = new String[] {
                         fontDir + "NotoSansArabic-Regular.ttf",
                         fontDir + "NotoSerif-Regular.ttf"};

        Font[] awtFonts = new Font[n];
        for (int i=0; i<n; i++) {
            GlyphLayoutFontManager fontManager = new GlyphLayoutFontManager();
            try (InputStream fontStream = GlyphLayoutAwtFontCacheTest.class.getResourceAsStream(fontPaths[i % 2]))
            {
                org.openpdf.text.Font font = fontManager.loadFont(fontPaths[i % 2], fontStream, fontSize);
                awtFonts[i] = fontManager.getCachedAwtFont(font.getBaseFont());
            }
        }
        assertNotSame(awtFonts[0], awtFonts[1], "Different fonts are identical, cache is not working");
        assertSame(awtFonts[0], awtFonts[2], "Equal fonts (0,2) are not identical, cache is not working");
        assertSame(awtFonts[1], awtFonts[3], "Equal fonts (1,3) are not identical, cache is not working");
    }

    /**
     * The test checks, that loading the same font with tha same options results in the same font object,
     * and Font.createFont is called only once. Different Options result in different font objects
     *
     * @throws IOException
     * @throws FontFormatException
     */
    @Test
    void testCachingDifferentOptions() throws IOException, FontFormatException, FontLoadException {
        String fontDir = "/org/openpdf/examples/fonts/noto/";
        String fontName = "NotoSerif-Regular.ttf";
        String fontPath = fontDir + fontName;
        float fontSize = 12.0f;

        GlyphLayoutFontManager.FontOptions[] fontOptions = new GlyphLayoutFontManager.FontOptions[]
            {
                new GlyphLayoutFontManager.FontOptions(),
                new GlyphLayoutFontManager.FontOptions(),
                new GlyphLayoutFontManager.FontOptions().setLigaturesOn(),
                new GlyphLayoutFontManager.FontOptions().setLigaturesOn(),
                new GlyphLayoutFontManager.FontOptions().setKerningOn(),
                new GlyphLayoutFontManager.FontOptions().setKerningOn(),
                new GlyphLayoutFontManager.FontOptions().setLigaturesOn().setKerningOn(),
                new GlyphLayoutFontManager.FontOptions().setLigaturesOn().setKerningOn()
            };
        int n = fontOptions.length;

        Font[] awtFonts = new Font[fontOptions.length];
        for (int i=0; i<n; i++)
        {
            GlyphLayoutFontManager fontManager = new GlyphLayoutFontManager();

            try (InputStream fontStream = GlyphLayoutAwtFontCacheTest.class.getResourceAsStream(fontPath))
            {
                org.openpdf.text.Font font = fontManager.loadFont(fontName, fontStream, fontSize, fontOptions[i]);
                awtFonts[i] = fontManager.getCachedAwtFont(font.getBaseFont());
            }
            if (i > 0 )
            {
                if (i % 2 == 1)
                {
                    assertSame(awtFonts[i-1], awtFonts[i], "Equal fonts are not identical, cache is not working");
                }
                else
                {
                    assertNotSame(awtFonts[i-1], awtFonts[i], "Different fonts are identical, cache is not working");
                }
            }
        }
    }
}
