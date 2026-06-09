package org.proxyeval.metrics;

import java.util.List;

public record MetricsSnapshot(long matches, long total, double matchPercentage,
                              List<Mismatch> mismatches) {
    public record Mismatch(String query, String primaryResponse, String candidateResponse,
                           double similarity) {
    }
}
