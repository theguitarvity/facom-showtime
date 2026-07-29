# Quickstart: Avaliação de Filmes e Séries Assistidos

## Subir o ambiente local

```bash
./scripts/generate-dev-jwt-keys.sh   # gera .secrets/{privateKey,publicKey}.pem (gitignored)
docker-compose up -d mongo
./mvnw quarkus:dev
```

Swagger UI: http://localhost:8080/q/swagger-ui

## Obter um token de desenvolvimento

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/dev-token \
  -H "Content-Type: application/json" \
  -d '{"userId":"user-1","displayName":"Ana"}' | jq -r .token
```

```bash
export JWT="<token retornado acima>"
```

## Fluxo principal (User Stories 1–3)

```bash
# US1 — descobrir um título no catálogo
curl -s "http://localhost:8080/api/v1/titles?q=matrix" \
  -H "Authorization: Bearer $JWT"

# US2 — marcar como assistido (idempotente)
curl -s -X POST "http://localhost:8080/api/v1/titles/<titleId>/watch" \
  -H "Authorization: Bearer $JWT"

# US3 — avaliar (falha com 409 se executado antes do passo anterior)
curl -s -X PUT "http://localhost:8080/api/v1/titles/<titleId>/rating" \
  -H "Authorization: Bearer $JWT" -H "Content-Type: application/json" \
  -d '{"rating":5,"review":"Excelente."}'
```

## Editar e remover (User Stories 4–5)

```bash
# US4 — editar
curl -s -X PUT "http://localhost:8080/api/v1/titles/<titleId>/rating" \
  -H "Authorization: Bearer $JWT" -H "Content-Type: application/json" \
  -d '{"rating":4,"review":"Revi minha opinião."}'

# US5 — remover (mantém o "assistido")
curl -s -X DELETE "http://localhost:8080/api/v1/titles/<titleId>/rating" \
  -H "Authorization: Bearer $JWT"
```

## Histórico próprio e avaliações públicas (User Stories 6–7)

```bash
# US6
curl -s "http://localhost:8080/api/v1/users/me/watched" \
  -H "Authorization: Bearer $JWT"

# US7 — não exige ser o autor da avaliação
curl -s "http://localhost:8080/api/v1/titles/<titleId>/ratings" \
  -H "Authorization: Bearer $JWT"
```

## Validação de build

```bash
./mvnw test        # domínio (JUnit puro) + integração (Testcontainers) + ArchUnit
```

Um build verde exige: suíte de testes completa passando e a regra ArchUnit
de fronteira de camadas (`domain` não depende de `infrastructure`/framework)
sem violações.
