package org.proxyeval.evaluation;

import org.proxyeval.llm.LlmClient;
import org.proxyeval.match.ResponseMatcher;
import org.proxyeval.metrics.MetricStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class EvaluationProcessor {
    private final LlmClient candidateLlm;
    private final ResponseMatcher matcher;
    private final MetricStore metricStore;

    public EvaluationProcessor(@Qualifier("candidateLlm") LlmClient candidateLlm,
                               ResponseMatcher matcher, MetricStore metricStore) {
        this.candidateLlm = candidateLlm;
        this.matcher = matcher;
        this.metricStore = metricStore;
    }

    public void process(EvaluationTask task) {
        String candidateResponse = candidateLlm.answer(task.query());
        ResponseMatcher.MatchResult result = matcher.compare(task.primaryResponse(), candidateResponse);
        metricStore.record(task, candidateResponse, result);
    }
}
