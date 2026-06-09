package org.proxyeval.evaluation;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Component
public class InMemoryEvaluationQueue implements EvaluationQueue {
    private final BlockingQueue<EvaluationTask> queue;
    private final EvaluationProcessor processor;
    private volatile boolean running = true;
    private Thread worker;

    public InMemoryEvaluationQueue(@Value("${llm.queue-capacity:1000}") int capacity,
                                   EvaluationProcessor processor) {
        this.queue = new ArrayBlockingQueue<>(capacity);
        this.processor = processor;
    }

    @PostConstruct
    void start() {
        worker = Thread.ofPlatform().name("evaluation-worker").daemon(true).start(() -> {
            while (running) {
                try {
                    processor.process(queue.take());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (RuntimeException ignored) {
                    // A failed candidate call must not stop later evaluations.
                }
            }
        });
    }

    @Override
    public void enqueue(EvaluationTask task) {
        if (!queue.offer(task)) {
            throw new IllegalStateException("Evaluation queue is full");
        }
    }

    @PreDestroy
    void stop() {
        running = false;
        worker.interrupt();
    }
}
