package com.yupi.yuaiagent.model;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PreferenceItem {

    private String key;

    private Object value;

    private double confidence; // 0.0 - 1.0

    private int mentionCount; // 提及次数

    private LocalDateTime firstMentioned;

    private LocalDateTime lastMentioned;

    private ConfidenceLevel level; // HIGH/MEDIUM/LOW

    private String source; // 来源：explicit_statement/inference/observation

    private double emotionalIntensity; // 情感强度 0.0 - 1.0

    private boolean isContradicted; // 是否被后续信息矛盾

    public enum ConfidenceLevel {
        HIGH(0.8, "高"),
        MEDIUM(0.5, "中"),
        LOW(0.2, "低");

        private final double threshold;
        private final String description;

        ConfidenceLevel(double threshold, String description) {
            this.threshold = threshold;
            this.description = description;
        }

        public double getThreshold() {
            return threshold;
        }

        public String getDescription() {
            return description;
        }
    }

    public void updateConfidence() {
        this.confidence = calculateConfidence();
        this.level = determineLevel();
    }

    private double calculateConfidence() {
        double baseScore = 0.0;

        baseScore += calculateFrequencyScore();
        baseScore += calculateRecencyScore();
        baseScore += calculateEmotionalScore();
        baseScore += calculateSourceScore();
        baseScore += calculateConsistencyScore();

        if (isContradicted) {
            baseScore *= 0.5;
        }

        return Math.min(1.0, Math.max(0.0, baseScore));
    }

    private double calculateFrequencyScore() {
        if (mentionCount == 1) {
            return 0.15;
        }
        if (mentionCount == 2) {
            return 0.25;
        }
        if (mentionCount <= 5) {
            return 0.35;
        }
        return 0.45;
    }

    private double calculateRecencyScore() {
        if (lastMentioned == null) {
            return 0.0;
        }

        long daysSinceLastMention = java.time.Duration.between(
                lastMentioned, LocalDateTime.now()).toDays();

        if (daysSinceLastMention <= 7) {
            return 0.25;
        }
        if (daysSinceLastMention <= 30) {
            return 0.15;
        }
        if (daysSinceLastMention <= 90) {
            return 0.10;
        }
        return 0.05;
    }

    private double calculateEmotionalScore() {
        return emotionalIntensity * 0.15;
    }

    private double calculateSourceScore() {
        return switch (source != null ? source : "") {
            case "explicit_statement" -> 0.25;
            case "observation" -> 0.15;
            case "inference" -> 0.10;
            default -> 0.05;
        };
    }

    private double calculateConsistencyScore() {
        if (mentionCount <= 1) {
            return 0.0;
        }
        return 0.10;
    }

    private ConfidenceLevel determineLevel() {
        if (confidence >= ConfidenceLevel.HIGH.getThreshold()) {
            return ConfidenceLevel.HIGH;
        } else if (confidence >= ConfidenceLevel.MEDIUM.getThreshold()) {
            return ConfidenceLevel.MEDIUM;
        } else {
            return ConfidenceLevel.LOW;
        }
    }
}
