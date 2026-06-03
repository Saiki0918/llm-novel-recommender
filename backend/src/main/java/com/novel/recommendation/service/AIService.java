package com.novel.recommendation.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AIService {

    @Value("${qwen.api.key}")
    private String apiKey;

    @Value("${qwen.api.url:https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    // 记录上次成功的result_format，默认用message，加volatile防止多线程问题
    private volatile String lastSuccessfulFormat = "message";

    public AIService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 分析小说的语义内容，生成内容摘要和主题标签
     * @param novelContent 小说内容
     * @return 语义分析结果
     */
    public String analyzeNovelContent(String novelContent) {
        String prompt = "请分析以下小说内容的主题、风格和主要元素，并提供一个简洁的内容摘要和相关主题标签：\n" + novelContent;
        return callQwenAPI(prompt);
    }

    /**
     * 比较两篇小说的相似性
     * @param novel1Content 第一篇小说内容
     * @param novel2Content 第二篇小说内容
     * @return 相似性分析结果
     */
    public double compareNovelSimilarity(String novel1Content, String novel2Content) {
        String prompt = "请比较以下两篇小说内容的相似性，从主题、风格、情节、人物等方面进行分析，并以0-100的分数返回相似性，仅返回数字，不要其他内容：\n第一篇：" + novel1Content + "\n第二篇：" + novel2Content;
        String response = callQwenAPI(prompt);
        try {
            return Double.parseDouble(response.trim()) / 100.0;
        } catch (NumberFormatException e) {
            return 0.5; // 默认相似性为0.5
        }
    }

    /**
     * 根据用户喜欢的小说，判断候选小说是否符合用户偏好
     * @param userPreference 用户喜欢的小说描述（合并后的）
     * @param candidateNovelContent 候选小说内容
     * @return 包含分数和解释的Map
     */
    public Map<String, Object> compareUserPreferenceWithNovel(String userPreference, String candidateNovelContent) {
        String prompt = "请仔细阅读以下【您喜欢的小说】，全面分析它们的共同特点、题材、风格、主题，然后基于这些特点分析候选小说。\n\n" +
                "【您喜欢的小说】\n" + userPreference + 
                "\n\n【候选小说】\n" + candidateNovelContent +
                "\n\n重要要求：\n" +
                "1. 必须全面参考您喜欢的所有小说，不要只关注某一本小说的特点\n" +
                "2. 分析时要综合考虑所有喜欢的小说的共同风格、题材、主题元素\n" +
                "3. 找到候选小说与您整体喜好的契合点，而不是与单本小说的相似性\n" +
                "4. 用亲切的语气，称呼使用'您'\n\n" +
                "请按以下格式回答，不要有其他内容：\n" +
                "分数: 0-100之间的整数\n" +
                "理由: 50-100字，说明这本小说与您整体阅读喜好的契合之处";
        
        String response = callQwenAPI(prompt);
        
        Map<String, Object> result = new HashMap<>();
        double score = 0.5;
        String explanation = "风格主题相似，值得一读";
        
        try {
            String[] lines = response.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("分数:")) {
                    String scoreStr = line.substring("分数:".length()).trim().replaceAll("[^0-9]", "");
                    if (!scoreStr.isEmpty()) {
                        score = Double.parseDouble(scoreStr) / 100.0;
                    }
                } else if (line.startsWith("理由:")) {
                    explanation = line.substring("理由:".length()).trim();
                }
            }
        } catch (Exception e) {
            // 解析失败，使用默认值
        }
        
        result.put("score", score);
        result.put("explanation", explanation);
        return result;
    }

    /**
     * 调用Qwen大模型API（限制输出token数量）
     * @param prompt 提示词
     * @param maxOutputTokens 最大输出token数
     * @return API响应内容
     */
    private String callQwenAPIWithLimitedOutput(String prompt, int maxOutputTokens) {
        // 先用上次成功的格式
        String result = callWithFormat(prompt, maxOutputTokens, lastSuccessfulFormat);
        if (result != null && !result.isEmpty()) {
            return result;
        }
        
        // 如果上次成功的格式失败，再尝试另一种
        String otherFormat = "message".equals(lastSuccessfulFormat) ? "text" : "message";
        result = callWithFormat(prompt, maxOutputTokens, otherFormat);
        
        // 如果另一种成功了，更新记录
        if (result != null && !result.isEmpty()) {
            lastSuccessfulFormat = otherFormat;
        }
        
        return result;
    }
    
    /**
     * 用指定的result_format调用API
     */
    private String callWithFormat(String prompt, int maxOutputTokens, String resultFormat) {
        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "qwen3.6-plus");
        
        Map<String, Object> input = new HashMap<>();
        List<Map<String, String>> messages = new ArrayList<>();
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        
        messages.add(message);
        input.put("messages", messages);
        
        requestBody.put("input", input);
        
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("result_format", resultFormat);
        parameters.put("temperature", 0.3);
        parameters.put("top_p", 0.8);
        parameters.put("max_tokens", maxOutputTokens);
        parameters.put("enable_thinking", false);
        
        requestBody.put("parameters", parameters);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        long startTime = System.currentTimeMillis();

        try {
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            long endTime = System.currentTimeMillis();
            System.out.println("大模型调用成功（result_format=" + resultFormat + "），耗时: " + (endTime - startTime) + "ms");

            // 解析响应
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode output = root.path("output");
            
            // 先尝试用choices格式
            JsonNode choices = output.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                return choices.get(0).path("message").path("content").asText();
            }
            
            // 如果没有choices，尝试用text格式
            JsonNode text = output.path("text");
            if (text != null && !text.isMissingNode()) {
                return text.asText();
            }
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            System.out.println("大模型调用失败（result_format=" + resultFormat + "），耗时: " + (endTime - startTime) + "ms，错误: " + e.getMessage());
        }

        return "";
    }

    /**
     * 基于用户阅读历史和小说内容生成个性化推荐理由
     * @param userHistory 用户阅读历史（小说内容列表）
     * @param novelContent 当前小说内容
     * @return 个性化推荐理由
     */
    public String generatePersonalizedReason(List<String> userHistory, String novelContent) {
        StringBuilder historyText = new StringBuilder();
        for (int i = 0; i < userHistory.size(); i++) {
            historyText.append("历史阅读")
                    .append(i + 1)
                    .append(":")
                    .append(userHistory.get(i))
                    .append("\n");
        }

        String prompt = "基于以下用户阅读历史和当前小说内容，生成一个个性化的推荐理由，说明为什么当前小说适合该用户阅读：\n用户阅读历史：\n" + historyText + "\n当前小说内容：\n" + novelContent;
        return callQwenAPI(prompt);
    }

    /**
     * 基于用户信息、历史阅读和小说信息生成个性化推荐理由
     * @param username 用户名
     * @param preferredTags 用户偏好标签
     * @param userHistory 用户历史阅读
     * @param novelTitle 小说标题
     * @param novelAuthor 小说作者
     * @param novelTags 小说标签
     * @param novelSummary 小说简介
     * @return 个性化推荐理由
     */
    public String generateRecommendationReason(String username, String preferredTags, String userHistory,
                                             String novelTitle, String novelAuthor, String novelTags, String novelSummary) {
        String prompt = "您的信息：\n" +
                "用户名：" + username + "\n" +
                "您喜欢的标签：" + preferredTags + "\n" +
                "您的阅读历史：" + userHistory + "\n" +
                "\n推荐给您的小说：\n" +
                "书名：" + novelTitle + "\n" +
                "作者：" + novelAuthor + "\n" +
                "标签：" + novelTags + "\n" +
                "简介：" + novelSummary + "\n" +
                "\n请基于以上信息，生成一段真诚、友好的个性化推荐理由，说明为什么这本小说特别适合您。" +
                "要求：\n" +
                "1. 称呼统一使用'您'，不要使用'用户'这样的称呼\n" +
                "2. 语气要亲切自然，像朋友推荐一样\n" +
                "3. 突出这本小说与您兴趣的匹配点\n" +
                "4. 100-200字之间，简洁明了\n" +
                "5. 直接给出推荐理由，不要加额外的开场白或客套话";
        return callQwenAPI(prompt);
    }

    /**
     * 调用Qwen大模型API
     * @param prompt 提示词
     * @return API响应内容
     */
    private String callQwenAPI(String prompt) {
        // 先用上次成功的格式
        String result = callWithFormat(prompt, 500, lastSuccessfulFormat);
        if (result != null && !result.isEmpty()) {
            return result;
        }
        
        // 如果上次成功的格式失败，再尝试另一种
        String otherFormat = "message".equals(lastSuccessfulFormat) ? "text" : "message";
        result = callWithFormat(prompt, 500, otherFormat);
        
        // 如果另一种成功了，更新记录
        if (result != null && !result.isEmpty()) {
            lastSuccessfulFormat = otherFormat;
        }
        
        return result;
    }
}
