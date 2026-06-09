package org.proxyeval.llm;

public class LlamaLlmClient extends RealLlmClient {
    public LlamaLlmClient(String baseUrl, String apiKey, String model, int maxTokens) {
        super(baseUrl, apiKey, model, maxTokens);
    }
}
