package com.yupi.yuaiagent.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yupi.yuaiagent.model.PreferenceItem;
import com.yupi.yuaiagent.model.UserProfile;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserProfileService {

    private static final String PROFILE_DIR = System.getProperty("user.dir") + "/tmp/user-profiles";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final ChatClient chatClient;
    private final Map<String, UserProfile> profileCache = new ConcurrentHashMap<>();
    @Resource
    private ConfidenceAnalyzer confidenceAnalyzer;

    public UserProfileService(ChatModel dashscopeChatModel) {
        this.chatClient = ChatClient.builder(dashscopeChatModel).build();
        initializeProfileDirectory();
    }

    private void initializeProfileDirectory() {
        try {
            Files.createDirectories(Paths.get(PROFILE_DIR));
        } catch (IOException e) {
            log.error("Failed to create profile directory", e);
        }
    }

    /**
     * 获取用户画像
     */
    public UserProfile getUserProfile(String userId) {
        if (profileCache.containsKey(userId)) {
            return profileCache.get(userId);
        }

        UserProfile profile = loadProfileFromFile(userId);
        if (profile == null) {
            profile = createNewProfile(userId);
        }

        profileCache.put(userId, profile);
        return profile;
    }

    /**
     * 从对话中提取并更新用户偏好
     */
//    public void extractAndUpdatePreferences(String userId, String userMessage, String aiResponse) {
//        UserProfile profile = getUserProfile(userId);
//
//        try {
//            Map<String, Object> extractedInfo = extractPreferences(userMessage, aiResponse);
//
//            updateProfileFromExtraction(profile, extractedInfo);
//
//            addInteractionRecord(profile, userMessage, extractedInfo);
//
//            profile.setLastUpdateTime(LocalDateTime.now());
//
//            saveProfileToFile(profile);
//
//            log.info("Updated profile for user: {}, extracted: {}", userId, extractedInfo.keySet());
//
//        } catch (Exception e) {
//            log.error("Failed to extract preferences for user: {}", userId, e);
//        }
//    }
    public void extractAndUpdatePreferences(String userId, String userMessage, String aiResponse) {
        UserProfile profile = getUserProfile(userId);

        try {
            Map<String, Object> extractedInfo = extractPreferences(userMessage, aiResponse);

            for (Map.Entry<String, Object> entry : extractedInfo.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                confidenceAnalyzer.updatePreferenceConfidence(
                        profile, key, value, userMessage
                );
            }

            updateProfileFromExtraction(profile, extractedInfo);

            addInteractionRecord(profile, userMessage, extractedInfo);

            profile.setLastUpdateTime(LocalDateTime.now());

            saveProfileToFile(profile);

            log.info("Updated profile for user: {}, extracted: {}", userId, extractedInfo.keySet());

        } catch (Exception e) {
            log.error("Failed to extract preferences for user: {}", userId, e);
        }
    }
    /**
     * 根据提取的信息更新用户画像
     */
    private void updateProfileFromExtraction(UserProfile profile, Map<String, Object> extractedInfo) {
        if (extractedInfo.containsKey("relationshipStatus") && extractedInfo.get("relationshipStatus") != null) {
            try {
                String status = extractedInfo.get("relationshipStatus").toString().toUpperCase();
                profile.setRelationshipStatus(UserProfile.RelationshipStatus.valueOf(status));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid relationship status: {}", extractedInfo.get("relationshipStatus"));
            }
        }

        if (extractedInfo.containsKey("interests") && extractedInfo.get("interests") instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> interests = (List<String>) extractedInfo.get("interests");
            profile.getInterests().addAll(interests);
            profile.setInterests(new ArrayList<>(new HashSet<>(profile.getInterests())));
        }

        if (extractedInfo.containsKey("communicationStyle") && extractedInfo.get("communicationStyle") != null) {
            try {
                String style = extractedInfo.get("communicationStyle").toString().toUpperCase();
                profile.setCommunicationStyle(UserProfile.CommunicationStyle.valueOf(style));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid communication style: {}", extractedInfo.get("communicationStyle"));
            }
        }

        if (extractedInfo.containsKey("keyIssues") && extractedInfo.get("keyIssues") instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> issues = (List<String>) extractedInfo.get("keyIssues");
            profile.getKeyIssues().addAll(issues);
            profile.setKeyIssues(new ArrayList<>(new HashSet<>(profile.getKeyIssues())));
        }
    }
    /**
     * 获取用户偏好的上下文提示词
     */
    public String getUserContextPrompt(String userId) {
        UserProfile profile = getUserProfile(userId);

        StringBuilder context = new StringBuilder();
        context.append("【用户历史信息】\n");

        if (profile.getRelationshipStatus() != null) {
            context.append("- 情感状态: ").append(profile.getRelationshipStatus().getDescription()).append("\n");
        }

        if (!profile.getInterests().isEmpty()) {
            context.append("- 兴趣爱好: ").append(String.join(", ", profile.getInterests())).append("\n");
        }

        if (profile.getCommunicationStyle() != null) {
            context.append("- 沟通风格: ").append(profile.getCommunicationStyle().getDescription()).append("\n");
        }

        if (!profile.getKeyIssues().isEmpty()) {
            context.append("- 历史问题: ").append(String.join(", ", profile.getKeyIssues())).append("\n");
        }

        List<PreferenceItem> highConfPrefs = confidenceAnalyzer.getHighConfidencePreferences(profile);
        if (!highConfPrefs.isEmpty()) {
            context.append("- 高置信度偏好:\n");
            for (PreferenceItem pref : highConfPrefs) {
                context.append(String.format("  * %s: %s (置信度: %.2f)\n",
                        pref.getKey(), pref.getValue(), pref.getConfidence()));
            }
        }

        if (!profile.getInteractionHistory().isEmpty()) {
            List<UserProfile.InteractionRecord> recentRecords =
                    profile.getInteractionHistory().subList(
                            Math.max(0, profile.getInteractionHistory().size() - 5),
                            profile.getInteractionHistory().size()
                    );
            context.append("- 最近交互:\n");
            for (UserProfile.InteractionRecord record : recentRecords) {
                context.append("  * ").append(record.getTimestamp().toLocalDate())
                        .append(": ").append(record.getTopic())
                        .append(" (").append(record.getSentiment()).append(")\n");
            }
        }

        return context.toString();
    }

    public Map<String, Object> getReliablePreferences(String userId) {
        UserProfile profile = getUserProfile(userId);
        return confidenceAnalyzer.filterLowConfidencePreferences(profile, 0.6);
    }
    /**
     * 使用 AI 从对话中提取关键信息
     */
    private Map<String, Object> extractPreferences(String userMessage, String aiResponse) {
        String extractionPrompt = """
                你是用户画像分析专家。从以下对话中提取用户的关键信息和偏好。
                
                用户消息: {userMessage}
                
                请提取以下信息（如果没有相关信息则返回null）:
                1. relationshipStatus: 用户的情感状态（SINGLE/DATING/MARRIED）
                2. interests: 用户的兴趣爱好列表
                3. communicationStyle: 用户的沟通风格（DIRECT/GENTLE/ANALYTICAL/EMOTIONAL）
                4. keyIssues: 用户提到的核心问题或困扰
                5. preferences: 其他偏好设置（如喜欢的约会方式、价值观等）
                
                以JSON格式返回，例如:
                {
                  "relationshipStatus": "DATING",
                  "interests": ["旅行", "电影"],
                  "communicationStyle": "GENTLE",
                  "keyIssues": ["沟通不畅"],
                  "preferences": {"preferredContactTime": "晚上"}
                }
                
                只返回JSON，不要有其他文字。
                """;

        String prompt = extractionPrompt
                .replace("{userMessage}", userMessage);

        try {
            String jsonResponse = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            Map<String, Object> result = objectMapper.readValue(
                    jsonResponse,
                    new TypeReference<Map<String, Object>>() {}
            );

            log.debug("Extracted preferences: {}", result);
            return result;

        } catch (Exception e) {
            log.error("Failed to parse extracted preferences", e);
            return Collections.emptyMap();
        }
    }

    /**
     * 根据提取的信息更新用户画像
     */
//    private void updateProfileFromExtraction(UserProfile profile, Map<String, Object> extractedInfo) {
//        if (extractedInfo.containsKey("relationshipStatus") && extractedInfo.get("relationshipStatus") != null) {
//            try {
//                String status = extractedInfo.get("relationshipStatus").toString().toUpperCase();
//                profile.setRelationshipStatus(UserProfile.RelationshipStatus.valueOf(status));
//            } catch (IllegalArgumentException e) {
//                log.warn("Invalid relationship status: {}", extractedInfo.get("relationshipStatus"));
//            }
//        }
//
//        if (extractedInfo.containsKey("interests") && extractedInfo.get("interests") instanceof List) {
//            @SuppressWarnings("unchecked")
//            List<String> interests = (List<String>) extractedInfo.get("interests");
//            profile.getInterests().addAll(interests);
//            profile.setInterests(new ArrayList<>(new HashSet<>(profile.getInterests())));
//        }
//
//        if (extractedInfo.containsKey("communicationStyle") && extractedInfo.get("communicationStyle") != null) {
//            try {
//                String style = extractedInfo.get("communicationStyle").toString().toUpperCase();
//                profile.setCommunicationStyle(UserProfile.CommunicationStyle.valueOf(style));
//            } catch (IllegalArgumentException e) {
//                log.warn("Invalid communication style: {}", extractedInfo.get("communicationStyle"));
//            }
//        }
//
//        if (extractedInfo.containsKey("keyIssues") && extractedInfo.get("keyIssues") instanceof List) {
//            @SuppressWarnings("unchecked")
//            List<String> issues = (List<String>) extractedInfo.get("keyIssues");
//            profile.getKeyIssues().addAll(issues);
//            profile.setKeyIssues(new ArrayList<>(new HashSet<>(profile.getKeyIssues())));
//        }
//
//        if (extractedInfo.containsKey("preferences") && extractedInfo.get("preferences") instanceof Map) {
//            @SuppressWarnings("unchecked")
//            Map<String, Object> prefs = (Map<String, Object>) extractedInfo.get("preferences");
//            profile.getPreferences().putAll(prefs);
//        }
//    }

    /**
     * 添加交互记录
     */
    private void addInteractionRecord(UserProfile profile, String userMessage, Map<String, Object> extractedInfo) {
        UserProfile.InteractionRecord record = new UserProfile.InteractionRecord();
        record.setTimestamp(LocalDateTime.now());
        record.setTopic(extractTopic(userMessage));
        record.setSentiment(analyzeSentiment(userMessage));
        record.setExtractedPreferences(new ArrayList<>(extractedInfo.keySet()));
        record.setSummary(generateSummary(userMessage, extractedInfo));

        profile.getInteractionHistory().add(record);

        if (profile.getInteractionHistory().size() > 50) {
            profile.getInteractionHistory().remove(0);
        }
    }

    /**
     * 提取话题
     */
    private String extractTopic(String message) {
        String topicPrompt = """
                用不超过10个字概括以下消息的主题:
                {message}
                """;

        try {
            return chatClient.prompt()
                    .user(topicPrompt.replace("{message}", message))
                    .call()
                    .content()
                    .trim();
        } catch (Exception e) {
            return message.substring(0, Math.min(20, message.length()));
        }
    }

    /**
     * 分析情感倾向
     */
    private String analyzeSentiment(String message) {
        String sentimentPrompt = """
                判断以下消息的情感倾向，只返回一个词: POSITIVE/NEGATIVE/NEUTRAL
                消息: {message}
                """;

        try {
            return chatClient.prompt()
                    .user(sentimentPrompt.replace("{message}", message))
                    .call()
                    .content()
                    .trim();
        } catch (Exception e) {
            return "NEUTRAL";
        }
    }

    /**
     * 生成交互摘要
     */
    private String generateSummary(String message, Map<String, Object> extractedInfo) {
        return String.format("提取到 %d 个偏好项: %s",
                extractedInfo.size(),
                String.join(", ", extractedInfo.keySet()));
    }

    /**
     * 创建新用户画像
     */
    private UserProfile createNewProfile(String userId) {
        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        profile.setCreatedAt(LocalDateTime.now());
        profile.setLastUpdateTime(LocalDateTime.now());
        return profile;
    }

    /**
     * 保存画像到文件
     */
    private void saveProfileToFile(UserProfile profile) {
        try {
            String filePath = PROFILE_DIR + "/" + profile.getUserId() + ".json";
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(filePath), profile);
        } catch (IOException e) {
            log.error("Failed to save profile for user: {}", profile.getUserId(), e);
        }
    }

    /**
     * 从文件加载画像
     */
    private UserProfile loadProfileFromFile(String userId) {
        try {
            String filePath = PROFILE_DIR + "/" + userId + ".json";
            File file = new File(filePath);
            if (!file.exists()) {
                return null;
            }
            return objectMapper.readValue(file, UserProfile.class);
        } catch (IOException e) {
            log.error("Failed to load profile for user: {}", userId, e);
            return null;
        }
    }

    /**
     * 获取用户偏好的上下文提示词
     */
//    public String getUserContextPrompt(String userId) {
//        UserProfile profile = getUserProfile(userId);
//
//        StringBuilder context = new StringBuilder();
//        context.append("【用户历史信息】\n");
//
//        if (profile.getRelationshipStatus() != null) {
//            context.append("- 情感状态: ").append(profile.getRelationshipStatus().getDescription()).append("\n");
//        }
//
//        if (!profile.getInterests().isEmpty()) {
//            context.append("- 兴趣爱好: ").append(String.join(", ", profile.getInterests())).append("\n");
//        }
//
//        if (profile.getCommunicationStyle() != null) {
//            context.append("- 沟通风格: ").append(profile.getCommunicationStyle().getDescription()).append("\n");
//        }
//
//        if (!profile.getKeyIssues().isEmpty()) {
//            context.append("- 历史问题: ").append(String.join(", ", profile.getKeyIssues())).append("\n");
//        }
//
//        if (!profile.getPreferences().isEmpty()) {
//            context.append("- 其他偏好: ").append(profile.getPreferences().toString()).append("\n");
//        }
//
//        if (!profile.getInteractionHistory().isEmpty()) {
//            List<UserProfile.InteractionRecord> recentRecords =
//                    profile.getInteractionHistory().subList(
//                            Math.max(0, profile.getInteractionHistory().size() - 5),
//                            profile.getInteractionHistory().size()
//                    );
//            context.append("- 最近交互:\n");
//            for (UserProfile.InteractionRecord record : recentRecords) {
//                context.append("  * ").append(record.getTimestamp().toLocalDate())
//                        .append(": ").append(record.getTopic())
//                        .append(" (").append(record.getSentiment()).append(")\n");
//            }
//        }
//
//        return context.toString();
//    }
    /**
     * 定期总结画像
     */
    public void summarizeUserProfile(String userId) {
        UserProfile profile = getUserProfile(userId);

        String summaryPrompt = """
            基于以下用户交互历史，总结用户的核心特征和偏好:
            {history}
            
            输出简洁的用户画像总结（200字以内）。
            """;

        String history = profile.getInteractionHistory().stream()
                .map(r -> r.getTopic() + ": " + r.getSummary())
                .limit(20)
                .collect(Collectors.joining("\n"));
        PreferenceItem preferenceItem = new PreferenceItem();
        String summary = chatClient.prompt()
                .user(summaryPrompt.replace("{history}", history))
                .call()
                .content();
        preferenceItem.setKey(summary);
        profile.getPreferences().put("profileSummary", preferenceItem);
        saveProfileToFile(profile);
    }

    /**
     * 清理过时的偏好项
     */
    public void cleanupLowConfidencePreferences(UserProfile profile) {
        profile.getPreferences().entrySet().removeIf(entry -> {
            PreferenceItem item = entry.getValue();
            long daysSinceLastMention = Duration.between(
                    item.getLastMentioned(), LocalDateTime.now()).toDays();

            return item.getConfidence() < 0.3 && daysSinceLastMention > 60;
        });
    }

    /**
     * 解决矛盾的偏好项
     */
//    public void resolveConflicts(UserProfile profile) {
//        profile.getPreferences().values().forEach(item -> {
//            if (item.isContradicted() && item.getMentionCount() >= 3) {
//                double recentConfidence = calculateRecentConfidence(item);
//                if (recentConfidence > 0.7) {
//                    item.setContradicted(false);
//                    log.info("Resolved contradiction for: {}", item.getKey());
//                }
//            }
//        });
//    }


}
