# Princípios e Restrições

> Insumo direto para o `/speckit-constitution`. Estes princípios são os
> mesmos apresentados na palestra (Etapa 1: Constitution), adaptados para
> este projeto concreto.

1. **Domínio independente de framework** — o pacote `domain` não importa
   Quarkus, driver do MongoDB, nem qualquer classe de `infrastructure`. Regras
   de negócio são Java puro, testável sem subir contêiner nenhum.
2. **Toda mudança de comportamento exige teste automatizado** — sem exceção
   para "é só um ajuste pequeno". Teste de domínio (JUnit puro) para regra de
   negócio; teste de integração (Testcontainers) para o que toca Mongo/HTTP.
3. **Contratos de API são explícitos e versionados** — o OpenAPI é a fonte de
   verdade; a collection Postman é derivada dele, nunca a origem.
4. **Toda escrita de negócio é auditável** — criação/edição de `Watch` produz
   um `AuditEvent` imutável; auditoria não é um "log a mais", é dado de
   negócio com retenção e controle de acesso próprios.
5. **Dados pessoais não aparecem em log de aplicação** — e-mail, texto de
   review e qualquer identificador além do `userId` técnico ficam fora dos
   logs; o que precisa de rastreabilidade vai para o `AuditEvent`, não para o
   logger.
6. **Falhas produzem respostas observáveis e rastreáveis** — mapeadores de
   exceção centralizados, formato de erro padronizado (`problem+json`),
   `correlationId` em toda resposta de erro. Nada de stack trace cru vazando
   para o cliente.
7. **Fronteiras de camada são verificadas por regra executável** — uma regra
   ArchUnit no build falha se `domain` depender de `infrastructure`/framework;
   a arquitetura não depende de review manual para se manter limpa.
8. **Menor privilégio na autenticação** — o JWT carrega o mínimo necessário
   (`sub` + roles); nenhum endpoint de escrita fica acessível sem token
   válido; segredos de assinatura nunca são commitados.

## Fora dos princípios (não é restrição deste projeto)

- Não há meta de performance/escala definida (não é um requisito não
  funcional deste MVP) — o foco é corretude, rastreabilidade e arquitetura
  limpa, não throughput.
- Não há requisito de disponibilidade/SLA — é um projeto de estudo/portfólio,
  não um serviço em produção com usuários reais.
