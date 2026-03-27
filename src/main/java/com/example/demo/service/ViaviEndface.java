package com.example.demo.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

@Service
public class ViaviEndface {
    public StreamingResponseBody checkAFL(String demo, int port) {
        StreamingResponseBody stream = outputStream -> {

            PrintWriter writer = new PrintWriter(outputStream, true);
            File rootDir = new File(demo);
            Path writeFile = Paths.get(demo + "//Report.txt");

            if (!rootDir.exists() || !rootDir.isDirectory()) {
                writer.println("Wrong Path given or Files doesn't exist");
                writer.flush();
                return;
            }

            if (!Files.exists(writeFile)) {
                Files.createFile(writeFile);
            }

            File[] subFolders = null;
            if (rootDir.exists() && rootDir.isDirectory()) {
                subFolders = rootDir.listFiles(File::isDirectory);

                if (subFolders != null) {
                    for (File folder : subFolders) {
                        writer.println("Checking: " + folder.getName());
                        System.out.println("Checking: " + folder.getName());
                        writer.flush();
                        processFolderAFL(folder, port, writeFile);
                    }
                }
            }
            writer.println(subFolders.length + " Folders checked");
            writer.println("Report Generated at - " + writeFile);
            writer.flush();
        };
        return stream;
    }

    private void processFolderAFL(File folder, int port, Path writeFile) {

        try {
            if (folder.list().length > port){
                String content = "Edit \t\t" + folder.getName() + "\n";
                Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
                return;
            }

            File[] pdfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".html"));
            Arrays.sort(pdfFiles, (f1, f2) -> {
                int n1 = extractNumber(f1.getName());
                int n2 = extractNumber(f2.getName());
                return Integer.compare(n1, n2);
            });

            if (pdfFiles.length < port){
                String content = "Reject \t\t" + folder.getName() + "\n";
                Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
                return;

            }

            if (pdfFiles.length > port){
                String content = "Edit \t\t" + folder.getName() + "\n";
                Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
                return;

            }

            if (pdfFiles != null && pdfFiles.length == port) {
                int temp = 1;
                for (File pdf : pdfFiles) {
                    String b =  readPdfContentAFL(pdf, temp, folder.getName(), writeFile);
                    temp++;
                    if (b.equals("FAIL")){
                        String content = "Fail \t\t" + folder.getName() + "\n";
                        Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
                        return;
                    }
                    if (b.equals("EDIT")){
                        return;
                    }
                    if (b.equals("ERROR")) {
                        String content = "Error \t\t" + folder.getName() + "\n";
                        Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
                    }
                }
                String content = "Pass \t\t" + folder.getName() + "\n";
                Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private int extractNumber(String name) {
        try {
            return Integer.parseInt(name.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private String readPdfContentAFL(File pdfFile, int temp, String folderName, Path writeFile) throws IOException {

        String name = temp + ".html";

        if (!pdfFile.getName().equals(name)){
            String content = "Edit \t\t" + folderName + "\n";
            try {
                Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return "EDIT";
        }


        String rawText = Files.readString(pdfFile.toPath());
        String[] stringText = Jsoup.parse(rawText).text().split(" ");
//        System.out.println(stringText[31]);
        boolean pass = stringText[31].equalsIgnoreCase("pass");
        return pass ? "PASS" : "FAIL";
    }
}
