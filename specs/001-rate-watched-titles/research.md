# Research: Avaliação de Filmes e Séries Assistidos

Todas as decisões de "o quê" (stack, arquitetura, autenticação) já vêm fixadas
pela constitution do projeto — não são reabertas aqui. Este documento resolve
apenas o "como" técnico que a constitution deixa em aberto para o design da
feature.

## 1. Cliente MongoDB: imperativo vs. reativo

- **Decision**: usar `quarkus-mongodb-client` no modo imperativo (`MongoClient`
  síncrono), não o reativo.
- **Rationale**: não há meta de performance/escala definida (constitution,
  "Development Workflow & Quality Gates"); o modo imperativo é mais simples de
  testar com JUnit puro e Testcontainers, e evita a complexidade adicional de
  `Uni`/`Multi` sem benefício concreto para este escopo.
- **Alternatives considered**: cliente reativo (`Uni<T>`) — rejeitado por
  adicionar complexidade de composição assíncrona sem requisito de throughput
  que a justifique.

## 2. Upsert atômico e unicidade de `Watch`

- **Decision**: toda escrita em `watches` (marcar assistido, avaliar, editar)
  usa `findOneAndUpdate` com `upsert: true` sobre a chave `(userId, titleId)`,
  combinado com um índice único composto na mesma chave como rede de
  segurança no nível do banco.
- **Rationale**: já é a decisão fixada na constitution (seção "Concorrência e
  consistência"); garante idempotência (FR-004, FR-007, FR-008) sem
  `find` + `insert`/`update` em dois passos.
- **Alternatives considered**: lock otimista via campo de versão — rejeitado
  por ser redundante com o upsert atômico + índice único para este caso de
  uso (não há necessidade de detectar conflito, apenas de evitar duplicata).

## 3. Cálculo da nota média pública

- **Decision**: calcular a nota média de um título sob demanda, via pipeline
  de agregação MongoDB (`$match` por `titleId` + `$group` com `$avg`) no
  momento da leitura (FR-012), sem armazenar um valor denormalizado no
  `Title`.
- **Rationale**: sem meta de performance, recalcular a cada leitura é
  suficiente e evita o risco de inconsistência entre um contador denormalizado
  e os registros reais de `Watch`.
- **Alternatives considered**: manter `averageRating` denormalizado no
  `Title`, atualizado a cada escrita de avaliação — rejeitado: adiciona um
  segundo ponto de escrita por avaliação e risco de desvio, sem ganho
  justificado neste escopo.

## 4. Nome de exibição do avaliador (clarification da spec)

- **Decision**: o emissor de token de desenvolvimento (`POST /auth/dev-token`)
  inclui uma claim de nome de exibição (ex.: `name`) além do `sub`. A cada
  criação/edição de avaliação, o caso de uso lê essa claim do JWT do
  solicitante e grava o valor no próprio registro `Watch`
  (`reviewerDisplayName`), denormalizado.
- **Rationale**: a spec (Clarifications, 2026-07-28) resolveu que o nome vem
  de uma claim do JWT, sem etapa de perfil separada. Como a listagem pública
  de avaliações (FR-012) é lida por um usuário diferente do autor, o nome
  precisa estar persistido no momento da escrita — não pode ser derivado do
  JWT de quem está apenas consultando.
- **Alternatives considered**: consultar um serviço de perfil/IdP externo no
  momento da leitura — rejeitado, não há IdP externo neste projeto
  (constitution, "Autenticação").

## 5. Auditoria síncrona

- **Decision**: o `AuditEvent` é gravado de forma síncrona, na mesma
  requisição HTTP que produz a mudança em `Watch` (após o upsert ser bem
  sucedido), não de forma assíncrona/eventual.
- **Rationale**: mantém rastreabilidade imediata (Principle IV / SC-003) sem
  introduzir infraestrutura de mensageria não justificada pelo escopo do
  projeto; simplicidade sobre desempenho, alinhado à ausência de meta de
  performance.
- **Alternatives considered**: fila/evento assíncrono — rejeitado por
  complexidade desnecessária neste MVP.

## 6. Formato de erro centralizado

- **Decision**: `ExceptionMapper`s centralizados no pacote
  `api.exceptionmapper` traduzem exceções de domínio/aplicação
  (`TitleNotFoundException`, `WatchRequiredException`, `ForbiddenException`,
  etc.) para respostas `application/problem+json` (RFC 7807), incluindo
  `correlationId` obtido do id de requisição (MDC).
- **Rationale**: Principle VI (NON-NEGOTIABLE) exige isso explicitamente.
- **Alternatives considered**: `try/catch` local em cada resource — rejeitado
  explicitamente pela constitution.

## 7. Paginação do catálogo

- **Decision**: parâmetros `page` (0-indexed, default `0`) e `size` (default
  `20`, máximo `100`) em `GET /titles`; acima do máximo, o valor é
  limitado (clamp), não rejeitado com erro. `contracts/api.openapi.yaml`
  documenta esse comportamento explicitamente na descrição do parâmetro
  `size`, para não ser lido como uma regra de validação que retorna 400.
- **Rationale**: FR-001 exige paginação, mas a spec não define um valor
  específico; um default razoável evita bloquear o design em uma decisão de
  produto de baixo impacto.
- **Alternatives considered**: cursor-based pagination — rejeitado por
  complexidade desnecessária para o volume de dados esperado neste projeto de
  estudo.

## 8. Regra ArchUnit de fronteira de camadas

- **Decision**: uma única regra —
  `classes().that().resideInAPackage("..domain..").should().onlyDependOnClassesThat().resideOutsideOfPackages("..infrastructure..")`
  combinada com uma checagem equivalente contra pacotes de terceiros do
  Quarkus/driver Mongo — roda como teste JUnit no módulo `architecture`,
  incluída no build padrão (`mvn test`).
- **Rationale**: Principle VII exige que a fronteira seja verificada por
  regra executável, não por convenção.

## 9. Testcontainers + Quarkus

- **Decision**: usar `@QuarkusTestResource` com um `MongoDBContainer`
  (Testcontainers) compartilhado entre as classes de teste de integração,
  configurado via `quarkus.mongodb.connection-string` sobrescrito em tempo de
  teste.
- **Rationale**: é o padrão documentado pela stack fixada na constitution
  ("Testes": Testcontainers, módulo MongoDB) e evita depender de um MongoDB
  real já em execução para rodar a suíte.

## Resultado

Nenhum item de Technical Context permanece como `NEEDS CLARIFICATION` — todas
as decisões técnicas necessárias para a Fase 1 estão resolvidas acima.
