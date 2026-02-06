package com.raiya.scanner.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/api/results/*")
public class ResultsServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String resultsPath = getServletContext().getRealPath("") + File.separator + "results";
        File resultsDir = new File(resultsPath);
        
        String pathInfo = request.getPathInfo();
        
        response.setContentType("application/json");
        
        if (pathInfo == null || pathInfo.equals("/")) {
            // Return all results
            List<Map<String, Object>> results = new ArrayList<>();
            if (resultsDir.exists()) {
                File[] files = resultsDir.listFiles((dir, name) -> name.endsWith("__explanation.json"));
                if (files != null) {
                    for (File file : files) {
                        try {
                            Map<String, Object> data = mapper.readValue(file, Map.class);
                            results.add(data);
                        } catch (Exception e) {}
                    }
                }
            }
            mapper.writeValue(response.getWriter(), results);
        } else {
            // Return specific result
            String fileName = pathInfo.substring(1); // Remove leading /
            File file = new File(resultsDir, fileName + "__explanation.json");
            if (!file.exists()) {
                // Try with raw filename if provided with extension
                file = new File(resultsDir, fileName.replace(".", "_") + "__explanation.json");
            }
            
            if (file.exists()) {
                mapper.writeValue(response.getWriter(), mapper.readTree(file));
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Result not found for " + fileName);
            }
        }
    }
}
