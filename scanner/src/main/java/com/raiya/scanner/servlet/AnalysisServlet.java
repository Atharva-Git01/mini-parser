import com.fasterxml.jackson.databind.ObjectMapper;
import com.raiya.scanner.model.JobDescription;
import com.raiya.scanner.model.ResumeAnalysis;
import com.raiya.scanner.service.ScanningService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@WebServlet("/api/process")
public class AnalysisServlet extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Map<String, Object> jobStatus = new ConcurrentHashMap<>();

    @Override
    public void init() throws ServletException {
        getServletContext().setAttribute("jobStatus", jobStatus);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ScanningService scanner = (ScanningService) getServletContext().getAttribute("scanningService");
        
        String uploadPath = getServletContext().getRealPath("") + File.separator + "uploads";
        File uploadDir = new File(uploadPath);
        
        // Load default JD (or from disk)
        File jdFile = new File(uploadPath + File.separator + "job_description.json");
        if (!jdFile.exists()) {
            // Fallback to project root JD
            jdFile = new File("c:\\Users\\asr26\\OneDrive\\Desktop\\Reaper\\mama\\job_description.json");
        }
        
        JobDescription jd = mapper.readValue(jdFile, JobDescription.class);
        
        // Create a batch ID
        String batchId = UUID.randomUUID().toString();
        List<Map<String, Object>> jobs = new ArrayList<>();
        
        File[] files = uploadDir.listFiles((dir, name) -> name.endsWith(".pdf") || name.endsWith(".docx"));
        
        if (files != null) {
            for (File file : files) {
                String jobId = UUID.randomUUID().toString();
                Map<String, Object> status = new HashMap<>();
                status.put("id", jobId);
                status.put("filename", file.getName());
                status.put("status", "Queued");
                status.put("progress", 0);
                
                jobStatus.put(jobId, status);
                jobs.add(status);
                
                executor.submit(() -> {
                    try {
                        status.put("status", "In Progress");
                        status.put("progress", 20);
                        ResumeAnalysis analysis = scanner.scan(file, jd);
                        
                        // Persist to disk
                        String resultsPath = getServletContext().getRealPath("") + File.separator + "results";
                        File resultsDir = new File(resultsPath);
                        if (!resultsDir.exists()) resultsDir.mkdir();
                        
                        File resultFile = new File(resultsDir, file.getName().replace(".", "_") + "__explanation.json");
                        mapper.writeValue(resultFile, analysis);
                        
                        status.put("status", "Completed");
                        status.put("progress", 100);
                        status.put("result", analysis);
                        status.put("score", analysis.getScore());
                    } catch (Exception e) {
                        status.put("status", "Failed");
                        status.put("error", e.getMessage());
                    }
                });
            }
        }

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("status", "started");
        responseMap.put("batch_id", batchId);
        responseMap.put("message", "Started processing " + jobs.size() + " resumes.");

        response.setContentType("application/json");
        mapper.writeValue(response.getWriter(), responseMap);
    }

    @Override
    public void destroy() {
        executor.shutdown();
    }
}
