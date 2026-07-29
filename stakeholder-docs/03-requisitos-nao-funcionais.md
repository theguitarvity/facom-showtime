# Requisitos Não Funcionais

## Stack técnica (decisão do stakeholder — insumo fixo para o `/speckit-plan`)

| Camada | Escolha |
|---|---|
| Linguagem / runtime | Java 21 (LTS) |
| Framework | Quarkus (Quarkus REST + CDI) |
| Persistência | MongoDB — driver reativo/imperativo do Quarkus (`quarkus-mongodb-client`; **não** usar `panache` active-record para não acoplar o domínio ao Mongo) |
| Arquitetura | Clean Architecture: `domain` (entidades, regras, portas/interfaces) → `application` (casos de uso) → `infrastructure` (Mongo, REST, segurança, logging) — dependência sempre aponta para dentro |
| Autenticação | JWT bearer via `quarkus-smallrye-jwt`; emissor de token de desenvolvimento próprio para demonstração (sem IdP externo) |
| Logging | Estruturado (JSON) via `quarkus-logging-json`; correlação por request id |
| Documentação de API | OpenAPI via `quarkus-smallrye-openapi` (Swagger UI habilitado); `postman/collection.json` gerado/sincronizado a partir do OpenAPI |
| Testes | `quarkus-junit5` + `rest-assured` para integração; Testcontainers (módulo MongoDB) para isolar testes de persistência; JUnit puro para regras de domínio |
| Verificação arquitetural | ArchUnit — regra executável que impede o pacote `domain` de depender de `infrastructure`/framework |

## Segurança

- Todo endpoint de escrita exige `Authorization: Bearer <jwt>`
- Least privilege: o token carrega apenas o `sub` (id do usuário) e roles mínimas necessárias
- Segredos (chave de assinatura JWT) nunca hardcoded em código versionado — via `application.properties` + variável de ambiente/`.env` não commitado
- Dados pessoais (e-mail, texto livre de review) nunca aparecem em log de aplicação — apenas no registro de auditoria, que tem controle de acesso próprio

## Observabilidade

- Logging estruturado com nível apropriado (não logar corpo de requisição bruto em produção)
- Toda falha retorna um corpo de erro padronizado e rastreável (correlation id) — mapeadores de exceção centralizados, não `try/catch` espalhado
- Auditoria (quem, quando, o quê) persistida separadamente do log de aplicação — é dado de negócio, não debug

## Concorrência e consistência

- Índice único composto `(userId, titleId)` na coleção `watches` no MongoDB garante, no nível de banco, que não existam duas avaliações ativas do mesmo usuário para o mesmo título
- Escrita de avaliação usa `upsert` atômico (`findOneAndUpdate` com `upsert: true`) — não faz `find` seguido de `insert`/`update` separados, para evitar condição de corrida
- Repetir a mesma requisição de avaliação é idempotente por construção (upsert pela chave `userId+titleId`)

## Entregáveis obrigatórios

1. Código-fonte Quarkus com as camadas `domain` / `application` / `infrastructure` / `api` separadas
2. `docker-compose.yml` (ou equivalente) subindo MongoDB local para desenvolvimento
3. Swagger UI funcional em ambiente de desenvolvimento (`/q/swagger-ui`)
4. `postman/collection.json` com todas as rotas, exemplos de payload e variável de ambiente `{{jwt}}` para o token
5. Suíte de testes automatizados (unitário + integração) executável via um único comando de build
6. Regra ArchUnit de fronteira de camadas, executada no build
