package com.raiya.scanner.servlet;

import com.raiya.scanner.service.NormalizationService;
import com.raiya.scanner.service.ReportService;
import com.raiya.scanner.service.ScanningService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import lombok.extern.slf4j.Slf4j;

import java.io.File;

@Slf4j
@WebListener
public class ScannerContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        
        NormalizationService normalizationService = new NormalizationService();
        try {
            // Path to the dataset in the mama folder (parent of scanner webapp in deployment usually, 
            // but for local dev we'll check multiple locations)
            String datasetPath = ctx.getRealPath("/WEB-INF/data/merged_fixed_dataset.json");
            File datasetFile = new File(datasetPath);
            if (!datasetFile.exists()) {
                // Fallback to absolute path from current workspace during dev
                datasetPath = "c:\\Users\\asr26\\OneDrive\\Desktop\\Reaper\\mama\\merged_fixed_dataset.json";
            }
            
            normalizationService.loadDataset(datasetPath);
            ctx.setAttribute("normalizationService", normalizationService);
            
            ScanningService scanningService = new ScanningService(normalizationService);
            ctx.setAttribute("scanningService", scanningService);
            
            ReportService reportService = new ReportService();
            ctx.setAttribute("reportService", reportService);
            
            log.info("Services initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize services", e);
        }
    }
}
