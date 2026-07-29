# Feature Specification: Avaliação de Filmes e Séries Assistidos

**Feature Branch**: `001-rate-watched-titles`

**Created**: 2026-07-28

**Status**: Draft

**Input**: User description: "Avaliação de filmes e series assistidos"

## Clarifications

### Session 2026-07-28

- Q: Marcar um título como assistido (sem avaliação ainda) também gera um
  registro de auditoria, ou a auditoria é limitada a criar/editar/remover
  avaliação? → A: Toda escrita em um registro de Assistido/Avaliação gera um
  registro de auditoria — inclusive marcar como assistido, sem exigir nota
  ainda.
- Q: Como o nome de exibição público do avaliador é obtido? → A: Derivado
  automaticamente de uma claim já presente no JWT (ex.: nome), sem exigir uma
  etapa separada de configuração de perfil pelo usuário.
- Q: O que acontece quando o usuário tenta marcar como assistido ou avaliar
  um `titleId` que não existe no catálogo? → A: O sistema rejeita a
  requisição com um erro claro (título não encontrado) e não cria nenhum
  registro de assistido/avaliação.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Descobrir e Consultar Títulos do Catálogo (Priority: P1)

Como usuário autenticado, quero buscar e filtrar o catálogo de filmes/séries e
consultar o detalhe de um título, para encontrar o que já assisti e decidir o
que avaliar.

**Why this priority**: sem conseguir localizar um título, nenhuma outra ação
(marcar como assistido, avaliar) é possível. É o pré-requisito de todo o resto
da feature.

**Independent Test**: pode ser testado isoladamente buscando títulos por nome,
filtrando por tipo/gênero e paginando resultados, e abrindo o detalhe de um
título — entrega valor mesmo sem nenhuma avaliação existir ainda.

**Acceptance Scenarios**:

1. **Given** o catálogo contém títulos cadastrados, **When** o usuário busca
   por parte do nome, **Then** o sistema retorna os títulos correspondentes,
   paginados.
2. **Given** o usuário aplica um filtro de tipo (filme/série) ou gênero,
   **When** a busca é executada, **Then** somente títulos que atendem ao
   filtro aparecem no resultado.
3. **Given** um título existe no catálogo, **When** o usuário consulta seu
   detalhe, **Then** o sistema retorna nome, tipo, sinopse, ano de lançamento
   e gêneros.
4. **Given** uma busca não encontra nenhum título correspondente, **When** o
   usuário consulta o resultado, **Then** o sistema retorna uma lista vazia,
   não um erro.

---

### User Story 2 - Marcar Título como Assistido (Priority: P1)

Como usuário autenticado, quero marcar um título como assistido, para
registrar meu histórico de consumo e habilitar a avaliação futura.

**Why this priority**: é o segundo pré-requisito indispensável — avaliar sem
antes marcar como assistido não deve ser um estado possível no sistema.

**Independent Test**: pode ser testado marcando um título como assistido e
conferindo que ele passa a aparecer no histórico do usuário (User Story 6),
mesmo sem nota ou review associados.

**Acceptance Scenarios**:

1. **Given** um usuário autenticado e um título existente, **When** ele marca
   o título como assistido pela primeira vez, **Then** o sistema registra a
   marcação com a data/hora atual.
2. **Given** um usuário já marcou um título como assistido, **When** ele
   repete a mesma ação (ex.: retry de rede, duplo clique), **Then** o sistema
   não cria um segundo registro — o resultado final é o mesmo de uma única
   marcação.

---

### User Story 3 - Avaliar um Título Assistido (Priority: P1)

Como usuário autenticado, quero dar uma nota e escrever uma review para um
título que já assisti, para compartilhar minha opinião e compor um histórico
avaliado.

**Why this priority**: é o valor central da feature — o próprio nome da
feature ("avaliação de filmes e séries assistidos") descreve esta ação.

**Independent Test**: pode ser testado marcando um título como assistido e, em
seguida, enviando nota + review — o resultado é verificável consultando a
própria avaliação ou a lista pública de avaliações do título (User Story 7).

**Acceptance Scenarios**:

1. **Given** um usuário marcou um título como assistido e ainda não o avaliou,
   **When** ele envia uma nota (1 a 5, inteira) e uma review, **Then** o
   sistema salva a avaliação vinculada ao usuário e ao título.
2. **Given** um usuário tenta avaliar um título que **não** marcou como
   assistido, **When** ele envia a avaliação, **Then** o sistema rejeita a
   operação com um erro claro, sem criar nenhum registro de avaliação.
3. **Given** um usuário já enviou uma avaliação para um título, **When** ele
   envia uma segunda avaliação para o mesmo título (retry de rede, duplo
   clique), **Then** o sistema atualiza a avaliação existente em vez de criar
   uma duplicata.
4. **Given** duas requisições de avaliação do mesmo usuário para o mesmo
   título chegam simultaneamente, **When** ambas são processadas, **Then** o
   sistema aplica o resultado da última aceita, sem gerar registros
   duplicados ou estado inconsistente.

---

### User Story 4 - Editar Minha Avaliação (Priority: P2)

Como usuário autenticado, quero editar a nota e/ou o texto da minha própria
avaliação, para corrigir ou atualizar minha opinião depois de publicá-la.

**Why this priority**: é uma extensão natural da avaliação (User Story 3),
mas o valor central da feature já existe sem ela — usuários podem avaliar uma
vez sem poder editar e o sistema ainda funciona.

**Independent Test**: pode ser testado criando uma avaliação e, em seguida,
alterando sua nota e/ou review — verificável consultando a avaliação
atualizada.

**Acceptance Scenarios**:

1. **Given** um usuário tem uma avaliação existente para um título,
   **When** ele altera a nota e/ou o texto da review, **Then** o sistema
   substitui os valores anteriores pelos novos, mantendo o vínculo
   usuário-título.
2. **Given** um usuário tenta editar a avaliação de **outro** usuário,
   **When** ele envia a alteração, **Then** o sistema rejeita a operação.

---

### User Story 5 - Remover Minha Avaliação (Priority: P2)

Como usuário autenticado, quero remover minha nota e review de um título,
mantendo o registro de que já assisti, para desfazer uma avaliação sem perder
meu histórico de consumo.

**Why this priority**: é um complemento de controle do usuário sobre seus
próprios dados; não bloqueia o valor central de avaliar ou consultar
avaliações.

**Independent Test**: pode ser testado avaliando um título e depois removendo
apenas a avaliação — verificável confirmando que o título permanece marcado
como assistido, mas sem nota/review associados.

**Acceptance Scenarios**:

1. **Given** um usuário tem uma avaliação existente para um título,
   **When** ele remove a avaliação, **Then** o sistema apaga a nota e a
   review, mas preserva a marcação de "assistido" (data em que assistiu).
2. **Given** um usuário removeu sua avaliação, **When** ele consulta seu
   histórico, **Then** o título continua listado como assistido, sem
   nota/review.

---

### User Story 6 - Consultar Meu Histórico de Assistidos e Avaliados (Priority: P2)

Como usuário autenticado, quero consultar a lista de títulos que marquei como
assistidos e/ou avaliei, para acompanhar meu próprio histórico de consumo.

**Why this priority**: é uma consulta de apoio — dá visibilidade ao que as
User Stories 2–5 produzem, mas o registro em si já existe sem essa tela.

**Independent Test**: pode ser testado marcando/avaliando alguns títulos e
consultando a lista própria do usuário, sem depender de outros usuários ou de
dados públicos.

**Acceptance Scenarios**:

1. **Given** um usuário marcou e/ou avaliou um ou mais títulos, **When** ele
   consulta seu próprio histórico, **Then** o sistema retorna todos os
   títulos que ele marcou como assistido, com nota/review quando existirem.
2. **Given** um usuário não marcou nenhum título ainda, **When** ele consulta
   seu histórico, **Then** o sistema retorna uma lista vazia, não um erro.

---

### User Story 7 - Consultar Avaliações Públicas de um Título (Priority: P3)

Como usuário autenticado, quero consultar as avaliações de outros usuários
para um título (nota média + reviews), para decidir se quero assisti-lo ou
comparar minha opinião com a de outros.

**Why this priority**: agrega valor de comunidade, mas não é indispensável
para o MVP funcionar — um usuário já consegue avaliar e ver a própria
avaliação sem esta tela.

**Independent Test**: pode ser testado com avaliações de múltiplos usuários já
existentes para um título, consultando a lista pública e conferindo a nota
média calculada.

**Acceptance Scenarios**:

1. **Given** um título tem uma ou mais avaliações de usuários diferentes,
   **When** qualquer usuário autenticado consulta as avaliações públicas do
   título, **Then** o sistema retorna a lista de reviews e a nota média.
2. **Given** as avaliações públicas exibem o autor de cada review, **When**
   qualquer usuário consulta a lista, **Then** apenas um nome de exibição é
   mostrado — nunca e-mail ou identificador interno de autenticação.
3. **Given** um título ainda não tem nenhuma avaliação, **When** um usuário
   consulta suas avaliações públicas, **Then** o sistema retorna uma lista
   vazia e nenhuma nota média (não zero).

### Edge Cases

- O que acontece quando um usuário tenta avaliar um título que não marcou como
  assistido? É rejeitado com um erro claro, sem criar nenhum registro (User
  Story 3, cenário 2).
- Como o sistema lida com o reenvio da mesma marcação de "assistido" ou da
  mesma avaliação (retry de rede, duplo clique)? É idempotente — nunca cria um
  segundo registro (User Story 2 e 3).
- Como o sistema lida com duas requisições de avaliação simultâneas do mesmo
  usuário para o mesmo título? Aplica o resultado da última aceita, sem
  duplicidade ou inconsistência (User Story 3, cenário 4).
- O que acontece se um usuário remover sua avaliação e depois avaliar o mesmo
  título novamente? É tratado como uma nova avaliação; a marcação de
  "assistido" original é preservada durante todo o processo.
- O que acontece quando uma busca no catálogo não encontra nenhum título? O
  sistema retorna uma lista vazia, não um erro (User Story 1, cenário 4).
- O que acontece quando um título não tem nenhuma avaliação pública ainda? O
  sistema retorna lista vazia e nenhuma nota média — nunca uma média zero
  enganosa (User Story 7, cenário 3).
- O que acontece quando o usuário tenta marcar como assistido ou avaliar um
  `titleId` que não existe no catálogo? É rejeitado com um erro claro
  ("título não encontrado"), sem criar nenhum registro (FR-017).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O sistema MUST permitir que um usuário autenticado busque e
  filtre o catálogo de títulos por nome, tipo e gênero, com paginação.
- **FR-002**: O sistema MUST permitir que um usuário autenticado consulte o
  detalhe completo de um único título.
- **FR-003**: O sistema MUST permitir que um usuário autenticado marque um
  título como assistido.
- **FR-004**: Repetir a marcação de "assistido" para o mesmo par
  usuário/título MUST ser idempotente — nunca cria um segundo registro.
- **FR-005**: O sistema MUST permitir que um usuário autenticado avalie (nota
  de 1 a 5, número inteiro) e escreva uma review em texto livre para um
  título, somente após tê-lo marcado como assistido.
- **FR-006**: Tentar avaliar um título que o usuário não marcou como assistido
  MUST ser rejeitado, com um erro claro e sem criar nenhum registro de
  avaliação.
- **FR-007**: O sistema MUST impedir mais de uma avaliação ativa por par
  (usuário, título) — uma segunda tentativa de avaliação MUST atualizar a
  avaliação existente, nunca criar uma duplicata.
- **FR-008**: Requisições de avaliação simultâneas do mesmo usuário para o
  mesmo título MUST NOT gerar registros duplicados ou estado inconsistente —
  o resultado final reflete a última requisição aceita.
- **FR-009**: O sistema MUST permitir que um usuário edite a nota e/ou o texto
  da review da própria avaliação existente.
- **FR-010**: O sistema MUST permitir que um usuário remova a própria
  avaliação (nota e review), preservando o registro de que o título foi
  assistido (incluindo a data em que foi assistido).
- **FR-011**: O sistema MUST permitir que um usuário consulte a própria lista
  de títulos marcados como assistidos e/ou avaliados.
- **FR-012**: O sistema MUST permitir que qualquer usuário autenticado
  consulte as avaliações públicas de um título — lista de reviews e nota
  média.
- **FR-013**: Avaliações exibidas publicamente MUST mostrar um nome de
  exibição do autor, nunca o e-mail ou o identificador interno de autenticação
  do usuário.
- **FR-014**: Toda criação ou atualização de um registro de Assistido/Avaliação
  — incluindo marcar um título como assistido, mesmo sem nota ainda — MUST
  gerar um registro auditável com quem fez a mudança, quando, e o que mudou.
- **FR-015**: Toda remoção de uma avaliação MUST gerar um registro auditável
  equivalente.
- **FR-016**: Toda operação de escrita (marcar como assistido, avaliar,
  editar, remover) MUST exigir que o solicitante esteja autenticado; a
  tentativa de um usuário de editar ou remover a avaliação de outro usuário
  MUST ser rejeitada.
- **FR-017**: Tentar marcar como assistido ou avaliar um título cujo
  identificador não existe no catálogo MUST ser rejeitado com um erro claro
  ("título não encontrado"), sem criar nenhum registro de assistido/avaliação.

### Key Entities *(include if feature involves data)*

- **Título (catálogo)**: filme ou série disponível para avaliação — nome,
  tipo (filme/série), sinopse, ano de lançamento, gêneros. É administrado
  separadamente (seed/importação); esta feature apenas consulta, não
  cadastra ou edita títulos.
- **Assistido/Avaliação**: unifica "assistido" e "avaliação" em um único
  registro por par (usuário, título) — data em que foi assistido, nota
  (opcional até ser avaliado), review (opcional). Nota/review só existem
  quando o título já foi marcado como assistido; removê-los não apaga a
  marcação de assistido.
- **Perfil de exibição do usuário**: nome de exibição associado ao usuário
  autenticado, derivado automaticamente de uma claim já presente no JWT (sem
  etapa separada de configuração de perfil), usado para identificar o autor
  de uma avaliação em contextos públicos, sem expor e-mail ou identificador
  interno de autenticação.
- **Registro de auditoria**: evento imutável gerado a cada criação ou
  atualização de um registro de Assistido/Avaliação — incluindo marcar como
  assistido, avaliar, editar ou remover uma avaliação — com quem, quando, e o
  que mudou. É dado de negócio rastreável, não um log de depuração.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Um usuário consegue ir de encontrar um título a enviar uma
  avaliação (nota + review) em menos de 2 minutos.
- **SC-002**: Reenviar a mesma avaliação (retry de rede, duplo clique) nunca
  resulta em mais de um registro de avaliação para o mesmo par
  usuário/título.
- **SC-003**: 100% das criações, edições e remoções de avaliação são
  rastreáveis a um autor e um timestamp no registro de auditoria.
- **SC-004**: Avaliações exibidas publicamente nunca expõem informação
  pessoal do autor além de um nome de exibição.
- **SC-005**: Um usuário consegue localizar e editar ou remover sua própria
  avaliação a partir do seu histórico em no máximo 3 passos.
- **SC-006**: Tentar avaliar um título não assistido é rejeitado em 100% dos
  casos, sem exceção.

## Assumptions

- O catálogo de títulos é administrado separadamente (seed/importação); esta
  feature consome o catálogo apenas para leitura.
- A escala de nota é de 1 a 5, em números inteiros (sem meio ponto).
- A identidade pública do avaliador usa um nome de exibição derivado
  automaticamente de uma claim do JWT, nunca o identificador de autenticação
  bruto (`sub`) nem o e-mail (ver Clarifications).
- Remover uma avaliação apaga apenas nota e review; a marcação de "assistido"
  (incluindo a data) é preservada.
- Não há limite de tempo para editar ou remover uma avaliação depois de
  criada.
- Requisições concorrentes idênticas são resolvidas sem erro de conflito — a
  última requisição aceita define o estado final (semântica idempotente),
  nunca uma duplicata.
- Não há moderação de conteúdo de reviews nesta feature — foi explicitamente
  adiada para uma decisão futura de produto.
- A leitura do catálogo e das avaliações públicas exige um usuário
  autenticado, consistente com o restante da API.
