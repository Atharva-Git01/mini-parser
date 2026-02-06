package com.raiya.scanner.service;

import com.raiya.scanner.model.ResumeAnalysis;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class ReportService {

    public byte[] generateExcelReport(List<ResumeAnalysis> results) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Results");

            // Header Row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Filename", "Score", "Experience", "Technologies", "Skills", "Tools"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            // Data Rows
            int rowIdx = 1;
            for (ResumeAnalysis analysis : results) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(analysis.getFilename());
                row.createCell(1).setCellValue(analysis.getScore());
                row.createCell(2).setCellValue(analysis.getExperience());
                row.createCell(3).setCellValue(String.join(", ", analysis.getTechnologies()));
                row.createCell(4).setCellValue(String.join(", ", analysis.getSkills()));
                row.createCell(5).setCellValue(String.join(", ", analysis.getTools()));
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
