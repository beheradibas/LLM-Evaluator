package org.proxyeval.api;

import org.proxyeval.metrics.MetricStore;
import org.proxyeval.metrics.MetricsSnapshot;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/metrics")
public class MetricsController {
    private final MetricStore metricStore;

    public MetricsController(MetricStore metricStore) {
        this.metricStore = metricStore;
    }

    @GetMapping
    public MetricsSnapshot metrics() {
        return metricStore.snapshot();
    }
}
