<div align="center">

# 🎬 FACOM Showtime

**API para controlar e avaliar filmes e séries assistidos**

Projeto prático da palestra *"Interseção da Arquitetura de Software e Inteligência Artificial"*
(FACOM/UFMS — Mestrado em Ciência da Computação), levado a uma implementação real como
material de estudo e projeto de portfólio.

[![Java](https://img.shields.io/badge/Java-21_LTS-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Quarkus](https://img.shields.io/badge/Quarkus-3.37-4695EB?style=flat-square&logo=quarkus&logoColor=white)](https://quarkus.io)
[![MongoDB](https://img.shields.io/badge/MongoDB-7.0-47A248?style=flat-square&logo=mongodb&logoColor=white)](https://www.mongodb.com)
[![Maven](https://img.shields.io/badge/Maven-build-C71A36?style=flat-square&logo=apachemaven&logoColor=white)](https://maven.apache.org)
[![Clean Architecture](https://img.shields.io/badge/Architecture-Clean-2E8B57?style=flat-square)](#-arquitetura)
[![Spec--Driven Development](https://img.shields.io/badge/Built_with-Spec--Driven_Development-6A4C93?style=flat-square)](specs/001-rate-watched-titles)

[Funcionalidades](#-funcionalidades) •
[Arquitetura](#-arquitetura) •
[Como rodar](#-como-rodar-localmente) •
[API](#-documentação-da-api) •
[Testes](#-testes) •
[Estrutura](#-estrutura-do-projeto)

</div>

---

## 📖 Sobre o projeto

Um usuário autenticado descobre títulos em um catálogo, marca o que já assistiu,
avalia com nota (1–5) e review, e consulta tanto seu próprio histórico quanto as
avaliações públicas de outros usuários. Toda escrita de negócio é auditável, os
erros seguem um formato padronizado e rastreável, e as fronteiras de arquitetura
são verificadas automaticamente a cada build — não apenas por convenção.

Este repositório também documenta o próprio processo pelo qual foi construído:
[`constitution`](.specify/memory/constitution.md) → [`specify`](specs/001-rate-watched-titles/spec.md) →
[`clarify`](specs/001-rate-watched-titles/spec.md#clarifications) → [`plan`](specs/001-rate-watched-titles/plan.md) →
[`tasks`](specs/001-rate-watched-titles/tasks.md), via [GitHub Spec Kit](https://github.com/github/spec-kit).

## ✨ Funcionalidades

| # | User Story | Endpoint |
|---|---|---|
| 1 | 🔎 Descobrir e consultar títulos do catálogo (busca, filtro, paginação) | `GET /titles`, `GET /titles/{id}` |
| 2 | ✅ Marcar um título como assistido (idempotente) | `POST /titles/{id}/watch` |
| 3 | ⭐ Avaliar (nota 1–5 + review) um título assistido | `PUT /titles/{id}/rating` |
| 4 | ✏️ Editar a própria avaliação (nota e/ou review, parcial) | `PUT /titles/{id}/rating` |
| 5 | 🗑️ Remover a avaliação, mantendo o "assistido" | `DELETE /titles/{id}/rating` |
| 6 | 📚 Consultar o próprio histórico | `GET /users/me/watched` |
| 7 | 🌐 Consultar avaliações públicas de um título + nota média | `GET /titles/{id}/ratings` |

Cada escrita (assistir, avaliar, editar, remover) gera um registro de auditoria
imutável — quem, quando e o quê mudou — e é protegida contra duplicidade mesmo
sob requisições concorrentes, via `upsert` atômico + índice único no MongoDB.

## 🏛️ Arquitetura

Clean Architecture em quatro camadas, com a dependência sempre apontando para dentro.
Uma regra [ArchUnit](src/test/java/br/ufms/facom/showtime/architecture/LayerBoundaryTest.java)
falha o build se `domain` importar Quarkus, o driver do Mongo ou qualquer classe de `infrastructure`.

```mermaid
flowchart TB
    subgraph api["🌐 api"]
        direction LR
        R[Resources / DTOs]
        EM[Exception Mappers]
    end
    subgraph application["⚙️ application"]
        UC[Use Cases]
    end
    subgraph domain["💎 domain"]
        direction LR
        E[Entities: Title, Watch, AuditEvent]
        P[Ports / Repository Interfaces]
    end
    subgraph infrastructure["🔌 infrastructure"]
        direction LR
        M[Mongo Adapters]
        J[JWT Identity]
        L[Structured Logging]
    end

    api --> application
    infrastructure --> application
    application --> domain
```

| Camada | Responsabilidade |
|---|---|
| `domain` | `Title`, `Watch`, `AuditEvent` — entidades e invariantes; nenhuma importação de framework |
| `application` | Casos de uso (`RateTitleUseCase`, `MarkTitleAsWatchedUseCase`, ...) que orquestram o domínio |
| `infrastructure` | Adaptadores Mongo, extração de identidade via JWT, logging estruturado |
| `api` | Recursos JAX-RS, DTOs e mapeadores de exceção centralizados (`problem+json`) |

## 🧰 Stack técnica

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 (LTS) |
| Framework | [Quarkus](https://quarkus.io) 3.37 (REST + CDI) |
| Persistência | MongoDB 7 via `quarkus-mongodb-client` (sem Panache — domínio desacoplado) |
| Autenticação | JWT bearer (`quarkus-smallrye-jwt`); emissor de token de desenvolvimento próprio |
| Documentação | OpenAPI + Swagger UI (`quarkus-smallrye-openapi`) |
| Logging | JSON estruturado, correlação por request id |
| Testes | JUnit 5 (domínio) · REST Assured + Testcontainers (integração) · ArchUnit (arquitetura) |
| Build | Maven (com wrapper `./mvnw`) |

## 🚀 Como rodar localmente

### Pré-requisitos

- Java 21+
- Docker (para MongoDB local via `docker-compose`, e para os testes de integração via Testcontainers)
- `openssl` (para gerar as chaves de desenvolvimento do JWT)

### Passo a passo

```bash
# 1. Gera o par de chaves RSA do emissor de JWT de desenvolvimento
#    (salvo em .secrets/, gitignored — nunca commitado)
./scripts/generate-dev-jwt-keys.sh

# 2. Sobe o MongoDB local
docker-compose up -d mongo

# 3. Roda a aplicação em modo de desenvolvimento (hot reload)
./mvnw quarkus:dev
```

A API estará disponível em `http://localhost:8080/api/v1`.

> [!TIP]
> Sem Docker à mão? Qualquer MongoDB acessível funciona — basta ajustar
> `MONGODB_CONNECTION_STRING` (ver [Configuração](#-configuração)).

### Obtendo um token para testar

Não há IdP externo — um emissor de desenvolvimento gera tokens sob demanda:

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/dev-token \
  -H "Content-Type: application/json" \
  -d '{"userId":"user-1","displayName":"Ana"}' | jq -r .token
```

Use o token retornado como `Authorization: Bearer <token>` nas demais chamadas.
O passo a passo completo de todas as 7 user stories está em
[`quickstart.md`](specs/001-rate-watched-titles/quickstart.md).

## 📚 Documentação da API

| Recurso | Onde encontrar |
|---|---|
| **Swagger UI** (interativo) | http://localhost:8080/q/swagger-ui |
| **OpenAPI** (fonte de verdade do contrato) | [`contracts/api.openapi.yaml`](specs/001-rate-watched-titles/contracts/api.openapi.yaml) |
| **Collection Postman** (pronta para importar) | [`postman/collection.json`](postman/collection.json) |

> O OpenAPI é a fonte de verdade do contrato — a collection Postman é sempre
> derivada dele, nunca o contrário.

Todo erro segue o formato `application/problem+json` ([RFC 7807](https://www.rfc-editor.org/rfc/rfc7807)),
com `correlationId` rastreável:

```json
{
  "type": "about:blank",
  "title": "Watch record required before rating",
  "status": 409,
  "detail": "Title 665f1c2e... has not been marked as watched by this user",
  "correlationId": "b3f2b7b0-1234-4a5b-9c3d-abcdef123456"
}
```

## 🧪 Testes

```bash
./mvnw test
```

| Tipo | O que cobre | Requer Docker? |
|---|---|---|
| Unitários de domínio (JUnit puro) | Invariantes de `Watch` (nota 1–5, `watchedAt` obrigatório) | Não |
| Arquitetural (ArchUnit) | `domain` nunca depende de `infrastructure`/framework | Não |
| Integração (REST Assured + Testcontainers) | Todos os endpoints, autenticação, auditoria, idempotência, concorrência | **Sim** |

> [!IMPORTANT]
> Os testes de integração sobem um MongoDB efêmero via Testcontainers e por
> isso **exigem um daemon Docker acessível** para o usuário que roda o build.
> Sem Docker, rode apenas os testes que não precisam dele:
> ```bash
> ./mvnw test -Dtest=WatchTest,WatchRatingTest,LayerBoundaryTest
> ```

Nenhuma mudança de comportamento é aceita sem teste automatizado correspondente
— é um princípio não negociável da [constitution](.specify/memory/constitution.md) do projeto.

## 📁 Estrutura do projeto

```text
.
├── src/main/java/br/ufms/facom/showtime/
│   ├── domain/            # Title, Watch, AuditEvent + portas (interfaces)
│   ├── application/       # Casos de uso
│   ├── infrastructure/    # Adaptadores Mongo, JWT, logging
│   └── api/               # Recursos JAX-RS, DTOs, exception mappers
├── src/test/java/br/ufms/facom/showtime/
│   ├── domain/            # Testes unitários puros
│   ├── integration/       # Testes de integração (Testcontainers)
│   └── architecture/      # Regra ArchUnit
├── scripts/generate-dev-jwt-keys.sh
├── docker-compose.yml
├── postman/collection.json
└── specs/001-rate-watched-titles/    # spec, plan, tasks, contratos (Spec Kit)
```

## ⚙️ Configuração

Variáveis de ambiente (todas com um default sensato para desenvolvimento local):

| Variável | Default | Descrição |
|---|---|---|
| `MONGODB_CONNECTION_STRING` | `mongodb://localhost:27017` | String de conexão do MongoDB |
| `MONGODB_DATABASE` | `showtime` | Nome do banco |
| `JWT_ISSUER` | `https://showtime.facom.ufms.br/dev-issuer` | Issuer usado na emissão/verificação do JWT |
| `JWT_PUBLIC_KEY_LOCATION` | `file:.secrets/publicKey.pem` | Chave pública para verificar tokens |
| `JWT_PRIVATE_KEY_LOCATION` | `file:.secrets/privateKey.pem` | Chave privada para assinar tokens de dev |

## 📄 Licença

Projeto acadêmico/portfólio, sem licença formal de distribuição definida.

---

<div align="center">

Feito por **Victor Lucas Lopes Silva** para a palestra FACOM/UFMS
*"Interseção da Arquitetura de Software e Inteligência Artificial"*

</div>
