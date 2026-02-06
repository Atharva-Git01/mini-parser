package com.raiya.scanner.servlet;

import com.raiya.scanner.model.ResumeAnalysis;
import com.raiya.scanner.service.ReportService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@WebServlet("/api/export")
public class ExportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ReportService reportService = (ReportService) getServletContext().getAttribute("reportService");
        Map<String, Map<String, Object>> jobStatus = (Map<String, Map<String, Object>>) getServletContext().getAttribute("jobStatus");
        
        List<ResumeAnalysis> results = new ArrayList<>();
        if (jobStatus != null) {
            for (Map<String, Object> status : jobStatus.values()) {
                if ("Completed".equals(status.get("status"))) {
                    results.add((ResumeAnalysis) status.get("result"));
                }
            }
        }

        if (results.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "No completed results available to export");
            return;
        }

        byte[] report = reportService.generateExcelReport(results);
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=Screening_Results.xlsx");
        response.setContentLength(report.length);
        response.getOutputStream().write(report);
    }
}
