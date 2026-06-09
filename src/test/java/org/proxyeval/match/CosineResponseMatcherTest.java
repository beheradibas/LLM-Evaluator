package org.proxyeval.match;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CosineResponseMatcherTest {
    private final CosineResponseMatcher matcher = new CosineResponseMatcher(0.90);

    @Test
    void matchesEquivalentTextIgnoringCaseAndPunctuation() {
        assertThat(matcher.compare("Paris is France capital.", "paris is france capital").matched())
                .isTrue();
    }

    @Test
    void rejectsDifferentText() {
        assertThat(matcher.compare("Paris is the capital of France", "Tokyo is in Japan").matched())
                .isFalse();
    }
}
