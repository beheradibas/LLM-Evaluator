package org.proxyeval.metrics;

import org.proxyeval.evaluation.EvaluationTask;
import org.proxyeval.match.ResponseMatcher;

public interface MetricStore {
    void record(EvaluationTask task, String candidateResponse, ResponseMatcher.MatchResult result);

    MetricsSnapshot snapshot();
}
