package com.university.knowledge.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PdfTextExtractorServiceTest {

    private final PdfTextExtractorService extractor =
            new PdfTextExtractorService();

    @Test
    void rejectsEmptyFile() throws Exception {
        Path file = Files.createTempFile("empty-", ".pdf");

        try {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> extractor.extractText(file)
            );
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void rejectsNonPdfContent() throws Exception {
        Path file = Files.createTempFile("invalid-", ".pdf");

        try {
            Files.writeString(file, "This is not a PDF");

            assertThrows(
                    IllegalArgumentException.class,
                    () -> extractor.extractText(file)
            );
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void extractsTextFromValidPdf() throws Exception {
        Path file = Files.createTempFile("valid-", ".pdf");

        try {
            try (PDDocument document = new PDDocument()) {
                PDPage page = new PDPage();
                document.addPage(page);

                try (PDPageContentStream content =
                             new PDPageContentStream(document, page)) {
                    content.beginText();
                    content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                    content.newLineAtOffset(50, 700);
                    content.showText("CampusQuery PDF validation test");
                    content.endText();
                }

                document.save(file.toFile());
            }

            String extracted = extractor.extractText(file);

            assertTrue(extracted.contains("CampusQuery PDF validation test"));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void rejectsPdfWithNoPages() throws Exception {
        Path file = Files.createTempFile("no-pages-", ".pdf");

        try {
            try (PDDocument document = new PDDocument()) {
                document.save(file.toFile());
            }

            assertThrows(
                    IllegalArgumentException.class,
                    () -> extractor.extractText(file)
            );
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
