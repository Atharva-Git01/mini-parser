package com.raiya.scanner.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/batch-history")
public class BatchHistoryServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Since we don't have a DB, we aggregate results into a single session for now
        String resultsPath = getServletContext().getRealPath("") + File.separator + "results";
        File resultsDir = new File(resultsPath);
        
        List<Map<String, Object>> batches = new ArrayList<>();
        if (resultsDir.exists()) {
            File[] files = resultsDir.listFiles((dir, name) -> name.endsWith("__explanation.json"));
            if (files != null && files.length > 0) {
                Map<String, Object> session = new HashMap<>();
                session.put("batch_id", "CurrentSession");
                session.put("resume_count", files.length);
                session.put("completed_count", files.length);
                session.put("status", "completed");
                session.put("created_at", new Date(resultsDir.lastModified()));
                batches.add(session);
            }
        }

        response.setContentType("application/json");
        mapper.writeValue(response.getWriter(), batches);
    }
}
