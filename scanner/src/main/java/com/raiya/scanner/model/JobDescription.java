package com.raiya.scanner.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class JobDescription {
    @JsonProperty("job_title")
    private String jobTitle;
    private String experience;
    private String qualification;
    private List<String> technologies;
    private List<String> skills;
    private List<String> tools;
    private String location;
    private String position;
    @JsonProperty("job_description")
    private String jobDescriptionText;
    private List<String> responsibilities;
    @JsonProperty("employment_type")
    private String employmentType;
    @JsonProperty("remote_option")
    private String remoteOption;
    private Scoring scoring;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Scoring {
        @JsonProperty("relevant_experience")
        private ScoringCategory relevantExperience;
        private ScoringCategory salary;
        private ScoringCategory experience;
        private ScoringCategory qualification;
        private ScoringCategory technologies;
        private ScoringCategory skills;
        private ScoringCategory position;
        private ScoringCategory tools;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ScoringCategory {
        private int weight;
        @JsonProperty("fallback_score")
        private Integer fallbackScore;
        private Map<String, Integer> criteria;
    }
}
