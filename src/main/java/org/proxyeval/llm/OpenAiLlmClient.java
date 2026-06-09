package org.proxyeval.llm;

public class OpenAiLlmClient extends RealLlmClient {
    public OpenAiLlmClient(String baseUrl, String apiKey, String model, int maxTokens) {
        super(baseUrl, apiKey, model, maxTokens);
    }
}
