package org.proxyeval.metrics;

import org.proxyeval.evaluation.EvaluationTask;
import org.proxyeval.match.ResponseMatcher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.LongAdder;

@Component
public class InMemoryMetricStore implements MetricStore {
    private final LongAdder matches = new LongAdder();
    private final LongAdder total = new LongAdder();
    private final List<MetricsSnapshot.Mismatch> mismatches = new CopyOnWriteArrayList<>();

    @Override
    public void record(EvaluationTask task, String candidateResponse,
                       ResponseMatcher.MatchResult result) {
        total.increment();
        if (result.matched()) {
            matches.increment();
        } else {
            mismatches.add(new MetricsSnapshot.Mismatch(
                    task.query(), task.primaryResponse(), candidateResponse, result.similarity()));
        }
    }

    @Override
    public MetricsSnapshot snapshot() {
        long matchCount = matches.sum();
        long totalCount = total.sum();
        double percentage = totalCount == 0 ? 0 : matchCount * 100.0 / totalCount;
        return new MetricsSnapshot(matchCount, totalCount, percentage, List.copyOf(mismatches));
    }
}
