package org.proxyeval.api;

import org.junit.jupiter.api.Test;
import org.proxyeval.evaluation.EvaluationQueue;
import org.proxyeval.evaluation.EvaluationTask;
import org.proxyeval.llm.LlmClient;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AskControllerTest {
    @Test
    void returnsPrimaryAnswerAndQueuesEvaluation() {
        AtomicReference<EvaluationTask> queued = new AtomicReference<>();
        LlmClient primary = query -> "primary answer";
        EvaluationQueue queue = queued::set;
        AskController controller = new AskController(primary, queue);

        AskController.AskResponse response =
                controller.ask(new AskController.AskRequest("question"));

        assertThat(response.answer()).isEqualTo("primary answer");
        assertThat(queued.get()).isEqualTo(new EvaluationTask("question", "primary answer"));
    }
}
