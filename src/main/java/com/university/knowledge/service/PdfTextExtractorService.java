package com.university.knowledge.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class PdfTextExtractorService {

    public String extractText(Path pdfPath) throws IOException {

        if (pdfPath == null || !Files.isRegularFile(pdfPath)
                || Files.size(pdfPath) == 0) {
            throw new IllegalArgumentException("Uploaded PDF is empty");
        }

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
}
