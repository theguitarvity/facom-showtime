# Modelo de Domínio

## Entidades

### `Title` (título — filme ou série)

| Campo | Tipo | Observação |
|---|---|---|
| `id` | id | gerado pelo Mongo (`ObjectId`) |
| `name` | string | |
| `type` | enum `MOVIE` \| `SERIES` | |
| `synopsis` | string | |
| `releaseYear` | int | |
| `genres` | string[] | |

Catálogo é administrado à parte (seed/importação) — não faz parte do escopo de
escrita pelo usuário final (ver `01-visao-geral.md`).

### `Watch` (marcação de assistido + avaliação)

Unifica "assistido" e "avaliação" numa única entidade: avaliar sem ter
assistido não deve ser um estado representável.

| Campo | Tipo | Observação |
|---|---|---|
| `id` | id | |
| `userId` | string | subject do JWT |
| `titleId` | id | referência a `Title` |
| `watchedAt` | timestamp | preenchido ao marcar como assistido |
| `rating` | int, nullable | nota; nulo enquanto só "assistido" sem avaliação |
| `review` | string, nullable | texto livre |
| `createdAt` / `updatedAt` | timestamp | |

**Invariante central**: existe no máximo um `Watch` por par `(userId, titleId)`
— garantido por índice único composto no Mongo, não apenas por validação de
aplicação (ver `03-requisitos-nao-funcionais.md`, "Concorrência e
consistência"). `rating`/`review` só fazem sentido quando `watchedAt` já foi
preenchido (regra de domínio, verificada no caso de uso de avaliação).

### `AuditEvent`

| Campo | Tipo | Observação |
|---|---|---|
| `id` | id | |
| `entityType` | string | ex.: `Watch` |
| `entityId` | id | |
| `action` | enum `CREATED` \| `UPDATED` | |
| `actorUserId` | string | |
| `timestamp` | timestamp | |
| `snapshot` | documento | estado resultante após a ação (sem dados pessoais sensíveis além do necessário) |

### `User`

Não é uma entidade de escrita própria do MVP — a identidade vem do JWT
(`sub`). Um perfil local mínimo (`username`/nome de exibição) pode ser
necessário para exibir reviews publicamente sem vazar o `sub`/e-mail; decisão
em aberto, ver pergunta 1 em `02-requisitos-funcionais.md`.

## Regras de domínio

1. Um `Watch` só pode receber `rating`/`review` se já tiver `watchedAt`.
2. Um usuário não pode ter dois `Watch` para o mesmo título — a segunda
   tentativa de "marcar como assistido" ou "avaliar" atualiza o registro
   existente (upsert), nunca cria um segundo.
3. Toda criação/atualização de `Watch` produz exatamente um `AuditEvent`.
4. `AuditEvent` é imutável (write-once) — correções geram um novo evento, não
   editam um existente.
