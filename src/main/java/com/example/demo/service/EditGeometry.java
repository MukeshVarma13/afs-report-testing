package com.example.demo.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@Service
public class EditGeometry {

    // Added r, g, b parameters so you can match the exact color of the original text
    public StreamingResponseBody editFolder(String path, String targetText, String replacementText, int r, int g, int b) {

        return outputStream -> {

            PrintWriter writer = new PrintWriter(outputStream, true);
            File rootDir = new File(path);

            if (!rootDir.exists() || !rootDir.isDirectory()) {
                writer.println("Wrong Path given or Directory doesn't exist");
                writer.flush();
                return;
            }

            File[] subFolders = rootDir.listFiles(File::isDirectory);

            if (subFolders != null) {
                for (File folder : subFolders) {
                    writer.println("Editing folder: " + folder.getName());
                    System.out.println("Editing folder: " + folder.getName());
                    writer.flush();
                    processFolder(folder, targetText, replacementText, r, g, b);
                }
                writer.println(subFolders.length + " folders processed.");
            }
            writer.flush();
        };
    }

    private void processFolder(File folder, String targetText, String replacementText, int r, int g, int b) {
        try {
            File[] pdfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));

            if (pdfFiles != null) {
                for (File pdf : pdfFiles) {
                    replaceTextInPdf(pdf, targetText, replacementText, r, g, b);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error processing folder: " + folder.getName(), e);
        }
    }

    public void replaceTextInPdf(File pdfFile, String targetText, String replacementText, int r, int g, int b) throws IOException {

        try (PDDocument document = PDDocument.load(pdfFile)) {

            TargetTextFinder finder = new TargetTextFinder(targetText);
            finder.setSortByPosition(true);
            finder.getText(document);

            List<WordBox> targetBoxes = finder.getTargetBoxes();

            if (targetBoxes.isEmpty()) {
                return;
            }

            PDPage page = document.getPage(0);
            PDRectangle pageSize = page.getMediaBox();

            PDPageContentStream stream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true);

            // Keep your Arial font loaded as a safe fallback
            PDType0Font fallbackFont = PDType0Font.load(document, new File("C:/Windows/Fonts/arial.ttf"));

            for (WordBox box : targetBoxes) {

                float x = box.x;
                float y = pageSize.getHeight() - box.y;
                float width = box.width;
                float height = box.height;

                // 1. Erase old text (Draw white rectangle)
                stream.setNonStrokingColor(246,248,250);
                stream.addRect(x, y - (height * 0.2f), width + 15, height * 1.5f);
                stream.fill();

                // 2. Draw new text
                stream.beginText();

                // Use the custom RGB colors passed to the method
                stream.setNonStrokingColor(r, g, b);

                // 3. Attempt to use the original font to ensure perfect sizing
                try {
                    stream.setFont(box.font, (float) (box.fontSize/1.7));
                } catch (IllegalArgumentException | UnsupportedOperationException e) {
                    // If the original font is subsetted and missing letters, fallback to Arial
                    System.out.println("Original font unsupported for new text. Falling back to Arial.");
                    stream.setFont(fallbackFont, box.fontSize);
                }

                stream.newLineAtOffset(x, y);
                stream.showText(replacementText);
                stream.endText();
            }

            stream.close();
            document.save(pdfFile);
        }
    }

    // --- Helper Classes ---

    static class WordBox {
        float x;
        float y;
        float width;
        float height;
        float fontSize;
        PDFont font; // This captures the exact font object from the PDF

        WordBox(float x, float y, float width, float height, float fontSize, PDFont font) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.fontSize = fontSize;
            this.font = font;
        }
    }

    class TargetTextFinder extends PDFTextStripper {

        private final String targetText;
        private final List<WordBox> targetBoxes = new ArrayList<>();

        public TargetTextFinder(String targetText) throws IOException {
            this.targetText = targetText;
        }

        @Override
        protected void writeString(String text, List<TextPosition> textPositions) {
            if (text != null && text.trim().contains(targetText)) {
                TextPosition first = textPositions.get(0);
                TextPosition last = textPositions.get(textPositions.size() - 1);

                float x = first.getXDirAdj();
                float y = first.getYDirAdj();
                float width = (last.getXDirAdj() + last.getWidthDirAdj()) - x;
                float height = first.getHeightDir();

                // Capture the actual font family and point size being used in the PDF
                targetBoxes.add(new WordBox(x, y, width, height, first.getFontSizeInPt(), first.getFont()));
            }
        }

        public List<WordBox> getTargetBoxes() {
            return targetBoxes;
        }
    }
}