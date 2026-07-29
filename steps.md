# Roteiro de execução — GitHub Spec Kit (speckit)

Passos para levar os documentos em [`stakeholder-docs/`](stakeholder-docs/)
até uma implementação Quarkus + MongoDB + Clean Architecture funcional,
usando o fluxo padrão do Spec Kit (mesmo processo demonstrado na palestra:
constitution → specify → clarify → plan → tasks → implement).

Cada passo abaixo é um comando (`/speckit-*`) disponível neste ambiente.
Rode-os nesta ordem, um de cada vez, revisando a saída antes de avançar.

## Pré-requisitos

- Java 21+, Docker (para MongoDB local/Testcontainers) instalados na máquina
  onde o código será de fato compilado/rodado
- Este diretório (`facom-showtime/`) ainda **não é** um repositório git — o
  passo 0 resolve isso

## 0. Inicializar o repositório

```
/speckit-git-initialize
```
Cria o repositório git com o commit inicial (`stakeholder-docs/` + este
`steps.md`).

## 1. Constitution

```
/speckit-constitution
```
Usar como insumo [`stakeholder-docs/06-principios-e-restricoes.md`](stakeholder-docs/06-principios-e-restricoes.md).
Grava os princípios do projeto em `.specify/memory/constitution.md`
(arquitetura limpa, testes obrigatórios, contratos explícitos, auditabilidade,
dados pessoais fora de logs, falhas observáveis, fronteira de camadas
verificada por ArchUnit, menor privilégio).

## 2. Feature branch (opcional, mas recomendado)

```
/speckit-git-feature
```
Cria a branch da feature antes de gerar a spec, mantendo `main` limpa.

## 3. Specify

```
/speckit-specify
```
Descrever a feature "avaliação de filmes e séries assistidos" usando como
insumo:
- [`stakeholder-docs/01-visao-geral.md`](stakeholder-docs/01-visao-geral.md)
- [`stakeholder-docs/02-requisitos-funcionais.md`](stakeholder-docs/02-requisitos-funcionais.md)
- [`stakeholder-docs/04-modelo-de-dominio.md`](stakeholder-docs/04-modelo-de-dominio.md)

Gera `specs/<NNN>-avaliacao-filmes-series/spec.md`.

## 4. Clarify

```
/speckit-clarify
```
Resolve as ambiguidades já levantadas na seção "Perguntas em aberto" de
`stakeholder-docs/02-requisitos-funcionais.md` (identificação do usuário,
edição de avaliação, escala de nota, retenção, moderação de review, se o
catálogo é público) e codifica as respostas de volta na spec.

## 5. Plan

```
/speckit-plan
```
Usar como insumo:
- [`stakeholder-docs/03-requisitos-nao-funcionais.md`](stakeholder-docs/03-requisitos-nao-funcionais.md) (stack: Quarkus, MongoDB, Clean Architecture, smallrye-jwt, smallrye-openapi, logging JSON, Testcontainers, ArchUnit)
- [`stakeholder-docs/05-contrato-api.md`](stakeholder-docs/05-contrato-api.md) (rascunho de rotas)

Gera `plan.md` com as decisões técnicas definitivas (nomes de rota finais,
códigos de status, estrutura de pacotes por camada).

## 6. Tasks

```
/speckit-tasks
```
Gera `tasks.md` com a decomposição em tarefas pequenas e ordenadas por
dependência: contrato da API → entidades de domínio → portas/repositórios →
persistência Mongo (índice único `userId+titleId`) → autenticação JWT →
auditoria → testes (domínio, integração, ArchUnit) → OpenAPI/Swagger →
`postman/collection.json` → documentação.

## 7. Analyze (recomendado antes de implementar)

```
/speckit-analyze
```
Checagem de consistência cruzada entre `spec.md`, `plan.md` e `tasks.md` —
roda antes do `implement` para pegar lacunas ou contradições cedo.

## 8. Checklist (opcional)

```
/speckit-checklist
```
Gera um checklist de qualidade específico do projeto (ex.: cobertura de
regras de segurança, tratamento de concorrência, dados pessoais fora de log).

## 9. Implement

```
/speckit-implement
```
Executa `tasks.md` e produz o código Quarkus nas camadas `domain` /
`application` / `infrastructure` / `api`, o Swagger/OpenAPI
(`quarkus-smallrye-openapi`) e o `postman/collection.json`.

## 10. Commit

```
/speckit-git-commit
```
Rodar após cada marco relevante (constitution, spec, plan, tasks,
implementação) — não só no final.

---

## Entregáveis esperados ao final do fluxo

- Código-fonte Quarkus com `domain` / `application` / `infrastructure` / `api` separados
- MongoDB com índice único composto `(userId, titleId)` na coleção `watches`
- Autenticação JWT (`quarkus-smallrye-jwt`) protegendo os endpoints de escrita
- Logging estruturado (JSON) sem dados pessoais
- Swagger UI em `/q/swagger-ui` e OpenAPI em `/q/openapi`
- `postman/collection.json` pronto para importar — todas as rotas, exemplos de payload, variável `{{jwt}}`
- Testes automatizados (unitário de domínio + integração via Testcontainers) e regra ArchUnit de fronteira de camadas, todos rodando em um único comando de build
