package com.example.coursellm.service;

import com.example.coursellm.domain.Message;
import com.example.coursellm.domain.MessageRole;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LlmService {

    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${llm.provider:openai}")
    private String provider;

    @Value("${llm.openai.apiKey:}")
    private String openaiApiKey;

    @Value("${llm.openai.model:gpt-4o-mini}")
    private String openaiModel;

    @Value("${llm.mockWhenNoKey:true}")
    private boolean mockWhenNoKey;

    public String generateAssistantReply(String systemPrompt, List<Message> history, String userInput) {
        if ("openai".equalsIgnoreCase(provider)) {
            if (openaiApiKey == null || openaiApiKey.isBlank()) {
                if (mockWhenNoKey) {
                    return mockReply(systemPrompt, history, userInput);
                }
                return "LLM 未配置可用的 API Key，请联系管理员。";
            }
            try {
                return callOpenAi(systemPrompt, history, userInput);
            } catch (IOException e) {
                if (mockWhenNoKey) {
                    return mockReply(systemPrompt, history, userInput) + "\n\n[提示] OpenAI 调用失败，使用了本地模拟响应。";
                }
                return "调用 LLM 失败：" + e.getMessage();
            }
        }
        return "不支持的 LLM 提供方: " + provider;
    }

    private String callOpenAi(String systemPrompt, List<Message> history, String userInput) throws IOException {
        List<Map<String, String>> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            Map<String, String> sys = new HashMap<>();
            sys.put("role", "system");
            sys.put("content", systemPrompt);
            messages.add(sys);
        }
        for (Message m : history) {
            Map<String, String> msg = new HashMap<>();
            msg.put("role", mapRole(m.getRole()));
            msg.put("content", m.getContent());
            messages.add(msg);
        }
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userInput);
        messages.add(userMsg);

        Map<String, Object> payload = new HashMap<>();
        payload.put("model", openaiModel);
        payload.put("messages", messages);
        payload.put("temperature", 0.3);

        String json = objectMapper.writeValueAsString(payload);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer " + openaiApiKey)
            .post(body)
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("OpenAI API error: " + response.code() + " - " + (response.body() != null ? response.body().string() : ""));
            }
            String responseBody = response.body() != null ? response.body().string() : "";
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode msg = choices.get(0).path("message").path("content");
                if (!msg.isMissingNode()) {
                    return msg.asText();
                }
            }
            return "LLM 未返回有效内容。";
        }
    }

    private String mapRole(MessageRole role) {
        return switch (role) {
            case USER -> "user";
            case ASSISTANT -> "assistant";
            case SYSTEM -> "system";
        };
    }

    private String mockReply(String systemPrompt, List<Message> history, String userInput) {
        String lastThree = history.stream()
            .skip(Math.max(0, history.size() - 3))
            .map(Message::getContent)
            .collect(Collectors.joining(" | "));
        return "【模拟回答】你问到：" + userInput + "\n" +
            "系统上下文提示：" + (systemPrompt == null ? "(无)" : systemPrompt.substring(0, Math.min(systemPrompt.length(), 120))) + "\n" +
            "最近上下文：" + (lastThree.isBlank() ? "(无)" : lastThree) + "\n" +
            "时间：" + LocalDateTime.now();
    }
}


