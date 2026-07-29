# Implementation Plan: Avaliação de Filmes e Séries Assistidos

**Branch**: `001-rate-watched-titles` | **Date**: 2026-07-28 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-rate-watched-titles/spec.md`

## Summary

Uma API Quarkus que permite a um usuário autenticado descobrir títulos em um
catálogo pré-existente, marcá-los como assistidos, avaliá-los (nota 1–5 +
review) e gerenciar (editar/remover) sua própria avaliação, com histórico
pessoal e avaliações públicas consultáveis por título. Toda escrita em um
registro de assistido/avaliação é auditável. A abordagem técnica segue Clean
Architecture (domain → application → infrastructure/api), com MongoDB para
persistência (índice único `(userId, titleId)` + upsert atômico para
idempotência) e JWT bearer para autenticação — conforme fixado na
constitution do projeto.

## Technical Context

**Language/Version**: Java 21 (LTS)

**Primary Dependencies**: Quarkus (Quarkus REST + CDI/ArC), `quarkus-mongodb-client`,
`quarkus-smallrye-jwt`, `quarkus-smallrye-openapi`, `quarkus-logging-json`

**Storage**: MongoDB — coleções `titles` (seed, somente leitura nesta feature),
`watches`, `audit_events`

**Testing**: `quarkus-junit5` + `rest-assured` (integração), Testcontainers
(módulo MongoDB), JUnit 5 puro (domínio), ArchUnit (fronteira de camadas)

**Target Platform**: Linux server / JVM, MongoDB via Docker Compose local

**Project Type**: web-service — projeto único Maven com Clean Architecture em
camadas internas (não é web+frontend; a API não entrega UI)

**Performance Goals**: N/A — sem meta de performance/escala definida para
este MVP (ver constitution, "Development Workflow & Quality Gates")

**Constraints**: fronteira `domain`/`infrastructure` verificada por ArchUnit;
escrita de avaliação via `upsert` atômico (`findOneAndUpdate`); auditoria
gerada de forma síncrona, na mesma requisição que produz a mudança

**Scale/Scope**: projeto de estudo/portfólio — 7 user stories, API single-tenant,
sem alvo formal de usuários concorrentes

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle / Gate | Status | Justificativa |
|---|---|---|
| I. Domínio Independente de Framework | PASS | Estrutura de pacotes planejada (`domain`/`application`/`infrastructure`/`api`) e regra ArchUnit dedicada garantem que `domain` não importe Quarkus/Mongo. |
| II. Teste Obrigatório para Toda Mudança de Comportamento | PASS | Plano inclui JUnit puro para regras de domínio (ex.: "rating só existe com watchedAt") e Testcontainers para casos que tocam Mongo/HTTP. |
| III. Contratos de API Explícitos e Versionados | PASS | `contracts/api.openapi.yaml` gerado na Fase 1 é a fonte de verdade; `postman/collection.json` será derivado dele na implementação. |
| IV. Toda Escrita de Negócio é Auditável | PASS | `data-model.md` define `AuditEvent` imutável gerado a cada criação/atualização de `Watch` (inclui marcar como assistido, conforme Clarifications da spec). |
| V. Dados Pessoais Não Aparecem em Log de Aplicação | PASS | Nenhum campo de e-mail/review é logado; `reviewerDisplayName` e conteúdo de review só existem em `Watch`/`AuditEvent`, nunca no logger de aplicação. |
| VI. Falhas Produzem Respostas Observáveis e Rastreáveis | PASS | Contratos definem `application/problem+json` com `correlationId` para todos os erros (404 título não encontrado, 409 avaliação sem assistido, etc.). |
| VII. Fronteiras de Camada Verificadas por Regra Executável | PASS | Regra ArchUnit listada em `research.md`/estrutura de testes, executada no build. |
| VIII. Menor Privilégio na Autenticação | PASS | Todo endpoint de escrita exige JWT; token de dev carrega apenas `sub` + claim de nome de exibição, sem dados sensíveis adicionais. |
| Technical Constraints & Stack | PASS | Technical Context acima usa exatamente a stack fixada (Java 21, Quarkus, MongoDB sem Panache, JWT, ArchUnit). |

**Resultado**: nenhuma violação — não há entradas em Complexity Tracking.

## Project Structure

### Documentation (this feature)

```text
specs/001-rate-watched-titles/
├── plan.md              # This file (/speckit-plan command output)
├── research.md          # Phase 0 output (/speckit-plan command)
├── data-model.md         # Phase 1 output (/speckit-plan command)
├── quickstart.md         # Phase 1 output (/speckit-plan command)
├── contracts/            # Phase 1 output (/speckit-plan command)
│   └── api.openapi.yaml
└── tasks.md               # Phase 2 output (/speckit-tasks command - NOT created by /speckit-plan)
```

### Source Code (repository root)

```text
pom.xml
docker-compose.yml
postman/
└── collection.json

src/
├── main/
│   ├── java/br/ufms/facom/showtime/
│   │   ├── domain/
│   │   │   ├── title/            # Title entity (read model), TitleRepository port
│   │   │   ├── watch/             # Watch entity, invariantes, WatchRepository port
│   │   │   └── audit/             # AuditEvent entity, AuditEventRepository port
│   │   ├── application/
│   │   │   └── usecase/           # MarkTitleAsWatched, RateTitle, EditRating,
│   │   │                          # DeleteRating, SearchCatalog, GetTitleDetail,
│   │   │                          # ListMyWatches, ListPublicRatings
│   │   ├── infrastructure/
│   │   │   ├── persistence/mongo/ # Mongo adapters for the domain repository ports
│   │   │   ├── security/jwt/      # JWT claim extraction (sub, display name)
│   │   │   └── logging/           # structured logging config
│   │   └── api/
│   │       ├── resource/          # JAX-RS resources (one per contract group)
│   │       ├── dto/               # request/response DTOs
│   │       └── exceptionmapper/   # centralized problem+json mappers
│   └── resources/
│       └── application.properties
└── test/
    ├── java/br/ufms/facom/showtime/
    │   ├── domain/                # JUnit puro (regras de negócio)
    │   ├── integration/           # quarkus-junit5 + rest-assured + Testcontainers
    │   └── architecture/          # ArchUnit — fronteira domain/infrastructure
    └── resources/
```

**Structure Decision**: projeto único Maven (Option 1 — Single project), sem
separação backend/frontend (esta feature entrega apenas API). A separação em
camadas é feita por pacote Java dentro de `src/main/java`, com a dependência
sempre apontando para dentro (`api`/`infrastructure` → `application` →
`domain`), conforme Principle I. `tests/` do template genérico foi mapeado
para `src/test/java` (convenção Maven/Quarkus), preservando a mesma separação
lógica (domain/integration/architecture).

## Complexity Tracking

> Nenhuma violação de Constitution Check identificada — tabela não aplicável.
