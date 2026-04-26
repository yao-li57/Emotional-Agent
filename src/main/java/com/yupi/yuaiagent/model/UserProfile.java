package com.yupi.yuaiagent.model;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author >hn</a>
 */
@Data
public class UserProfile {
    private String userId;

    private RelationshipStatus relationshipStatus;

    private List<String> interests = new ArrayList<>();

    private Map<String, PreferenceItem> preferences = new HashMap<>();

    private List<InteractionRecord> interactionHistory = new ArrayList<>();

    private CommunicationStyle communicationStyle;

    private List<String> keyIssues = new ArrayList<>();

    private LocalDateTime lastUpdateTime;

    private LocalDateTime createdAt;

    public enum RelationshipStatus {
        SINGLE("单身"),
        DATING("恋爱中"),
        MARRIED("已婚");

        private final String description;

        RelationshipStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum CommunicationStyle {
        DIRECT("直接型"),
        GENTLE("温和型"),
        ANALYTICAL("分析型"),
        EMOTIONAL("情感型");

        private final String description;

        CommunicationStyle(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    @Data
    public static class InteractionRecord {
        private LocalDateTime timestamp;
        private String topic;
        private String sentiment;
        private List<String> extractedPreferences;
        private String summary;
    }
}
