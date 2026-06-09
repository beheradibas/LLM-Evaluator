package org.proxyeval.match;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class CosineResponseMatcher implements ResponseMatcher {
    private final double threshold;

    public CosineResponseMatcher(@Value("${llm.match-threshold:0.90}") double threshold) {
        this.threshold = threshold;
    }

    @Override
    public MatchResult compare(String primary, String candidate) {
        Map<String, Long> left = frequencies(primary);
        Map<String, Long> right = frequencies(candidate);
        double dot = left.entrySet().stream()
                .mapToDouble(entry -> entry.getValue() * right.getOrDefault(entry.getKey(), 0L))
                .sum();
        double leftMagnitude = Math.sqrt(left.values().stream().mapToDouble(v -> v * v).sum());
        double rightMagnitude = Math.sqrt(right.values().stream().mapToDouble(v -> v * v).sum());
        double similarity = leftMagnitude == 0 || rightMagnitude == 0
                ? (left.equals(right) ? 1.0 : 0.0)
                : dot / (leftMagnitude * rightMagnitude);
        return new MatchResult(similarity >= threshold, similarity);
    }

    private Map<String, Long> frequencies(String text) {
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(token -> !token.isBlank())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }
}
