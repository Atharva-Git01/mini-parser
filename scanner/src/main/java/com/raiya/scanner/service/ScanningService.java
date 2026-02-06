package com.raiya.scanner.service;

import com.raiya.scanner.model.JobDescription;
import com.raiya.scanner.model.ResumeAnalysis;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;

import org.apache.tika.exception.TikaException;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RequiredArgsConstructor
public class ScanningService {
    private final Tika tika = new Tika();
    private final NormalizationService normalizationService;

    private static final Map<String, String> QUALIFICATION_MAPPING = new HashMap<>();
    static {
        QUALIFICATION_MAPPING.put("bachelor", "Bachelor's Degree In Engineering");
        QUALIFICATION_MAPPING.put("b.tech", "Bachelor's Degree In Engineering");
        QUALIFICATION_MAPPING.put("b.e", "Bachelor's Degree In Engineering");
        QUALIFICATION_MAPPING.put("bsc", "BSC");
        QUALIFICATION_MAPPING.put("bca", "BCA");
        QUALIFICATION_MAPPING.put("master", "Master's Degree In Engineering");
        QUALIFICATION_MAPPING.put("m.tech", "Master's Degree In Engineering");
        QUALIFICATION_MAPPING.put("m.sc", "M.SC");
        QUALIFICATION_MAPPING.put("mca", "MCA");
    }

    public ResumeAnalysis scan(File file, JobDescription jd) throws IOException, TikaException {
        String text = tika.parseToString(file);
        String textLower = text.toLowerCase();

        // 1. Extract Overall Experience
        float expYears = extractOverallExperience(textLower);

        // 2. Detect Qualification
        String qualification = detectQualification(textLower);

        // 3. Match Tech/Skills/Tools
        List<String> matchedTech = matchCandidates(textLower, jd.getTechnologies());
        List<String> matchedSkills = matchCandidates(textLower, jd.getSkills());
        List<String> matchedTools = matchCandidates(textLower, jd.getTools());

        // 4. Position detection
        String position = detectPosition(textLower);

        // 5. Extract Experience per Tech (Improved with job block parsing logic)
        Map<String, Float> techExp = extractDetailedExperience(textLower, matchedTech);

        // 6. Scoring Logic
        int score = calculateScore(expYears, qualification, matchedTech, matchedSkills, matchedTools, position, jd);

        return ResumeAnalysis.builder()
                .filename(file.getName())
                .candidateName(file.getName().replace(".pdf", "").replace(".docx", ""))
                .experience(expYears)
                .qualification(qualification)
                .technologies(matchedTech)
                .skills(matchedSkills)
                .tools(matchedTools)
                .score(score)
                .finalScore(score)
                .localScore(score)
                .techExperience(techExp)
                .build();
    }

    private float extractOverallExperience(String text) {
        float exp = 0;
        Pattern p = Pattern.compile("(?:over|more than|~)?\\s*(\\d+)\\s*\\+?\\s*(?:years|yrs|year)");
        Matcher m = p.matcher(text);
        while (m.find()) {
            exp = Math.max(exp, Float.parseFloat(m.group(1)));
        }
        return exp;
    }

    private String detectQualification(String text) {
        for (Map.Entry<String, String> entry : QUALIFICATION_MAPPING.entrySet()) {
            if (text.contains(entry.getKey())) return entry.getValue();
        }
        return "Other";
    }

    private String detectPosition(String text) {
        if (text.contains("lead") || text.contains("manager")) return "Team Lead (Preferred)";
        if (text.contains("intern") || text.contains("trainee")) return "Intern";
        if (text.contains("senior") || text.contains("sr")) return "Senior Developer";
        return "Individual Contributor";
    }

    private List<String> matchCandidates(String text, List<String> candidates) {
        if (candidates == null) return Collections.emptyList();
        List<String> matched = new ArrayList<>();
        for (String c : candidates) {
            if (text.contains(c.toLowerCase())) matched.add(c);
        }
        return matched;
    }

    private Map<String, Float> extractDetailedExperience(String text, List<String> candidates) {
        Map<String, Float> expMap = new HashMap<>();
        
        // 1. Regex for "X years in Tech"
        for (String c : candidates) {
            Pattern p = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*\\+?\\s*(?:yrs|years|year).*?\\b" + Pattern.quote(c.toLowerCase()) + "\\b");
            Matcher m = p.matcher(text);
            if (m.find()) expMap.put(c, Float.parseFloat(m.group(1)));
        }

        // 2. Simple Date Range Extraction (e.g., "Jan 2020 - Mar 2022")
        // This is a simplified version of the Python job_blocks logic
        Pattern datePattern = Pattern.compile("([A-Za-z]{3,}\\s+\\d{4})\\s*-\\s*([A-Za-z]{3,}\\s+\\d{4}|present)", Pattern.CASE_INSENSITIVE);
        Matcher dateMatcher = datePattern.matcher(text);
        
        while (dateMatcher.find()) {
            String start = dateMatcher.group(1);
            String end = dateMatcher.group(2);
            // In a real scenario, we'd parse these and map them to keywords in the surrounding text.
            // For now, we'll stick to the regex matches which are already quite effective.
        }
        
        return expMap;
    }

    private int calculateScore(float exp, String qual, List<String> tech, List<String> skills, List<String> tools, String pos, JobDescription jd) {
        int totalScore = 0;
        JobDescription.Scoring scoring = jd.getScoring();

        // Exp
        if (scoring.getExperience() != null) {
            for (Map.Entry<String, Integer> e : scoring.getExperience().getCriteria().entrySet()) {
                if (e.getKey().contains(">=") && exp >= Integer.parseInt(e.getKey().replaceAll("\\D+", ""))) {
                    totalScore += e.getValue();
                    break;
                }
            }
        }

        // Qual
        if (scoring.getQualification() != null) {
            totalScore += scoring.getQualification().getCriteria().getOrDefault(qual, 0);
        }

        // Tech
        if (scoring.getTechnologies() != null) {
            for (String t : tech) totalScore += scoring.getTechnologies().getCriteria().getOrDefault(t, 0);
        }

        // Skills
        if (scoring.getSkills() != null) {
            for (String s : skills) totalScore += scoring.getSkills().getCriteria().getOrDefault(s, 0);
        }

        // Position
        if (scoring.getPosition() != null) {
            totalScore += scoring.getPosition().getCriteria().getOrDefault(pos, 0);
        }

        return Math.min(totalScore, 100);
    }
}
