package com.raiya.scanner.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/jobs")
public class StatusServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Map<String, Object> jobStatus = (Map<String, Object>) getServletContext().getAttribute("jobStatus");
        
        response.setContentType("application/json");
        if (jobStatus != null) {
            mapper.writeValue(response.getWriter(), jobStatus.values());
        } else {
            response.getWriter().write("[]");
        }
    }
}
