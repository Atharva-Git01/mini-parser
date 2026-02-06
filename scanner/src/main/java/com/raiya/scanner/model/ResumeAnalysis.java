package com.raiya.scanner.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResumeAnalysis {
    private String filename;
    @JsonProperty("candidate_name")
    private String candidateName;
    private int score;
    @JsonProperty("final_score")
    private int finalScore;
    @JsonProperty("local_score")
    private int localScore;
    private float experience;
    private String qualification;
    private List<String> technologies;
    private List<String> skills;
    private List<String> tools;
    
    @JsonProperty("tech_experience")
    private Map<String, Float> techExperience;

    @JsonProperty("recruiter_text_summary")
    private String recruiterTextSummary;

    @JsonProperty("summary_scores")
    private SummaryScores summaryScores;

    @JsonProperty("matched_items")
    private MatchedItems matchedItems;

    @JsonProperty("structured_explanation")
    private StructuredExplanation structuredExplanation;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryScores {
        @JsonProperty("experience_score")
        private int experienceScore;
        @JsonProperty("skills_score")
        private int skillsScore;
        @JsonProperty("technologies_score")
        private int technologiesScore;
        @JsonProperty("tools_score")
        private int toolsScore;
        @JsonProperty("projects_score")
        private int projectsScore;
        @JsonProperty("relevant_experience_score")
        private int relevantExperienceScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchedItems {
        private MatchResult skills;
        private MatchResult technologies;
        private MatchResult tools;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchResult {
        private List<String> matched;
        private List<String> missing;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StructuredExplanation {
        private List<String> strengths;
        @JsonProperty("skill_gaps")
        private List<String> skillGaps;
        @JsonProperty("tech_gaps")
        private List<String> techGaps;
    }
}
