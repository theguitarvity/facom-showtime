# Contrato de API (rascunho)

> Rascunho de insumo para o `/speckit-plan` e para a geração do OpenAPI —
> **não** é o contrato final; nomes de rota, verbos e códigos de status podem
> mudar durante `plan`/`implement`. Todas as rotas usam prefixo `/api/v1`.

## Catálogo

| Método | Rota | Descrição | Auth |
|---|---|---|---|
| GET | `/titles` | Lista/busca títulos — filtros `?q=`, `?type=`, `?genre=`, paginação `?page=&size=` | a confirmar (pergunta 8) |
| GET | `/titles/{titleId}` | Detalhe de um título | a confirmar |
| GET | `/titles/{titleId}/ratings` | Lista pública de avaliações/reviews do título + nota média | a confirmar |

## Assistidos e avaliações (do usuário autenticado)

| Método | Rota | Descrição | Auth |
|---|---|---|---|
| POST | `/titles/{titleId}/watch` | Marca o título como assistido para o usuário autenticado (idempotente) | obrigatória |
| PUT | `/titles/{titleId}/rating` | Cria ou atualiza a avaliação (nota + review) do usuário para o título — exige `watch` prévio | obrigatória |
| DELETE | `/titles/{titleId}/rating` | Remove apenas a avaliação (nota/review), mantém o registro de "assistido" | obrigatória — decisão em aberto (pergunta 6) |
| GET | `/users/me/watched` | Lista os títulos assistidos/avaliados pelo usuário autenticado | obrigatória |

## Exemplos de payload

`PUT /titles/{titleId}/rating`
```json
{
  "rating": 5,
  "review": "Excelente adaptação, ritmo impecável."
}
```

Resposta `200 OK`
```json
{
  "titleId": "665f1c2e...",
  "userId": "auth0|abc123",
  "rating": 5,
  "review": "Excelente adaptação, ritmo impecável.",
  "watchedAt": "2026-06-01T20:00:00Z",
  "updatedAt": "2026-07-28T21:10:00Z"
}
```

Resposta `409 Conflict` (avaliar sem ter assistido)
```json
{
  "type": "about:blank",
  "title": "Watch record required before rating",
  "status": 409,
  "detail": "Title 665f1c2e... has not been marked as watched by this user.",
  "correlationId": "b3f2..."
}
```

## Autenticação

| Método | Rota | Descrição |
|---|---|---|
| POST | `/auth/dev-token` | **Apenas ambiente de desenvolvimento** — emite um JWT de demonstração para um `userId` informado, para permitir testar a API sem um IdP externo |

## Observações para o `/speckit-plan`

- Formato de erro: `application/problem+json` (RFC 7807) em todas as respostas de erro, com `correlationId` para rastreabilidade
- `POST /titles/{titleId}/watch` e `PUT /titles/{titleId}/rating` devem ser
  implementados como `upsert` atômico no repositório, não como
  `find` + `insert/update` em dois passos
- OpenAPI é a fonte de verdade do contrato; `postman/collection.json` é
  derivado dele (gerado ou mantido em paralelo e validado contra o OpenAPI)
