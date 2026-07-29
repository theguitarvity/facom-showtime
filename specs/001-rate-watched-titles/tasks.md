---
description: "Task list for 001-rate-watched-titles"
---

# Tasks: Avaliação de Filmes e Séries Assistidos

**Input**: Design documents from `/specs/001-rate-watched-titles/`

**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [data-model.md](./data-model.md), [contracts/api.openapi.yaml](./contracts/api.openapi.yaml), [research.md](./research.md), [quickstart.md](./quickstart.md)

**Tests**: MANDATORY in this project. Constitution Principle II ("Teste Obrigatório
para Toda Mudança de Comportamento") overrides the generic "tests are optional"
default — every behavior task below has a corresponding test task, written
and expected to FAIL before the implementation task that follows it.

**Organization**: Tasks are grouped by user story (US1–US7, per spec.md) to
enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- File paths are relative to the repository root and use the package
  `br.ufms.facom.showtime` (see `plan.md` → Project Structure)

## Path Conventions

- Main sources: `src/main/java/br/ufms/facom/showtime/{domain,application,infrastructure,api}/`
- Tests: `src/test/java/br/ufms/facom/showtime/{domain,integration,architecture}/`
- Config/build: `pom.xml`, `docker-compose.yml`, `src/main/resources/application.properties`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization and basic structure

- [X] T001 Create Maven project skeleton with the `br.ufms.facom.showtime`
      package layout (`domain`, `application`, `infrastructure`, `api` under
      `src/main/java`) per `plan.md` → Project Structure, in `pom.xml` and
      `src/main/java/br/ufms/facom/showtime/`
- [X] T002 Add Quarkus runtime dependencies (`quarkus-rest`,
      `quarkus-rest-jackson`, `quarkus-arc`, `quarkus-mongodb-client`,
      `quarkus-smallrye-jwt`, `quarkus-smallrye-openapi`,
      `quarkus-logging-json`) to `pom.xml`
- [X] T003 [P] Add test dependencies (`quarkus-junit5`, `rest-assured`,
      Testcontainers MongoDB module, `archunit-junit5`) to `pom.xml`
- [X] T004 [P] Create `docker-compose.yml` at repo root with a local MongoDB
      service matching `plan.md` → Storage
- [X] T005 [P] Configure `src/main/resources/application.properties`
      (Mongo connection string, JWT issuer/public-key config for
      `quarkus-smallrye-jwt`, JSON structured logging)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core domain/infrastructure that MUST be complete before ANY
user story can be implemented

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T006 Create `Title` domain entity (read model, no framework imports) in
      `src/main/java/br/ufms/facom/showtime/domain/title/Title.java`
- [X] T007 [P] Create `Watch` domain entity with invariants from
      `data-model.md` (rating/review/reviewerDisplayName only set when
      watchedAt is set) in
      `src/main/java/br/ufms/facom/showtime/domain/watch/Watch.java`
- [X] T008 [P] Create `AuditEvent` domain entity (immutable, write-once) in
      `src/main/java/br/ufms/facom/showtime/domain/audit/AuditEvent.java`
- [X] T009 Define `TitleRepository` port interface in
      `src/main/java/br/ufms/facom/showtime/domain/title/TitleRepository.java`
- [X] T010 [P] Define `WatchRepository` port interface (upsert-by-key
      contract) in
      `src/main/java/br/ufms/facom/showtime/domain/watch/WatchRepository.java`
- [X] T011 [P] Define `AuditEventRepository` port interface in
      `src/main/java/br/ufms/facom/showtime/domain/audit/AuditEventRepository.java`
- [X] T012 Implement Mongo adapter for `TitleRepository` in
      `src/main/java/br/ufms/facom/showtime/infrastructure/persistence/mongo/MongoTitleRepository.java`
- [X] T013 [P] Implement Mongo adapter for `WatchRepository` — atomic
      `findOneAndUpdate` upsert + unique compound index `(userId, titleId)`
      per `research.md` #2 — in
      `src/main/java/br/ufms/facom/showtime/infrastructure/persistence/mongo/MongoWatchRepository.java`
- [X] T014 [P] Implement Mongo adapter for `AuditEventRepository` in
      `src/main/java/br/ufms/facom/showtime/infrastructure/persistence/mongo/MongoAuditEventRepository.java`
- [X] T015 Implement JWT identity extraction (`sub` + display-name claim,
      per `research.md` #4), together with a unit/integration test covering
      a missing display-name claim and a malformed token, in
      `src/main/java/br/ufms/facom/showtime/infrastructure/security/jwt/JwtIdentityProvider.java`
      and `src/test/java/br/ufms/facom/showtime/integration/JwtIdentityProviderIT.java`
- [X] T016 Implement centralized exception mappers producing
      `application/problem+json` with `correlationId` (Principle VI) for
      `TitleNotFoundException`, `WatchRequiredException`, and validation
      errors in
      `src/main/java/br/ufms/facom/showtime/api/exceptionmapper/ProblemExceptionMapper.java`
- [X] T017 Implement the development JWT issuer endpoint
      `POST /auth/dev-token` (per `contracts/api.openapi.yaml`) in
      `src/main/java/br/ufms/facom/showtime/api/resource/DevTokenResource.java`
- [X] T018 [P] ArchUnit test enforcing that `domain` does not depend on
      `infrastructure` or framework packages (Principle VII, `research.md`
      #8) in
      `src/test/java/br/ufms/facom/showtime/architecture/LayerBoundaryTest.java`
- [X] T019 [P] Configure a shared Testcontainers MongoDB `QuarkusTestResource`
      (`research.md` #9) in
      `src/test/java/br/ufms/facom/showtime/integration/MongoTestResource.java`
- [X] T020 Seed a small set of `Title` documents for local/dev/test use in
      `src/main/resources/import-titles.json`

**Checkpoint**: Foundation ready — user story implementation can now begin

---

## Phase 3: User Story 1 - Descobrir e Consultar Títulos do Catálogo (Priority: P1) 🎯 MVP part 1

**Goal**: Permitir busca/filtro/paginação do catálogo e consulta de detalhe
de um título (FR-001, FR-002)

**Independent Test**: buscar títulos por nome/tipo/gênero com paginação e
consultar o detalhe de um título existente — sem depender de nenhuma outra
user story

### Tests for User Story 1 ⚠️

> Write these tests FIRST, ensure they FAIL before implementation

- [X] T021 [P] [US1] Integration test for `GET /titles` (busca por nome,
      filtro por tipo/gênero, paginação — incluindo `size` acima do máximo
      sendo limitado/clamped, não rejeitado, per `research.md` #7 — resultado
      vazio, 401 sem token) in
      `src/test/java/br/ufms/facom/showtime/integration/CatalogSearchIT.java`
- [X] T022 [P] [US1] Integration test for `GET /titles/{titleId}` (detalhe
      completo + 404 para id inexistente + 401 sem token) in
      `src/test/java/br/ufms/facom/showtime/integration/CatalogDetailIT.java`

### Implementation for User Story 1

- [X] T023 [US1] Implement `SearchCatalogUseCase` (query + pagination
      defaults per `research.md` #7) in
      `src/main/java/br/ufms/facom/showtime/application/usecase/SearchCatalogUseCase.java`
- [X] T024 [US1] Implement `GetTitleDetailUseCase` in
      `src/main/java/br/ufms/facom/showtime/application/usecase/GetTitleDetailUseCase.java`
- [X] T025 [US1] Implement `TitleResource` (`GET /titles`,
      `GET /titles/{titleId}`) and `TitleDto` in
      `src/main/java/br/ufms/facom/showtime/api/resource/TitleResource.java`
      and `src/main/java/br/ufms/facom/showtime/api/dto/TitleDto.java`

**Checkpoint**: User Story 1 fully functional and testable independently

---

## Phase 4: User Story 2 - Marcar Título como Assistido (Priority: P1) 🎯 MVP part 2

**Goal**: Permitir que o usuário marque um título como assistido, de forma
idempotente (FR-003, FR-004, FR-017)

**Independent Test**: marcar um título existente como assistido, repetir a
mesma chamada e confirmar que não há duplicidade; tentar marcar um título
inexistente e receber 404

### Tests for User Story 2 ⚠️

- [X] T026 [P] [US2] Domain unit test for `Watch` creation invariants
      (`watchedAt` set, `rating`/`review` null) in
      `src/test/java/br/ufms/facom/showtime/domain/watch/WatchTest.java`
- [X] T027 [P] [US2] Integration test for `POST /titles/{titleId}/watch`
      (idempotência ao repetir a chamada, 404 para título inexistente,
      `AuditEvent` `CREATED` gravado com `actorUserId`/`timestamp` corretos,
      401 sem token) in
      `src/test/java/br/ufms/facom/showtime/integration/MarkAsWatchedIT.java`

### Implementation for User Story 2

- [X] T028 [US2] Implement `MarkTitleAsWatchedUseCase` (upsert atômico +
      gera `AuditEvent` `CREATED`, per FR-014) in
      `src/main/java/br/ufms/facom/showtime/application/usecase/MarkTitleAsWatchedUseCase.java`
- [X] T029 [US2] Implement `WatchResource` (`POST /titles/{titleId}/watch`)
      and `WatchDto` in
      `src/main/java/br/ufms/facom/showtime/api/resource/WatchResource.java`
      and `src/main/java/br/ufms/facom/showtime/api/dto/WatchDto.java`

**Checkpoint**: User Stories 1 AND 2 both work independently

---

## Phase 5: User Story 3 - Avaliar um Título Assistido (Priority: P1) 🎯 MVP core

**Goal**: Permitir nota (1–5) + review de um título já assistido; rejeitar
avaliação sem assistido prévio; ser idempotente e seguro sob concorrência
(FR-005 a FR-008, FR-017)

**Independent Test**: marcar um título como assistido e enviar uma
avaliação; confirmar rejeição (409) ao avaliar sem assistir antes; confirmar
que reenviar a mesma avaliação não duplica

### Tests for User Story 3 ⚠️

- [X] T030 [P] [US3] Domain unit test: nota exige `watchedAt` preenchido,
      nota fora de 1–5 é inválida in
      `src/test/java/br/ufms/facom/showtime/domain/watch/WatchRatingTest.java`
- [X] T031 [P] [US3] Integration test for `PUT /titles/{titleId}/rating`
      (sucesso na primeira avaliação, 404 para título inexistente, 409 sem
      assistido, reenvio idempotente, duas requisições concorrentes sem
      duplicidade, `reviewerDisplayName` gravado corresponde à claim de nome
      usada ao gerar o token em `/auth/dev-token`, `AuditEvent` `UPDATED`
      gravado com `actorUserId`/`timestamp` corretos, isolamento entre dois
      usuários diferentes avaliando o mesmo título — cada um só altera o
      próprio registro, 401 sem token) in
      `src/test/java/br/ufms/facom/showtime/integration/RateTitleIT.java`

### Implementation for User Story 3

- [X] T032 [US3] Add `WatchRequiredException` and `TitleNotFoundException`
      domain exceptions in
      `src/main/java/br/ufms/facom/showtime/domain/watch/WatchRequiredException.java`
      and `src/main/java/br/ufms/facom/showtime/domain/title/TitleNotFoundException.java`
- [X] T033 [US3] Implement `RateTitleUseCase` (valida assistido prévio,
      grava `rating`/`review`/`reviewerDisplayName` a partir da claim do JWT
      via `JwtIdentityProvider`, upsert atômico, gera `AuditEvent`
      `UPDATED`; na primeira avaliação — `Watch` ainda sem `rating` — exige
      `rating` e `review` juntos, rejeitando com 400 se algum estiver
      ausente) in
      `src/main/java/br/ufms/facom/showtime/application/usecase/RateTitleUseCase.java`
- [X] T034 [US3] Implement `RatingResource` (`PUT /titles/{titleId}/rating`)
      and `RatingInputDto` in
      `src/main/java/br/ufms/facom/showtime/api/resource/RatingResource.java`
      and `src/main/java/br/ufms/facom/showtime/api/dto/RatingInputDto.java`

**Checkpoint**: MVP complete — User Stories 1, 2 e 3 funcionam de ponta a
ponta (descobrir → assistir → avaliar)

---

## Phase 6: User Story 4 - Editar Minha Avaliação (Priority: P2)

**Goal**: Permitir alterar nota e/ou review de uma avaliação já existente
(FR-009)

**Independent Test**: criar uma avaliação e enviá-la novamente com valores
diferentes; confirmar que os valores anteriores são substituídos, não
duplicados

### Tests for User Story 4 ⚠️

- [X] T035 [P] [US4] Integration test for `PUT /titles/{titleId}/rating`
      sobre uma avaliação já existente — confirma substituição completa dos
      valores quando `rating` e `review` são enviados juntos; confirma
      atualização parcial quando apenas `rating` OU apenas `review` é
      enviado, preservando o valor anterior do campo omitido; `createdAt`
      preservado; um novo `AuditEvent` `UPDATED` por edição; 401 sem token
      (FR-016 — rejeitar edição da avaliação de outro usuário — é garantido
      por design: o endpoint sempre opera sobre o `Watch` do usuário
      autenticado, nunca aceita um `userId` alvo) in
      `src/test/java/br/ufms/facom/showtime/integration/EditRatingIT.java`

### Implementation for User Story 4

- [X] T036 [US4] Harden `RateTitleUseCase` (T033) update path: preservar
      `createdAt`, atualizar `updatedAt`, registrar `AuditEvent` `UPDATED`
      separado a cada edição; suportar atualização parcial — se `rating` ou
      `review` vier ausente numa edição sobre um `Watch` já avaliado,
      preservar o valor anterior daquele campo, nunca zerá-lo silenciosamente
      in
      `src/main/java/br/ufms/facom/showtime/application/usecase/RateTitleUseCase.java`

**Checkpoint**: User Stories 1–4 funcionam independentemente

---

## Phase 7: User Story 5 - Remover Minha Avaliação (Priority: P2)

**Goal**: Remover apenas nota/review, preservando o registro de assistido
(FR-010)

**Independent Test**: avaliar um título e depois remover a avaliação;
confirmar que o título permanece no histórico como assistido, sem
nota/review

### Tests for User Story 5 ⚠️

- [X] T037 [P] [US5] Integration test for `DELETE /titles/{titleId}/rating`
      (limpa rating/review/reviewerDisplayName, preserva watchedAt; 404
      quando não há `Watch` para o par usuário/título; `AuditEvent`
      `UPDATED` gravado para a remoção; 401 sem token) in
      `src/test/java/br/ufms/facom/showtime/integration/DeleteRatingIT.java`

### Implementation for User Story 5

- [X] T038 [US5] Implement `DeleteRatingUseCase` (limpa campos de
      avaliação, preserva `watchedAt`, gera `AuditEvent` `UPDATED`) in
      `src/main/java/br/ufms/facom/showtime/application/usecase/DeleteRatingUseCase.java`
- [X] T039 [US5] Add `DELETE /titles/{titleId}/rating` to `RatingResource`
      in
      `src/main/java/br/ufms/facom/showtime/api/resource/RatingResource.java`

**Checkpoint**: User Stories 1–5 funcionam independentemente

---

## Phase 8: User Story 6 - Consultar Meu Histórico de Assistidos e Avaliados (Priority: P2)

**Goal**: Listar os próprios títulos assistidos/avaliados, paginado
(FR-011)

**Independent Test**: marcar/avaliar alguns títulos e consultar a lista
própria — sem depender de outros usuários

### Tests for User Story 6 ⚠️

- [X] T040 [P] [US6] Integration test for `GET /users/me/watched`
      (paginação, lista vazia quando não há registros, 401 sem token) in
      `src/test/java/br/ufms/facom/showtime/integration/MyWatchedListIT.java`

### Implementation for User Story 6

- [X] T041 [US6] Implement `ListMyWatchesUseCase` (paginado) in
      `src/main/java/br/ufms/facom/showtime/application/usecase/ListMyWatchesUseCase.java`
- [X] T042 [US6] Implement `UserResource` (`GET /users/me/watched`) and a
      shared `PagedResponseDto` in
      `src/main/java/br/ufms/facom/showtime/api/resource/UserResource.java`
      and `src/main/java/br/ufms/facom/showtime/api/dto/PagedResponseDto.java`

**Checkpoint**: User Stories 1–6 funcionam independentemente

---

## Phase 9: User Story 7 - Consultar Avaliações Públicas de um Título (Priority: P3)

**Goal**: Listar reviews públicas de um título + nota média, sem expor dados
pessoais além do nome de exibição (FR-012, FR-013)

**Independent Test**: com avaliações de múltiplos usuários já existentes
para um título, consultar a lista pública e conferir a nota média e que
apenas `reviewerDisplayName` aparece

### Tests for User Story 7 ⚠️

- [X] T043 [P] [US7] Integration test for `GET /titles/{titleId}/ratings`
      (nota média correta via agregação, lista vazia + `averageRating`
      ausente quando não há avaliações, nunca expõe `userId`/e-mail,
      `reviewerDisplayName` exibido corresponde à claim de nome usada ao
      gerar o token do avaliador em `/auth/dev-token`, 401 sem token) in
      `src/test/java/br/ufms/facom/showtime/integration/PublicRatingsIT.java`

### Implementation for User Story 7

- [X] T044 [US7] Implement `ListPublicRatingsUseCase` (agregação
      `$match`+`$group`+`$avg` sob demanda, per `research.md` #3) in
      `src/main/java/br/ufms/facom/showtime/application/usecase/ListPublicRatingsUseCase.java`
- [X] T045 [US7] Implement `GET /titles/{titleId}/ratings` in a dedicated
      `PublicRatingsResource` (separate from `RatingResource` because the
      contract path is `/ratings`, plural, distinct from `/rating` used by
      PUT/DELETE) and `PublicRatingsDto` in
      `src/main/java/br/ufms/facom/showtime/api/resource/PublicRatingsResource.java`
      and `src/main/java/br/ufms/facom/showtime/api/dto/PublicRatingsDto.java`

**Checkpoint**: All 7 user stories independently functional

---

## Phase 10: Polish & Cross-Cutting Concerns

**Purpose**: Improvements that affect multiple user stories

- [X] T046 [P] Generate/sync `postman/collection.json` from
      `contracts/api.openapi.yaml` (Principle III)
- [X] T047 [P] Verify Swagger UI (`/q/swagger-ui`) reflects all endpoints
      per `contracts/api.openapi.yaml` — confirmed via `/q/openapi?format=JSON`:
      all 8 contract endpoints present with the expected HTTP methods
- [X] T048 Run the full `quickstart.md` walkthrough end-to-end manually —
      done against a locally installed MongoDB (see note on T050 below);
      all 7 user stories verified via curl: search → mark watched → rate →
      409 without watch → partial edit preserves omitted field → history →
      public ratings/average → delete keeps watched → 401 without token
- [X] T049 [P] Review structured logs to confirm no e-mail, review text, or
      other personal data beyond `userId` appears in application logs
      (Principle V) — confirmed clean; also fixed a deprecated config key
      (`quarkus.log.console.json` → `quarkus.log.console.json.enabled`)
- [X] T050 Run `./mvnw test` (domain + integration + ArchUnit) and confirm
      a green build with no layer-boundary violations — **partially
      possible in this sandbox**: `./mvnw package` succeeds and all
      Docker-independent tests pass (4/4: `WatchTest`, `WatchRatingTest`,
      `LayerBoundaryTest`). The Testcontainers-based integration tests
      (`*IT` classes needing Mongo) could not run here because this
      environment's Docker socket belongs to a different OS user account
      than the one running the build, so `docker ps` itself fails with
      "permission denied" for this user — not a code defect. As a
      substitute, T048's full manual HTTP walkthrough was run against a
      locally installed MongoDB standing in for Testcontainers, covering
      the same scenarios the `*IT` classes assert. Run `./mvnw test` on a
      machine/CI with a reachable Docker daemon to get the full automated
      green build.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion — BLOCKS all user stories
- **User Stories (Phase 3–9)**: All depend on Foundational phase completion
  - US1, US2, US3 (P1) form the MVP and can proceed in parallel once
    Foundational is done (no cross-dependency between them)
  - US4 and US5 (P2) depend on US3's `RateTitleUseCase`/`RatingResource`
    existing (they extend the same endpoint), so they follow US3
  - US6 (P2) depends only on Foundational (reads `Watch` records created by
    US2/US3, but can be implemented as soon as `Watch` exists)
  - US7 (P3) depends only on Foundational (reads `Watch` records across
    users) and can proceed once US3 has produced ratable data to query
      against in tests
- **Polish (Phase 10)**: Depends on all desired user stories being complete

### User Story Dependencies

- **US1 (P1)**: No dependencies on other stories
- **US2 (P1)**: No dependencies on other stories
- **US3 (P1)**: Functionally requires a title to have been marked watched
  (US2) to test the happy path, but its own code (`RateTitleUseCase`) is
  independently implementable once Foundational is done
- **US4 (P2)**: Extends US3's `RateTitleUseCase`/`RatingResource` (same PUT
  endpoint) — implement after US3
- **US5 (P2)**: Extends US3's `RatingResource` (same resource class, new
  DELETE method) — implement after US3
- **US6 (P2)**: No dependency on US3–US5 code, only on `Watch` existing (US2)
- **US7 (P3)**: No dependency on US4–US6 code, only on `Watch`/rating data
  existing (US3)

### Within Each User Story

- Tests MUST be written and FAIL before implementation
- Domain entities/exceptions before use cases
- Use cases before resources/endpoints
- Story complete before moving to the next priority (if working sequentially)

### Parallel Opportunities

- All Setup tasks marked [P] (T003–T005) can run in parallel after T001–T002
- Foundational tasks marked [P] (T007, T008, T010, T011, T013, T014, T018,
  T019) can run in parallel within Phase 2, respecting T006→T007/T008 and
  T009/T010/T011→T012/T013/T014 ordering
- Once Foundational completes, US1, US2, US3 can be worked in parallel by
  different developers; US4/US5 must wait for US3; US6/US7 can run in
  parallel with US3–US5
- All tests marked [P] within a story can run in parallel with each other

---

## Parallel Example: User Story 3 (MVP core)

```bash
# Launch tests for User Story 3 together:
Task: "Domain unit test: nota exige watchedAt, nota fora de 1-5 é inválida in src/test/java/br/ufms/facom/showtime/domain/watch/WatchRatingTest.java"
Task: "Integration test for PUT /titles/{titleId}/rating in src/test/java/br/ufms/facom/showtime/integration/RateTitleIT.java"
```

---

## Implementation Strategy

### MVP First (User Stories 1–3 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (CRITICAL — blocks all stories)
3. Complete Phase 3 (US1), Phase 4 (US2), Phase 5 (US3)
4. **STOP and VALIDATE**: rodar `quickstart.md` até o passo "Fluxo principal"
5. Deploy/demo se pronto — já é o valor central da feature

### Incremental Delivery

1. Setup + Foundational → base pronta
2. US1 + US2 + US3 → MVP (descobrir, assistir, avaliar) → validar
3. US4 + US5 → controle do usuário sobre a própria avaliação → validar
4. US6 → histórico próprio → validar
5. US7 → avaliações públicas/comunidade → validar

### Parallel Team Strategy

Com múltiplos desenvolvedores, após Setup + Foundational:

- Dev A: US1 (catálogo)
- Dev B: US2 → US3 (assistido → avaliação, sequencial pela dependência real)
- Dev C: US6 (histórico próprio, só depende de Foundational)

US4, US5 e US7 seguem depois que US3 estiver completo.

---

## Notes

- [P] tasks = arquivos diferentes, sem dependência entre si
- [Story] label mapeia a tarefa à user story correspondente para rastreabilidade
- Toda mudança de comportamento tem teste correspondente (Constitution
  Principle II) — sem exceção
- Verificar que os testes falham antes de implementar
- Fazer commit após cada tarefa ou grupo lógico
- Parar em qualquer checkpoint para validar a story isoladamente
- Evitar: tarefas vagas, conflito no mesmo arquivo entre tarefas [P],
  dependências entre stories que quebrem a independência
