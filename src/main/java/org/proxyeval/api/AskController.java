package org.proxyeval.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.proxyeval.evaluation.EvaluationQueue;
import org.proxyeval.evaluation.EvaluationTask;
import org.proxyeval.llm.LlmClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ask")
public class AskController {
    private final LlmClient primaryLlm;
    private final EvaluationQueue evaluationQueue;

    public AskController(@Qualifier("primaryLlm") LlmClient primaryLlm,
                         EvaluationQueue evaluationQueue) {
        this.primaryLlm = primaryLlm;
        this.evaluationQueue = evaluationQueue;
    }

    @PostMapping
    public AskResponse ask(@Valid @RequestBody AskRequest request) {
        String answer = primaryLlm.answer(request.query());
        evaluationQueue.enqueue(new EvaluationTask(request.query(), answer));
        return new AskResponse(answer);
    }

    public record AskRequest(@NotBlank String query) {
    }

    public record AskResponse(String answer) {
    }
}
