# LLM Evaluator

A Spring Boot proxy that returns a primary LLM response immediately and evaluates
a candidate LLM asynchronously.

![Architecture](src/main/resources/design.png)

## Current architecture

1. The client sends a query to `POST /ask`.
2. `AskController` calls `OpenAiLlmClient`, the primary model.
3. The primary response is returned to the client immediately.
4. The query and primary response are added to an in-memory queue.
5. A background worker calls `LlamaLlmClient`, the candidate model.
6. `CosineResponseMatcher` compares both responses using a `0.90` threshold.
7. Match counts and mismatch details are stored in memory.
8. `GET /metrics` exposes the current evaluation results.

`OpenAiLlmClient`, `LlamaLlmClient`, and `MockLlmClient` all implement
`LlmClient`. The two real clients reuse the OpenAI-compatible chat-completions
transport in `RealLlmClient`.

## Requirements

- Java 21
- Maven 3.9+

## Configuration

Public model settings are in `src/main/resources/application.yml`.

Create `application-secrets.yml` in the project root:

```yaml
llm:
  open-ai:
    api-key: your-open-ai-key
  llama:
    api-key: your-llama-key
```

The secrets file is ignored by Git. Use `application-secrets.yml.example` as a
template.

Verify the model identifiers in `application.yml` against the inference
provider before running the application.

## Run

```bash
mvn spring-boot:run
```

From IntelliJ, run `LlmEvaluatorApplication`.

## API

Ask the primary model:

```bash
curl -X POST http://localhost:8080/ask \
  -H "Content-Type: application/json" \
  -d '{"query":"What is the capital of France?"}'
```

Example response:

```json
{"answer":"Paris is the capital of France."}
```

The candidate evaluation continues in the background. Read its result:

```bash
curl http://localhost:8080/metrics
```

Example:

```json
{
  "matches": 1,
  "total": 1,
  "matchPercentage": 100.0,
  "mismatches": []
}
```

## Test

```bash
mvn test
```

## Swagger UI

With the application running, open:

```text
http://localhost:8080/swagger-ui/index.html
```

The generated OpenAPI document is available at:

```text
http://localhost:8080/v3/api-docs
```

Use `POST /ask` in Swagger UI, select **Try it out**, enter:

```json
{"query":"What is the capital of France?"}
```

Then execute `GET /metrics` to view the asynchronous comparison.

## Run with OrbStack

OrbStack provides a Docker-compatible engine. Start OrbStack, then verify it:

```bash
docker version
```

Create the runtime environment file:

```bash
cp .env.example .env
```

Set the two real API keys in `.env`, then build and start:

```bash
docker compose up --build -d
```

Check the container:

```bash
docker compose ps
docker compose logs -f llm-evaluator
```

Open Swagger UI at `http://localhost:8080/swagger-ui/index.html`.

Stop the application:

```bash
docker compose down
```

The secret YAML file and `.env` are excluded from the image by `.dockerignore`.
The compose file injects secrets only when the container starts.

To run without Compose:

```bash
docker build -t llm-evaluator:local .
docker run --rm -p 8080:8080 \
  -e LLM_OPEN_AI_API_KEY="$OPEN_AI_API_KEY" \
  -e LLM_LLAMA_API_KEY="$LLAMA_API_KEY" \
  llm-evaluator:local
```

## Current limitations and deployment direction

The queue and metric store are process-local and lose data on restart. This
version must therefore run as one application.

For separate deployments:

- Keep `/ask` and the primary model in a proxy service.
- Replace `EvaluationQueue` with Kafka.
- Run candidate evaluation as a separate consumer service.
- Replace `InMemoryMetricStore` with PostgreSQL, Redis, or another shared store.
- Deploy multiple candidate consumers when parallel evaluation is required.
