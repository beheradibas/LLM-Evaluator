package org.proxyeval.match;

public interface ResponseMatcher {
    MatchResult compare(String primary, String candidate);

    record MatchResult(boolean matched, double similarity) {
    }
}
