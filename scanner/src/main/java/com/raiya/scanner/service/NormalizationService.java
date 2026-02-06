package com.raiya.scanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.raiya.scanner.model.NormalizationEntry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class NormalizationService {
    private final Map<String, String> aliasMap = new ConcurrentHashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();

    public void loadDataset(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("Dataset file not found: " + filePath);
        }

        JsonNode root = mapper.readTree(file);
        JsonNode normalization = root.get("normalization");
        if (normalization != null && normalization.isArray()) {
            normalization.forEach(node -> {
                String variant = node.get("variant").asText().toLowerCase().replaceAll("[\\s\\-\\+\\./]", "");
                String canonical = node.get("canonical").asText();
                aliasMap.put(variant, canonical);
            });
        }
        log.info("Loaded {} normalization entries", aliasMap.size());
    }

    public String normalize(String text) {
        if (text == null) return null;
        String key = text.toLowerCase().replaceAll("[\\s\\-\\+\\./]", "");
        return aliasMap.getOrDefault(key, text);
    }
}
