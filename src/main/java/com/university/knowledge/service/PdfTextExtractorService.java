package com.university.knowledge.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class PdfTextExtractorService {

    private static final int HEADER_CHECK_BYTES = 1024;
    private static final String PDF_SIGNATURE = "%PDF-";

    public String extractText(Path pdfPath) throws IOException {

        if (pdfPath == null || !Files.isRegularFile(pdfPath)
                || Files.size(pdfPath) == 0) {
            throw new IllegalArgumentException("Uploaded PDF is empty");
        }

        validatePdfSignature(pdfPath);

        try (PDDocument document = Loader.loadPDF(pdfPath.toFile())) {

            if (document.getNumberOfPages() == 0) {
                throw new IllegalArgumentException(
                        "PDF contains no pages"
                );
            }

            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);

        } catch (InvalidPasswordException ex) {
            throw new IllegalArgumentException(
                    "Password-protected PDFs are not supported", ex
            );
        }
    }

    private void validatePdfSignature(Path pdfPath) throws IOException {

        byte[] header = new byte[HEADER_CHECK_BYTES];

        try (InputStream input = Files.newInputStream(pdfPath)) {
            int bytesRead = input.read(header);

            if (bytesRead <= 0) {
                throw new IllegalArgumentException(
                        "Uploaded PDF is empty"
                );
            }

            String headerText = new String(
                    header, 0, bytesRead, StandardCharsets.ISO_8859_1
            );

            if (!headerText.contains(PDF_SIGNATURE)) {
                throw new IllegalArgumentException(
                        "Invalid file: uploaded content is not a PDF"
                );
            }
        }
    }
}
