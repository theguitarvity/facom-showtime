# Visão Geral

## Contexto

Este projeto é o exemplo prático da palestra "Interseção da Arquitetura de
Software e Inteligência Artificial" (FACOM/UFMS, mestrado em Ciência da
Computação). Na palestra, o cenário — uma API de controle e avaliação de
filmes/séries assistidos — é usado para demonstrar Spec-Driven Development
(constitution → specify → clarify → plan → tasks) e Harness Engineering
(ambiente que dá feedback verificável ao agente durante a implementação).

Aqui o mesmo cenário é levado a uma implementação real, servindo tanto como
material de estudo quanto como projeto de portfólio.

## Objetivo

Permitir que um usuário autenticado controle quais filmes/séries já assistiu e
os avalie com nota e review, com histórico auditável e uma API documentada e
pronta para consumo por terceiros (Swagger + collection Postman).

## Stakeholders

| Papel | Interesse |
|---|---|
| Autor/mantenedor (Victor Lucas Lopes Silva) | Projeto de estudo/portfólio; demonstrar Clean Architecture + Quarkus + MongoDB na prática |
| Audiência da palestra (FACOM/UFMS) | Ver o pipeline SDD/Harness Engineering aplicado a um caso real, do zero ao código |
| Usuário final (persona) | Registrar o que assistiu, dar nota e escrever reviews, consultar avaliações de outros usuários |

## Escopo

**Dentro do escopo (MVP):**
- Catálogo de títulos (filmes e séries) — consulta
- Marcar título como assistido
- Avaliar (nota + review) um título assistido
- Edição da própria avaliação
- Autenticação via JWT
- Auditoria de criação/edição de avaliação
- Documentação OpenAPI/Swagger + collection Postman

**Fora do escopo (explicitamente adiado):**
- Cadastro/CRUD de catálogo pelo usuário final (o catálogo é seed/administrado à parte)
- Recomendação personalizada de títulos
- Moderação automática de conteúdo de reviews (fica como decisão em aberto — ver `02-requisitos-funcionais.md`)
- Frontend/UI — este projeto entrega apenas a API
- Múltiplos idiomas de conteúdo

## Critério de sucesso

- API roda localmente via Quarkus + MongoDB (Docker) com um único comando
- Swagger UI acessível e completo
- `postman/collection.json` importável e funcional (com variável de ambiente para o token JWT)
- Testes automatizados cobrindo as regras de negócio críticas (duplicidade, concorrência, autorização)
- Camadas de Clean Architecture verificadas por regra arquitetural executável (ArchUnit), não apenas por convenção
