package org.proxyeval.llm;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LlmConfigurationTest {
    @Test
    void wiresOpenAiAsPrimaryAndLlamaAsCandidate() {
        LlmConfiguration configuration = new LlmConfiguration();
        LlmClient primary = configuration.primaryLlm("https://example.com", "key", "open-ai", 100);
        LlmClient candidate = configuration.candidateLlm("https://example.com", "key", "llama", 100);

        assertThat(primary).isInstanceOf(OpenAiLlmClient.class);
        assertThat(candidate).isInstanceOf(LlamaLlmClient.class);
    }
}
