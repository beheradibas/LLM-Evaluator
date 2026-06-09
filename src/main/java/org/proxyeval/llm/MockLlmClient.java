package org.proxyeval.llm;

public class MockLlmClient implements LlmClient {
    private final String name;

    public MockLlmClient(String name) {
        this.name = name;
    }

    @Override
    public String answer(String query) {
        return name + " mock answer: " + query;
    }
}
