package com.example.demo.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

@Service
public class ReportService {

    public StreamingResponseBody checkAFL(String demo, int port) {
        StreamingResponseBody stream = outputStream -> {

            PrintWriter writer = new PrintWriter(outputStream, true);
            File rootDir = new File(demo);
            Path writeFile = Paths.get(demo + "//Report.txt");

            if (!rootDir.exists() && !rootDir.isDirectory()) {
                writer.println("Wrong Path given or Files doesn't exist");
                writer.flush();
                return;
            }

            if (!Files.exists(writeFile)) {
                Files.createFile(writeFile);
            }

            if (rootDir.exists() && rootDir.isDirectory()) {
                File[] subFolders = rootDir.listFiles(File::isDirectory);

                if (subFolders != null) {
                    for (File folder : subFolders) {
                        writer.println("Checking: " + folder.getName());
                        System.out.println("Checking: " + folder.getName());
                        writer.flush();
                        processFolderAFL(folder, port, writeFile);
                    }
                }
            }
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

            File[] pdfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));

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
                    String b =  readPdfContentAFL(pdf, temp, folder.getName(), writeFile); // TODO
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

    private String readPdfContentAFL(File pdfFile, int temp, String folderName, Path writeFile) {

        String name = temp + ".pdf";

        if (!pdfFile.getName().equals(name)){
            String content = "Edit \t\t" + folderName + "\n";
            try {
                Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return "EDIT";
        }


        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            String[] lines = text.split(System.getProperty("line.separator"));
//            System.out.println(lines[2]);
            boolean pass = lines[0].toLowerCase().endsWith("pass");
//            System.out.println(text);
            return pass ? "PASS" : "FAIL";
        } catch (IOException e) {
            return "ERROR";
        }
    }


    public StreamingResponseBody checkGeometry(String demo, int port) {
        StreamingResponseBody stream = outputStream -> {

            PrintWriter writer = new PrintWriter(outputStream, true);
            File rootDir = new File(demo);
            Path writeFile = Paths.get(demo + "//Report.txt");

            if (!rootDir.exists() && !rootDir.isDirectory()) {
                writer.println("Wrong Path given or Files doesn't exist");
                writer.flush();
                return;
            }

            if (!Files.exists(writeFile)) {
                Files.createFile(writeFile);
            }

            if (rootDir.exists() && rootDir.isDirectory()) {
                File[] subFolders = rootDir.listFiles(File::isDirectory);

                if (subFolders != null) {
                    for (File folder : subFolders) {
                        writer.println("Checking: " + folder.getName());
                        System.out.println("Checking: " + folder.getName());
                        writer.flush();
                        processFolderGeometry(folder, port, writeFile);
                    }
                }
            }
            writer.println("Report Generated at - " + writeFile);
            writer.flush();
        };
        return stream;
    }

    private void processFolderGeometry(File folder, int port, Path writeFile) {

        try {
            if (folder.list().length > port){
                String content = "Edit \t\t" + folder.getName() + "\n";
                Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
                return;
            }

            File[] pdfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));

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
                    String b =  readPdfContentGeometry(pdf, temp, folder.getName(), writeFile); // TODO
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

    private String readPdfContentGeometry(File pdfFile, int temp, String folderName, Path writeFile) {

        String name = "0" + temp + ".pdf" ;

        if (!pdfFile.getName().equals(name)){
            String content = "Edit \t\t" + folderName + "\n";
            try {
                Files.write(writeFile, content.getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return "EDIT";
        }


        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            String[] lines = text.split(System.getProperty("line.separator"));
//            System.out.println(lines[0]);
            boolean pass = Objects.equals(lines[2], "PASS");
//            System.out.println(text);
            return pass ? "PASS" : "FAIL";
        } catch (IOException e) {
            return "ERROR";
        }
    }
}
