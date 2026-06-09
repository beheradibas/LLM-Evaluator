package org.proxyeval.llm;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LlmConfiguration {
    @Bean
    @Qualifier("primaryLlm")
    OpenAiLlmClient primaryLlm(
            @Value("${llm.open-ai.base-url}") String baseUrl,
            @Value("${llm.open-ai.api-key}") String apiKey,
            @Value("${llm.open-ai.model}") String model,
            @Value("${llm.open-ai.max-tokens:100}") int maxTokens) {
        return new OpenAiLlmClient(baseUrl, apiKey, model, maxTokens);
    }

    @Bean
    @Qualifier("candidateLlm")
    LlamaLlmClient candidateLlm(
            @Value("${llm.llama.base-url}") String baseUrl,
            @Value("${llm.llama.api-key}") String apiKey,
            @Value("${llm.llama.model}") String model,
            @Value("${llm.llama.max-tokens:100}") int maxTokens) {
        return new LlamaLlmClient(baseUrl, apiKey, model, maxTokens);
    }
}
