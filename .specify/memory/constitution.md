<!--
Sync Impact Report
Version change: [TEMPLATE] → 1.0.0
Modified principles: n/a (initial ratification — all 8 principles newly defined)
Added sections:
  - Core Principles I–VIII (Domain Independence, Test-First Discipline,
    Explicit & Versioned API Contracts, Auditable Business Writes,
    No Personal Data in Logs, Observable & Traceable Failures,
    Enforced Architectural Boundaries, Least-Privilege Authentication)
  - Technical Constraints & Stack
  - Development Workflow & Quality Gates
  - Governance
Removed sections: none (template placeholders replaced)
Templates requiring updates:
  - .specify/templates/plan-template.md: ✅ no change needed (Constitution
    Check gate is populated dynamically per-plan from this file)
  - .specify/templates/spec-template.md: ✅ no change needed (generic,
    technology-agnostic template; no constitution-specific references)
  - .specify/templates/tasks-template.md: ✅ no change needed (generic
    template; testing-discipline principle already covered by its
    "OPTIONAL tests" note, which plan/tasks authors must override to
    mandatory per Principle II when generating this project's tasks.md)
  - .specify/templates/commands/*.md: n/a (directory does not exist in
    this project)
  - CLAUDE.md: ✅ no change needed (defers to "current plan" for
    technology/structure context, no conflicting principle references)
Follow-up TODOs: none
-->

# FACOM Showtime Constitution

Projeto prático que acompanha a palestra "Interseção da Arquitetura de Software e
Inteligência Artificial" (FACOM/UFMS): uma API de controle e avaliação de filmes e
séries assistidos (nota + review), demonstrando Spec-Driven Development e Harness
Engineering em um cenário real com Clean Architecture, Quarkus e MongoDB.

## Core Principles

### I. Domínio Independente de Framework

O pacote `domain` MUST NOT importar Quarkus, o driver do MongoDB, nem qualquer
classe do pacote `infrastructure`. Regras de negócio são Java puro, testáveis
sem subir contêiner ou framework algum. A dependência entre camadas sempre
aponta para dentro: `infrastructure` → `application` → `domain`, nunca o
inverso.

**Rationale**: mantém as regras de negócio portáveis e testáveis em
milissegundos, e impede que decisões de persistência ou transporte vazem para
o núcleo do sistema.

### II. Teste Obrigatório para Toda Mudança de Comportamento

Nenhuma mudança de comportamento MUST ser aceita sem teste automatizado
correspondente — não há exceção para "é só um ajuste pequeno". Regras de
domínio exigem teste unitário (JUnit puro, sem contêiner); qualquer código que
toque Mongo, HTTP ou segurança exige teste de integração via Testcontainers.

**Rationale**: correção comportamental é o critério de sucesso do projeto
(ver stakeholder docs); testes são a única forma de verificar isso de forma
repetível, sem depender de revisão manual.

### III. Contratos de API Explícitos e Versionados

O OpenAPI é a fonte de verdade do contrato de API; a collection Postman MUST
ser derivada dele — nunca a origem. Toda rota, payload e código de status
usados em respostas de erro MUST estar documentados no OpenAPI antes de a
feature ser considerada completa. Respostas de erro MUST seguir
`application/problem+json` (RFC 7807) com `correlationId`.

**Rationale**: consumidores externos da API (incluindo a collection Postman
entregável) dependem de um contrato único e confiável; duas fontes de verdade
divergem com o tempo.

### IV. Toda Escrita de Negócio é Auditável

Toda criação ou edição de um `Watch` (marcação de assistido / avaliação) MUST
produzir um `AuditEvent` imutável (write-once) contendo quem, quando e o que
mudou. Auditoria não é log de depuração — é dado de negócio, com retenção e
controle de acesso próprios, persistido separadamente do log de aplicação.

**Rationale**: rastreabilidade de quem avaliou o quê e quando é um requisito
funcional explícito (FR-09) e um critério de aceitação de feature, não um
nice-to-have.

### V. Dados Pessoais Não Aparecem em Log de Aplicação

E-mail, texto livre de review, e qualquer identificador além do `userId`
técnico MUST NOT aparecer no logger de aplicação. Informação que precisa de
rastreabilidade vai para o `AuditEvent` (Principle IV), que tem controle de
acesso próprio — nunca para o log geral.

**Rationale**: separa dado de negócio sensível (sujeito a controle de acesso)
de dado operacional de depuração (frequentemente menos protegido e mais
amplamente acessível).

### VI. Falhas Produzem Respostas Observáveis e Rastreáveis (NON-NEGOTIABLE)

Toda falha MUST ser tratada por mapeadores de exceção centralizados — nunca
`try/catch` espalhado pelo código — e MUST retornar um corpo de erro
padronizado (`problem+json`) com `correlationId` rastreável. Stack trace cru
MUST NOT vazar para o cliente.

**Rationale**: erros centralizados e padronizados são o que torna o sistema
depurável em produção sem expor detalhes internos a quem consome a API.

### VII. Fronteiras de Camada Verificadas por Regra Executável

Uma regra ArchUnit MUST rodar no build e falhar se o pacote `domain` depender
de `infrastructure` ou de qualquer classe de framework. A arquitetura limpa
não pode depender apenas de convenção ou revisão manual para se manter — ela
MUST ser verificada automaticamente a cada build.

**Rationale**: princípios de arquitetura que não são verificados
automaticamente degradam silenciosamente ao longo do tempo; uma regra
executável torna a violação um erro de build, não uma discussão de code
review.

### VIII. Menor Privilégio na Autenticação

Todo endpoint de escrita MUST exigir `Authorization: Bearer <jwt>` válido. O
JWT carrega apenas o `sub` (id do usuário) e as roles mínimas necessárias —
nunca mais que isso. Segredos de assinatura do JWT MUST NUNCA ser commitados
em código versionado; são fornecidos via configuração e variável de
ambiente/`.env` não commitado.

**Rationale**: reduz a superfície de dados sensíveis expostos via token e
elimina o vetor mais comum de vazamento de segredo (commit acidental).

## Technical Constraints & Stack

Esta é uma decisão de stakeholder fixa para o `/speckit-plan` — não é um menu
de opções, é o insumo técnico do projeto:

- **Linguagem/runtime**: Java 21 (LTS)
- **Framework**: Quarkus (Quarkus REST + CDI)
- **Persistência**: MongoDB via `quarkus-mongodb-client`; `panache`
  active-record MUST NOT ser usado, para não acoplar o domínio ao Mongo
  (ver Principle I)
- **Arquitetura**: Clean Architecture em quatro camadas — `domain`,
  `application`, `infrastructure`, `api`
- **Autenticação**: JWT bearer via `quarkus-smallrye-jwt`; emissor de token de
  desenvolvimento próprio (sem IdP externo)
- **Logging**: estruturado (JSON) via `quarkus-logging-json`; correlação por
  request id
- **Documentação de API**: OpenAPI via `quarkus-smallrye-openapi` (Swagger UI
  habilitado); `postman/collection.json` sincronizado a partir do OpenAPI
- **Testes**: `quarkus-junit5` + `rest-assured` para integração;
  Testcontainers (módulo MongoDB) para persistência; JUnit puro para domínio
- **Verificação arquitetural**: ArchUnit (ver Principle VII)

**Concorrência e consistência**: o índice único composto `(userId, titleId)`
na coleção `watches` MUST garantir, no nível de banco, que não existam duas
avaliações ativas do mesmo usuário para o mesmo título. Escritas de avaliação
MUST usar `upsert` atômico (`findOneAndUpdate` com `upsert: true`) — nunca
`find` seguido de `insert`/`update` em passos separados.

## Development Workflow & Quality Gates

- O build MUST rodar a suíte de testes completa (unitário + integração) e a
  regra ArchUnit de fronteira de camadas; uma violação em qualquer um dos dois
  falha o build.
- Entregáveis obrigatórios de todo incremento de feature relevante:
  `docker-compose.yml` (ou equivalente) subindo MongoDB local, Swagger UI
  funcional (`/q/swagger-ui`), e `postman/collection.json` atualizado com
  exemplos de payload e variável de ambiente `{{jwt}}`.
- Fora de escopo do MVP (não implementar sem nova decisão de produto):
  CRUD de catálogo pelo usuário final, recomendação personalizada,
  moderação automática de conteúdo de review, frontend/UI, múltiplos idiomas.
- Não há meta de performance/escala ou SLA de disponibilidade definida para
  este projeto — o foco é corretude, rastreabilidade e limpeza arquitetural,
  não throughput ou uptime.

## Governance

Esta constitution tem precedência sobre qualquer outra prática ou convenção do
projeto. Em caso de conflito entre esta constitution e um plano, spec ou
decisão de implementação, a constitution prevalece até ser formalmente
emendada.

**Processo de emenda**: alterações a esta constitution MUST ser feitas via
`/speckit-constitution`, documentando a justificativa da mudança. Emendas MUST
seguir versionamento semântico:

- **MAJOR**: remoção ou redefinição incompatível de um princípio existente
- **MINOR**: adição de novo princípio ou expansão material de uma seção
- **PATCH**: esclarecimentos, correções de texto, refinamentos não semânticos

**Revisão de conformidade**: todo `/speckit-plan` MUST incluir um Constitution
Check contra os princípios acima antes da Fase 0 e novamente após a Fase 1;
violações não justificadas em Complexity Tracking bloqueiam o avanço do plano.
Complexidade adicional (camada extra, dependência não listada em Technical
Constraints & Stack, etc.) MUST ser justificada explicitamente ou rejeitada em
favor da alternativa mais simples.

**Version**: 1.0.0 | **Ratified**: 2026-07-28 | **Last Amended**: 2026-07-28
