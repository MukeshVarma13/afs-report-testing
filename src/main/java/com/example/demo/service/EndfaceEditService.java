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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class EndfaceEditService {

    public StreamingResponseBody editFolder(String path, int month, int date) {

        StreamingResponseBody stream = outputStream -> {

            PrintWriter writer = new PrintWriter(outputStream, true);
            File rootDir = new File(path);

            if (!rootDir.exists() && !rootDir.isDirectory()) {
                writer.println("Wrong Path given or Files doesn't exist");
                writer.flush();
                return;
            }


            if (rootDir.exists() && rootDir.isDirectory()) {
                File[] subFolders = rootDir.listFiles(File::isDirectory);

                if (subFolders != null) {

                    List<File> folderList = new ArrayList<>(List.of(subFolders));

                    // randomize folder order
                    java.util.Collections.shuffle(folderList);

                    Random random = new Random();
                    int min = random.nextInt(8);
                    int sec = random.nextInt(60);
                    LocalTime time = LocalTime.of(9, min, sec);

                    for (File folder : folderList) {
                        writer.println("Editing: " + folder.getName());
                        System.out.println("Editing: " + folder.getName());
                        writer.flush();
                        time = processFolderAFL(folder, month, date, time);
                    }
                }
                writer.println(subFolders.length + " edited");
            }
            writer.flush();
        };
        return stream;
    }

    private LocalTime processFolderAFL(File folder, int month, int date, LocalTime time) {

        try {
            File[] pdfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));

            if (pdfFiles != null) {

                final Random random = new Random();

                for (File pdf : pdfFiles) {

//                    int hour = Integer.parseInt(time.format(DateTimeFormatter.ofPattern("h")));
//                    int minute = time.getMinute();
//                    int second = time.getSecond();
//
//                    String s = (hour >= 9 && hour < 12) ? "AM" : "PM";

                    if (time.isAfter(LocalTime.of(18, 16)) || time.isBefore(LocalTime.of(9, 0))) {
                        time = LocalTime.of(9, random.nextInt(8), random.nextInt(60));
                    }

                    replaceTime(pdf, month, date, time);

                    int minuteJump = random.nextInt(3) + 1;
                    int secondJump = random.nextInt(60);

                    time = time.plusMinutes(minuteJump).plusSeconds(secondJump);

                    // 4. Safety check: Stop if we go past 6:30 PM
                    if (time.isAfter(LocalTime.of(19, 0))) {
                        break;
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return time;
    }

    public void replaceTime(File pdfFile, int month, int date, LocalTime time) throws IOException {
//        String newTime = hour + ":" + min + ":" + sec + " " + s;
//        String newTime = String.format("%d:%02d:%02d %s", hour, min, sec, s);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm:ss a");
        String newTime = time.format(formatter).toUpperCase();

        Path path = pdfFile.toPath();
        LocalDateTime customDate = LocalDateTime.of(2026, month, date, time.getHour(), time.getMinute(), time.getSecond());

        FileTime setTime = FileTime.from(customDate.atZone(ZoneId.systemDefault()).toInstant());

        try (PDDocument document = PDDocument.load(pdfFile)) {

            TimeFinder finder = new TimeFinder();
            finder.setSortByPosition(true);
            finder.getText(document);

            List<WordBox> times = finder.getTimes();
            PDPage page = document.getPage(0);

            PDRectangle pageSize = page.getMediaBox();

            PDPageContentStream stream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true);

            PDType0Font arialFont = PDType0Font.load(document, new File("C:/Windows/Fonts/arial.ttf"));
            for (WordBox box : times) {

                float x = box.x;
                float y = pageSize.getHeight() - box.y; // flip coordinate
                float width = box.width;
                float height = box.height;

                // erase old text
                stream.setNonStrokingColor(255, 255, 255);
                stream.addRect(x, y, width + 25, height);
                stream.fill();

                // draw new time
                stream.beginText();
                stream.setNonStrokingColor(0, 0, 0);
                stream.setFont(arialFont, box.fontSize);
                stream.newLineAtOffset(x, y);
                stream.showText(newTime);
                stream.endText();
            }

            stream.close();
            document.save(pdfFile);
        }
        Files.setLastModifiedTime(path, setTime);
    }

    class WordBox {
        float x;
        float y;
        float width;
        float height;
        float fontSize;
        PDFont font;

        WordBox(float x, float y, float width, float height, float fontSize, PDFont font) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.fontSize = fontSize;
            this.font = font;
        }
    }

    class TimeFinder extends PDFTextStripper {

        private final List<WordBox> times = new ArrayList<>();

        public TimeFinder() throws IOException {
        }

        @Override
        protected void writeString(String text, List<TextPosition> textPositions) {

            if (text.trim().matches("\\d{1,2}:\\d{2}:\\d{2}")) {

                TextPosition first = textPositions.get(0);
                TextPosition last = textPositions.get(textPositions.size() - 1);

                float x = first.getXDirAdj();
                float y = first.getYDirAdj();
                float width = (last.getXDirAdj() + last.getWidthDirAdj()) - x;
                float height = first.getHeightDir();

                times.add(new WordBox(x, y, width, height, first.getFontSizeInPt(), first.getFont()));
            }
        }

        public List<WordBox> getTimes() {
            return times;
        }
    }
}
