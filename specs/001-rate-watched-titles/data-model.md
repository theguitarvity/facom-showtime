# Data Model: Avaliação de Filmes e Séries Assistidos

## Title (catálogo)

Somente leitura nesta feature — administrado por um processo de seed/importação
separado (fora de escopo).

| Campo | Tipo | Regras |
|---|---|---|
| `id` | ObjectId | gerado pelo MongoDB |
| `name` | String | obrigatório |
| `type` | enum `MOVIE` \| `SERIES` | obrigatório |
| `synopsis` | String | obrigatório |
| `releaseYear` | int | obrigatório |
| `genres` | String[] | pode ser vazio |

**Coleção**: `titles` (índice simples em `name` para busca por texto/prefixo,
índice em `type`/`genres` para filtro).

## Watch (assistido/avaliação)

Unifica "assistido" e "avaliação" em um único registro por par
`(userId, titleId)` — avaliar sem ter assistido não é um estado representável.

| Campo | Tipo | Regras |
|---|---|---|
| `id` | ObjectId | gerado pelo MongoDB |
| `userId` | String | `sub` do JWT; imutável após criação |
| `titleId` | ObjectId | referência a `Title`; MUST existir no catálogo (FR-017) |
| `watchedAt` | Instant | preenchido ao marcar como assistido; imutável |
| `rating` | Integer, nullable | 1–5, inteiro (FR-005); nulo enquanto não avaliado ou após remoção da avaliação (FR-010) |
| `review` | String, nullable | texto livre; mesma regra de nulidade que `rating` |
| `reviewerDisplayName` | String, nullable | nome de exibição do avaliador, gravado a partir da claim do JWT no momento da criação/edição da avaliação (ver `research.md` #4); nulo quando `rating` é nulo |
| `createdAt` | Instant | data de criação do registro |
| `updatedAt` | Instant | atualizado a cada escrita (marcar assistido, avaliar, editar, remover avaliação) |

**Coleção**: `watches`
**Índice único composto**: `(userId, titleId)` — garante no nível de banco que
não existam dois registros ativos para o mesmo par (constitution,
"Concorrência e consistência").

**Invariantes**:

1. `rating`/`review`/`reviewerDisplayName` só podem estar preenchidos quando
   `watchedAt` já existe.
2. Um único registro por `(userId, titleId)` — segunda tentativa de "marcar
   como assistido" ou "avaliar" faz `upsert` sobre o registro existente,
   nunca cria um segundo (FR-004, FR-007).
3. Remover uma avaliação (FR-010) limpa `rating`, `review` e
   `reviewerDisplayName`, mas preserva `watchedAt` e o próprio documento.

**Transições de estado**:

```text
(inexistente)
   │ marcar como assistido
   ▼
WATCHED (rating=null, review=null)
   │ avaliar (rating + review)
   ▼
RATED (rating, review, reviewerDisplayName preenchidos)
   │ editar avaliação           │ remover avaliação
   ▼                            ▼
RATED (novos valores)      WATCHED (rating/review/reviewerDisplayName = null,
                                     watchedAt preservado)
```

Re-marcar como assistido em qualquer estado é idempotente (não altera
`watchedAt` nem o estado de avaliação). Re-avaliar a partir de `WATCHED`
retorna a `RATED`.

## AuditEvent

Evento imutável (write-once) — gerado a cada criação ou atualização de um
`Watch`, incluindo marcar como assistido sem avaliação (Clarifications,
2026-07-28). É dado de negócio, não log de depuração (Principle IV, V).

| Campo | Tipo | Regras |
|---|---|---|
| `id` | ObjectId | gerado pelo MongoDB |
| `entityType` | String | sempre `"Watch"` nesta feature |
| `entityId` | ObjectId | id do `Watch` afetado |
| `action` | enum `CREATED` \| `UPDATED` | `CREATED` na primeira marcação como assistido; `UPDATED` em qualquer escrita subsequente (avaliar, editar, remover avaliação) |
| `actorUserId` | String | `sub` do JWT de quem realizou a ação |
| `timestamp` | Instant | momento da ação |
| `snapshot` | documento | estado resultante do `Watch` após a ação (inclui `reviewerDisplayName` quando aplicável; nunca inclui e-mail ou dados além do necessário) |

**Coleção**: `audit_events` (separada de `watches`, sem controle de acesso
compartilhado com leitura pública — consulta de auditoria está fora do
escopo desta feature de usuário final).

## Perfil de exibição do usuário (conceito, não entidade persistida à parte)

Não existe uma coleção `users` própria nesta feature — a identidade vem do
JWT (`sub`), e o nome de exibição é lido de uma claim do próprio JWT no
momento da escrita e persistido apenas denormalizado em `Watch`
(`reviewerDisplayName`), conforme `research.md` #4.
