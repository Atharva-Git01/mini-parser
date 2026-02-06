package com.raiya.scanner.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.raiya.scanner.model.JobDescription;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/database-monitor")
public class DatabaseMonitorServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Map<String, Object> dbView = new HashMap<>();
        
        // Mocking the DB structure expected by the frontend
        List<Map<String, Object>> jobs = new ArrayList<>();
        Map<String, String> statusMap = (Map<String, String>) getServletContext().getAttribute("jobStatus");
        
        if (statusMap != null) {
            for (Map.Entry<String, String> entry : statusMap.entrySet()) {
                Map<String, Object> job = new HashMap<>();
                job.put("job_id", entry.getKey().hashCode());
                job.put("batch_id", "DefaultBatch");
                job.put("jd_id", "JD-1");
                job.put("status", entry.getValue());
                job.put("created_at", new Date());
                jobs.add(job);
            }
        }
        
        List<Map<String, Object>> jds = new ArrayList<>();
        String uploadsPath = getServletContext().getRealPath("") + File.separator + "uploads";
        File jdFile = new File(uploadsPath, "job_description.json");
        if (jdFile.exists()) {
            try {
                JobDescription jd = mapper.readValue(jdFile, JobDescription.class);
                Map<String, Object> jdView = new HashMap<>();
                jdView.put("jd_id", "JD-1");
                jdView.put("bu_id", "BU-1");
                jdView.put("jd_title", jd.getJobTitle());
                jdView.put("created_at", new Date(jdFile.lastModified()));
                jds.add(jdView);
            } catch (Exception e) {}
        }

        dbView.put("jobs", jobs);
        dbView.put("job_descriptions", jds);
        
        response.setContentType("application/json");
        mapper.writeValue(response.getWriter(), dbView);
    }
}
