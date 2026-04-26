package com.yupi.yuaiagent.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yupi.yuaiagent.model.PreferenceItem;
import com.yupi.yuaiagent.model.UserProfile;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class ConfidenceAnalyzer {

    private final ChatClient chatClient;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public ConfidenceAnalyzer(ChatModel dashscopeChatModel) {
        this.chatClient = ChatClient.builder(dashscopeChatModel).build();
    }

    /**
     * 分析文本中表达的置信度
     */
    public ConfidenceAnalysisResult analyzeConfidence(String text) {
        ConfidenceAnalysisResult result = new ConfidenceAnalysisResult();

        result.setExpressionClarity(analyzeExpressionClarity(text));
        result.setEmotionalIntensity(analyzeEmotionalIntensity(text));
        result.setCertaintyLevel(analyzeCertaintyLevel(text));
        result.setSourceType(determineSourceType(text));

        return result;
    }

    /**
     * 分析表达清晰度
     */
    private double analyzeExpressionClarity(String text) {
        double score = 0.5;

        List<String> explicitPatterns = Arrays.asList(
                "我喜欢", "我讨厌", "我认为", "我觉得", "我想要",
                "我总是", "我经常", "我希望", "我偏好", "我更愿意"
        );

        List<String> implicitPatterns = Arrays.asList(
                "可能", "也许", "或许", "好像", "似乎",
                "有时候", "偶尔", "大概", "差不多"
        );

        for (String pattern : explicitPatterns) {
            if (text.contains(pattern)) {
                score += 0.15;
            }
        }

        for (String pattern : implicitPatterns) {
            if (text.contains(pattern)) {
                score -= 0.1;
            }
        }

        return Math.min(1.0, Math.max(0.0, score));
    }

    /**
     * 分析情感强度
     */
    private double analyzeEmotionalIntensity(String text) {
        double score = 0.3;

        List<String> strongEmotionWords = Arrays.asList(
                "非常", "特别", "极其", "太", "超级", "真的",
                "爱", "恨", "喜欢", "讨厌", "重要", "必须"
        );

        List<String> punctuationMarks = Arrays.asList("!", "！", "...", "。。。");

        for (String word : strongEmotionWords) {
            if (text.contains(word)) {
                score += 0.1;
            }
        }

        for (String mark : punctuationMarks) {
            if (text.contains(mark)) {
                score += 0.05;
            }
        }

        if (text.length() > 50) {
            score += 0.1;
        }

        return Math.min(1.0, Math.max(0.0, score));
    }

    /**
     * 分析确定性程度
     */
    private double analyzeCertaintyLevel(String text) {
        String certaintyPrompt = """
                分析以下文本表达的确定性程度，返回0-1之间的数值：
                - 1.0: 非常确定（如"我肯定"、"绝对"）
                - 0.7-0.9: 比较确定（如"我认为"、"我觉得"）
                - 0.4-0.6: 一般确定（如"可能"、"也许"）
                - 0.1-0.3: 不太确定（如"好像"、"似乎"）
                
                文本: {text}
                
                只返回数字，不要有其他文字。
                """;

        try {
            String response = chatClient.prompt()
                    .user(certaintyPrompt.replace("{text}", text))
                    .call()
                    .content()
                    .trim();

            Pattern pattern = Pattern.compile("(\\d+\\.?\\d*)");
            Matcher matcher = pattern.matcher(response);

            if (matcher.find()) {
                double certainty = Double.parseDouble(matcher.group(1));
                return Math.min(1.0, Math.max(0.0, certainty));
            }
        } catch (Exception e) {
            log.warn("Failed to analyze certainty level", e);
        }

        return 0.5;
    }

    /**
     * 判断信息来源类型
     */
    private String determineSourceType(String text) {
        if (text.matches(".*(我喜欢|我讨厌|我认为|我觉得|我想要).*")) {
            return "explicit_statement";
        } else if (text.matches(".*(我看到|我发现|我注意到).*")) {
            return "observation";
        } else {
            return "inference";
        }
    }

    /**
     * 更新偏好项的置信度
     */
    public void updatePreferenceConfidence(UserProfile profile, String key, Object value,
                                           String contextText) {
        PreferenceItem item = profile.getPreferences().get(key);

        if (item == null) {
            item = createNewPreferenceItem(key, value);
        }

        ConfidenceAnalysisResult analysis = analyzeConfidence(contextText);

        item.setMentionCount(item.getMentionCount() + 1);
        item.setLastMentioned(LocalDateTime.now());
        if (item.getFirstMentioned() == null) {
            item.setFirstMentioned(LocalDateTime.now());
        }

        item.setEmotionalIntensity(analysis.getEmotionalIntensity());
        item.setSource(analysis.getSourceType());

        checkForContradictions(profile, key, value);

        item.updateConfidence();

        profile.getPreferences().put(key, item);

        log.info("Updated preference '{}' confidence: {} (level: {})",
                key, item.getConfidence(), item.getLevel());
    }

    /**
     * 创建新的偏好项
     */
    private PreferenceItem createNewPreferenceItem(String key, Object value) {
        PreferenceItem item = new PreferenceItem();
        item.setKey(key);
        item.setValue(value);
        item.setMentionCount(0);
        item.setConfidence(0.0);
        return item;
    }

    /**
     * 检查是否有矛盾信息
     */
    private void checkForContradictions(UserProfile profile, String key, Object newValue) {
        PreferenceItem existingItem = profile.getPreferences().get(key);

        if (existingItem != null && !Objects.equals(existingItem.getValue(), newValue)) {
            existingItem.setContradicted(true);
            log.warn("Contradiction detected for preference '{}': old={}, new={}",
                    key, existingItem.getValue(), newValue);
        }
    }

    /**
     * 获取高置信度偏好列表
     */
    public List<PreferenceItem> getHighConfidencePreferences(UserProfile profile) {
        return profile.getPreferences().values().stream()
                .filter(item -> item.getLevel() == PreferenceItem.ConfidenceLevel.HIGH)
                .sorted((a, b) -> Double.compare(b.getConfidence(), a.getConfidence()))
                .toList();
    }

    /**
     * 过滤低置信度偏好
     */
    public Map<String, Object> filterLowConfidencePreferences(UserProfile profile, double threshold) {
        Map<String, Object> filtered = new HashMap<>();

        for (Map.Entry<String, PreferenceItem> entry : profile.getPreferences().entrySet()) {
            if (entry.getValue().getConfidence() >= threshold) {
                filtered.put(entry.getKey(), entry.getValue().getValue());
            }
        }

        return filtered;
    }

    @Data
    public static class ConfidenceAnalysisResult {
        private double expressionClarity;
        private double emotionalIntensity;
        private double certaintyLevel;
        private String sourceType;
    }
}
