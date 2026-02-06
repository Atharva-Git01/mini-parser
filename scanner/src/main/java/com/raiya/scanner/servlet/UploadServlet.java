package com.raiya.scanner.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Collection;

@Slf4j
@WebServlet("/api/upload")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, // 2MB
                 maxFileSize = 1024 * 1024 * 10,      // 10MB
                 maxRequestSize = 1024 * 1024 * 50)   // 50MB
public class UploadServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "uploads";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdir();

        String type = request.getParameter("type");
        Collection<Part> parts = request.getParts();
        for (Part part : parts) {
            String originalFileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
            if (originalFileName != null && !originalFileName.isEmpty()) {
                String fileName = originalFileName;
                if ("jd".equals(type)) {
                    fileName = "job_description.json"; // AnalysisServlet expects this name
                }
                part.write(uploadPath + File.separator + fileName);
                log.info("Uploaded: {} as {}", originalFileName, fileName);
            }
        }

        response.setContentType("application/json");
        response.getWriter().write("{\"message\": \"Files uploaded successfully\"}");
    }
}
