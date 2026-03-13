package com.example.demo.service;

import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.IOException;
import java.util.List;

class PositionExtractor extends PDFTextStripper {

    public PositionExtractor() throws IOException {
    }

    @Override
    protected void writeString(String text, List<TextPosition> textPositions) throws IOException {

        for (TextPosition pos : textPositions) {
            System.out.println(text + " -> X:" + pos.getXDirAdj() + " Y:" + pos.getYDirAdj());
        }

        super.writeString(text, textPositions);
    }
}
