package utils;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Apache PDFBox utilities for text extraction, line splitting, and content reconciliation.
 */
public final class PdfUtils {

    private PdfUtils() {
    }

    public static String extractText(String pdfFilePath) {
        return extractText(new File(pdfFilePath));
    }

    public static String extractText(File pdfFile) {
        if (pdfFile == null || !pdfFile.exists()) {
            throw new IllegalArgumentException("PDF file does not exist: " + pdfFile);
        }
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to extract text from PDF: " + pdfFile.getAbsolutePath(), e);
        }
    }

    public static List<String> extractLines(String pdfFilePath) {
        String text = extractText(pdfFilePath);
        return Arrays.stream(text.split("\\r?\\n"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
    }

    public static int getPageCount(String pdfFilePath) {
        File file = new File(pdfFilePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("PDF file does not exist: " + pdfFilePath);
        }
        try (PDDocument document = Loader.loadPDF(file)) {
            return document.getNumberOfPages();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read PDF page count: " + pdfFilePath, e);
        }
    }

    public static boolean containsAllValues(String pdfFilePath, List<String> expectedTokens) {
        return findMissingValues(pdfFilePath, expectedTokens).isEmpty();
    }

    public static List<String> findMissingValues(String pdfFilePath, List<String> expectedTokens) {
        String text = extractText(pdfFilePath);
        List<String> missing = new ArrayList<>();
        if (expectedTokens == null) {
            return missing;
        }
        for (String token : expectedTokens) {
            if (token != null && !token.isBlank() && !text.contains(token)) {
                missing.add(token);
            }
        }
        return missing;
    }

    /**
     * Reconciles expected field key-value pairs against extracted PDF text.
     *
     * @return list of mismatch descriptions (empty list when all entries reconcile)
     */
    public static List<String> reconcile(String pdfFilePath, Map<String, String> expectedKeyValues) {
        String text = extractText(pdfFilePath);
        List<String> mismatches = new ArrayList<>();
        if (expectedKeyValues == null) {
            return mismatches;
        }
        for (Map.Entry<String, String> entry : expectedKeyValues.entrySet()) {
            String expectedVal = entry.getValue();
            if (expectedVal != null && !expectedVal.isBlank() && !text.contains(expectedVal)) {
                mismatches.add("Missing value for '" + entry.getKey() + "': expected '" + expectedVal + "'");
            }
        }
        return mismatches;
    }

    /**
     * Compares extracted lines between an expected PDF and an actual PDF.
     */
    public static List<String> comparePdfText(String expectedPdfPath, String actualPdfPath) {
        List<String> expectedLines = extractLines(expectedPdfPath);
        List<String> actualLines = extractLines(actualPdfPath);
        List<String> diffs = new ArrayList<>();

        int maxLines = Math.max(expectedLines.size(), actualLines.size());
        for (int i = 0; i < maxLines; i++) {
            String exp = i < expectedLines.size() ? expectedLines.get(i) : "<EOF>";
            String act = i < actualLines.size() ? actualLines.get(i) : "<EOF>";
            if (!exp.equals(act)) {
                diffs.add("Line " + (i + 1) + ": expected [" + exp + "] but found [" + act + "]");
            }
        }
        return diffs;
    }
}
