package com.raiya.scanner.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.raiya.scanner.model.ResumeAnalysis;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/api/stats")
public class DashboardServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<ResumeAnalysis> results = (List<ResumeAnalysis>) getServletContext().getAttribute("lastResults");
        
        if (results == null || results.isEmpty()) {
            // Try loading from disk
            String resultsPath = getServletContext().getRealPath("") + File.separator + "results";
            File resultsDir = new File(resultsPath);
            if (resultsDir.exists()) {
                results = new java.util.ArrayList<>();
                File[] files = resultsDir.listFiles((dir, name) -> name.endsWith("__explanation.json"));
                if (files != null) {
                    for (File file : files) {
                        try {
                            results.add(mapper.readValue(file, ResumeAnalysis.class));
                        } catch (Exception e) {
                            // Skip invalid files
                        }
                    }
                }
            }
        }

        Map<String, Object> stats = new HashMap<>();
        if (results != null && !results.isEmpty()) {
            stats.put("total", results.size());
            stats.put("averageScore", results.stream().mapToInt(ResumeAnalysis::getScore).average().orElse(0));
            
            Map<String, Long> qualDist = results.stream()
                    .collect(Collectors.groupingBy(r -> r.getQualification() != null ? r.getQualification() : "Other", Collectors.counting()));
            stats.put("qualificationDistribution", qualDist);
            
            stats.put("topCandidates", results.stream()
                    .sorted((a, b) -> Integer.compare(b.getScore(), a.getScore()))
                    .limit(10)
                    .collect(Collectors.toList()));
        } else {
            stats.put("total", 0);
            stats.put("averageScore", 0);
            stats.put("qualificationDistribution", new HashMap<>());
            stats.put("topCandidates", new java.util.ArrayList<>());
            stats.put("message", "No analysis data available. Run the analysis first.");
        }

        response.setContentType("application/json");
        mapper.writeValue(response.getWriter(), stats);
    }
}
