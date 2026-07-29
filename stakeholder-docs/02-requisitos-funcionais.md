# Requisitos Funcionais

## Requisitos

| ID | Requisito |
|---|---|
| FR-01 | Usuário autenticado pode consultar o catálogo de títulos (busca por nome, filtro por tipo/gênero, paginação) |
| FR-02 | Usuário autenticado pode consultar o detalhe de um título |
| FR-03 | Usuário autenticado pode marcar um título como assistido |
| FR-04 | Usuário autenticado pode avaliar (nota) e escrever review de um título que já marcou como assistido |
| FR-05 | Um usuário não pode ter duas avaliações ativas para o mesmo título — a segunda tentativa edita a existente, não duplica |
| FR-06 | Usuário autenticado pode editar a própria avaliação (nota e/ou review) |
| FR-07 | Usuário autenticado pode consultar suas próprias marcações/avaliações |
| FR-08 | Qualquer usuário autenticado pode consultar as avaliações públicas de um título (nota média, lista de reviews) |
| FR-09 | Toda criação/edição de avaliação gera um evento de auditoria (quem, quando, o que mudou) |
| FR-10 | A API trata concorrência: requisições simultâneas de avaliação do mesmo usuário para o mesmo título não geram registros duplicados nem estado inconsistente |
| FR-11 | Endpoints de escrita exigem autenticação (JWT); endpoints de leitura de catálogo podem ser públicos ou exigir autenticação (decisão a confirmar em `/speckit-clarify`) |
| FR-12 | A solução possui testes automatizados (unitários de domínio + integração via Testcontainers) |
| FR-13 | A API expõe documentação OpenAPI/Swagger e uma collection Postman pronta para uso |

## Critérios de aceitação (nível de feature)

- Avaliar um título sem tê-lo marcado como assistido é rejeitado (`409` ou `422`, a definir em `/speckit-plan`)
- Repetir a mesma requisição de avaliação (retry de rede, duplo clique) não cria duas avaliações — é idempotente
- Toda avaliação criada ou editada aparece no log de auditoria com autor e timestamp
- Uma avaliação exposta publicamente nunca inclui dados pessoais do autor além do necessário (ex.: nome de exibição, não e-mail)

## Perguntas em aberto (candidatas ao `/speckit-clarify`)

Estas são as mesmas perguntas levantadas no Capítulo "Etapa 3: Clarify" da
palestra, agora aplicadas à implementação real — ainda não têm resposta
definitiva:

1. Como o usuário é identificado — id interno vinculado ao `sub` do JWT, ou é necessário um perfil local (`users` collection) além do token?
2. É permitido editar uma avaliação já publicada, e por quanto tempo?
3. A nota pode mudar depois de publicada, ou vira um novo registro versionado?
4. Qual o comportamento esperado em requisições concorrentes de avaliação (última escrita vence? erro de conflito?)
5. A auditoria precisa ser síncrona (mesma transação) ou pode ser assíncrona (eventual)?
6. Qual a política de retenção das reviews (o usuário pode excluir a própria avaliação)?
7. Existe moderação de conteúdo para reviews (palavrões, spam, conteúdo ofensivo)? Se sim, síncrona (bloqueia a escrita) ou assíncrona (pós-moderação)?
8. Leitura do catálogo é pública (sem token) ou exige autenticação como o resto da API?
9. Escala da nota: 1–5 ou 1–10? Aceita meio ponto?
