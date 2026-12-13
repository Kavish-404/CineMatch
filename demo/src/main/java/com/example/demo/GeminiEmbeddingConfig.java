package com.example.demo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingOptions;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Provides a primary {@link EmbeddingModel} backed by Spring's
 * {@link RestClient}
 * so Gemini's OpenAI-compatible {@code /embeddings} endpoint works without
 * failing
 * when optional OpenAI fields such as {@code usage} are omitted in the
 * response.
 */
@Configuration
public class GeminiEmbeddingConfig {

    @Bean
    @Primary
    public EmbeddingModel geminiCompatibleEmbeddingModel(
            @Value("${spring.ai.openai.api-key}") String apiKey,
            @Value("${spring.ai.openai.base-url}") String baseUrl,
            @Value("${spring.ai.openai.embedding.model:gemini-embedding-001}") String defaultModel,
            JsonMapper jsonMapper) {

        String embeddingsUrl = baseUrl.replaceAll("/+$", "") + "/embeddings";
        RestClient restClient = RestClient.create();

        return new EmbeddingModel() {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {
                EmbeddingOptions options = request.getOptions();
                String model = (options != null && options.getModel() != null && !options.getModel().isBlank())
                        ? options.getModel()
                        : defaultModel;

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("model", model);
                payload.put("input", request.getInstructions());
                if (options != null && options.getDimensions() != null) {
                    payload.put("dimensions", options.getDimensions());
                }

                String responseBody = restClient.post()
                        .uri(embeddingsUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + apiKey)
                        .body(payload)
                        .retrieve()
                        .body(String.class);

                JsonNode root = jsonMapper.readTree(responseBody);
                JsonNode dataNode = root.path("data");
                List<Embedding> embeddings = new ArrayList<>(dataNode.size());

                for (int i = 0; i < dataNode.size(); i++) {
                    JsonNode item = dataNode.get(i);
                    JsonNode vectorNode = item.path("embedding");
                    float[] vector = new float[vectorNode.size()];
                    for (int j = 0; j < vectorNode.size(); j++) {
                        vector[j] = vectorNode.get(j).floatValue();
                    }
                    int index = item.has("index") ? item.get("index").asInt() : i;
                    embeddings.add(new Embedding(vector, index));
                }

                return new EmbeddingResponse(embeddings);
            }

            @Override
            public float[] embed(Document document) {
                return embed(getEmbeddingContent(document));
            }
        };
    }
}
