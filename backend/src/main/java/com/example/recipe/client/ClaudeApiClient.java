package com.example.recipe.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClaudeApiClient {

    private final WebClient claudeWebClient;
    private final ObjectMapper objectMapper;

    @Value("${claude.api.key}")
    private String apiKey;

    @Value("${claude.api.model}")
    private String model;

    @Value("${claude.api.max-tokens}")
    private int maxTokens;

    @Value("${claude.api.version}")
    private String apiVersion;

    private static final int GENERATE_COUNT = 5;

    public List<RecipeData> generateRecipes(
            String keyword,
            List<String> ingredients,
            Long categoryId) {

        String prompt = buildPrompt(keyword, ingredients, categoryId);
        log.debug("Calling Claude API with prompt length: {}", prompt.length());

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "messages", List.of(Map.of("role", "user", "content", prompt)));

        String responseText = claudeWebClient.post()
                .uri("/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", apiVersion)
                .header("content-type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(json -> json.path("content").get(0).path("text").asText())
                .block();

        return parseRecipes(responseText);
    }

    private String buildPrompt(String keyword, List<String> ingredients, Long categoryId) {
        StringBuilder sb = new StringBuilder();
        sb.append("日本語で").append(GENERATE_COUNT).append("件のレシピをJSON配列で生成してください。\n\n");

        if (keyword != null && !keyword.isBlank()) {
            sb.append("レシピ名: ").append(keyword).append("\n");
        }
        if (!ingredients.isEmpty()) {
            sb.append("使用食材: ").append(String.join("、", ingredients)).append("\n");
        }
        if (categoryId != null) {
            sb.append("カテゴリID: ").append(categoryId)
              .append(" (1=和食, 2=洋食, 3=中華, 4=デザート, 5=その他)\n");
        }

        sb.append("""

                以下のJSON形式のみで出力してください（説明文不要）:
                [
                  {
                    "title": "レシピ名",
                    "category_id": 1,
                    "difficulty_id": 1,
                    "duration_min": 30,
                    "description": "レシピの説明（100文字程度）",
                    "ingredients": [
                      {"name": "食材名", "amount": "量（例: 200g）"}
                    ],
                    "steps": [
                      {"step_order": 1, "description": "手順の説明"}
                    ]
                  }
                ]
                difficulty_id: 1=初級, 2=中級, 3=上級
                JSONのみ出力し、他のテキストを含めないこと。
                """);

        return sb.toString();
    }

    private List<RecipeData> parseRecipes(String responseText) {
        try {
            String json = extractJson(responseText);
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Failed to parse Claude API response: {}", responseText, e);
            return List.of();
        }
    }

    private String extractJson(String text) {
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start >= 0 && end >= 0) {
            return text.substring(start, end + 1);
        }
        return text;
    }
}
