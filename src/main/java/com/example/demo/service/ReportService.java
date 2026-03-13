package com.example.demo.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;


@Service
public class ReportService {

    public void extractCoordinates(File pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PositionExtractor extractor = new PositionExtractor();
            extractor.setSortByPosition(true);
            extractor.getText(document); // this triggers writeString()
        }
    }
}
