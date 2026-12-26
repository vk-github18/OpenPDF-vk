/*
 * Copyright 2026 Volker Kunert.
 *
 * The contents of this file are subject to the Mozilla Public License Version 1.1
 * (the "License"); you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.mozilla.org/MPL/
 *
 * Software distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License
 * for the specific language governing rights and limitations under the License.
 *
 *
 * Contributor(s): all the names of the contributors are added in the source code
 * where applicable.
 *
 * Alternatively, the contents of this file may be used under the terms of the
 * LGPL license (the "GNU LIBRARY GENERAL PUBLIC LICENSE"), in which case the
 * provisions of LGPL are applicable instead of those above.  If you wish to
 * allow use of your version of this file only under the terms of the LGPL
 * License and not to allow others to use your version of this file under
 * the MPL, indicate your decision by deleting the provisions above and
 * replace them with the notice and other provisions required by the LGPL.
 * If you do not delete the provisions above, a recipient may use your version
 * of this file under either the MPL or the GNU LIBRARY GENERAL PUBLIC LICENSE.
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the MPL as stated above or under the terms of the GNU
 * Library General Public License as published by the Free Software Foundation;
 * either version 2 of the License, or any later version.
 *
 * This library is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU Library general Public License for more
 * details.
 *
 * If you didn't download this code from the following link, you should check if
 * you aren't using an obsolete version:
 * https://github.com/LibrePDF/OpenPDF
 */

package org.openpdf.test.glyphlayout;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.TextRenderingOptions;
import org.openpdf.text.pdf.GlyphLayoutFontManager;
import org.openpdf.text.pdf.GlyphLayoutFontManager.FontLoadException;
import org.openpdf.text.pdf.GlyphLayoutManager;
import org.openpdf.text.pdf.PdfWriter;

/**
 * Test of Order of calls
 *
 * @author Volker Kunert
 */
class GlyphLayoutTestCallOrder {

    /**
     *
     * @throws IOException
     */
    @Test
    void testOrderCorrect() throws IOException, FontLoadException {
        GlyphLayoutManager glyphLayoutManager = new GlyphLayoutManager();

        String fontDir = "org/openpdf/examples/fonts/";
        org.openpdf.text.Font sansFont = glyphLayoutManager.loadFont(fontDir + "noto/NotoSans-Regular.ttf", 12);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (Document document = new Document().setGlyphLayoutManager(glyphLayoutManager)) {
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            document.open();
            document.add(new Chunk("Test order of calls", sansFont));
        }
    }
    /**
     * Test that an exception is thrown, when document.setGlyphLayoutManager is
     * called after PdfWriter.getInstance
     */
    @Test
    void testOrderGetInstanceBeforeSetGlyphLayoutManager() throws FontLoadException {
        GlyphLayoutManager glyphLayoutManager = new GlyphLayoutManager();

        String fontDir = "org/openpdf/examples/fonts/";
        org.openpdf.text.Font sansFont = glyphLayoutManager.loadFont(fontDir + "noto/NotoSans-Regular.ttf", 12);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        IllegalStateException exception =
                Assertions.assertThrows(IllegalStateException.class, () -> {
                    try (Document document = new Document().setGlyphLayoutManager(glyphLayoutManager)) {
                        PdfWriter writer = PdfWriter.getInstance(document, baos);
                        document.setGlyphLayoutManager(glyphLayoutManager);
                        document.open();
                        document.add(new Chunk("Test order of calls", sansFont));
                    }
                });
    }

    /**
     * Test that an exception is thrown, when document.setTextRenderingOptions is
     * called after PdfWriter.getInstance
     */
    @Test
    void testOrderGetInstanceBeforeSetTextRenderingOptionsOK() {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        Assertions.assertDoesNotThrow(() -> {
                    try (Document document = new Document()) {
                        document.setTextRenderingOptions(new TextRenderingOptions());
                        PdfWriter writer = PdfWriter.getInstance(document, baos);
                        document.open();
                        document.add(new Chunk("Test order of calls"));
                    }
                });
    }
    /**
     * Test that an exception is thrown, when document.setTextRenderingOptions is
     * called after PdfWriter.getInstance
     */
    @Test
    void testOrderGetInstanceBeforeSetTextRenderingOptionsWrong() {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        IllegalStateException exception =
                Assertions.assertThrows(IllegalStateException.class, () -> {
                    try (Document document = new Document()) {
                        PdfWriter writer = PdfWriter.getInstance(document, baos);
                        document.setTextRenderingOptions(new TextRenderingOptions());
                        document.open();
                        document.add(new Chunk("Test order of calls"));
                    }
                });
    }
}
