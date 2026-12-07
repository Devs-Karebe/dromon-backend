# 06 - Backlogs - MVP

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 0.1 (rascunho para alinhamento) |
| Data | 2026-11-30 |
| Escopo | MVP reduzido — demonstração e piloto Domusa (R0 mínimo + R1 recortado) |
| Depende de | 00 geral ; [01 — Visão de Produto](<01 - Visao de Produto - MVP.md>), [02 — Requisitos](<02 - Requisitos - MVP.md>), [03 — Modelo de Domínio](<03 - Modelo de Dominio - MVP.md>), [04 — Arquitetura](<04 - Arquitetura - MVP.md>), [05 — Contrato de API](<05 - Contrato de API - MVP.md>) |
| Documento de origem | 06 — Backlogs (base geral de 25/11/2026) |

Etiquetas: **[DECLARADO]** relato do idealizador; **[PROPOSTA]** sugestão para validação; **[ABERTO]** decisão pendente.

Esta é uma documentação derivada. O documento 00 e os arquivos 01 a 08 gerais permanecem intactos. Os IDs globais são referências de origem; os IDs com prefixo `MVP-` pertencem apenas a esta entrega. Para implementação do MVP, prevalece o recorte do documento 02-MVP após aprovação. Nenhuma proposta altera automaticamente o produto completo.

## Sumário

- 1. Como usar e priorização
- 2. Épicos e ordem de execução
- 3. Histórias de usuário e critérios de aceite
- 4. Itens técnicos
- 5. Teste de aceitação integrado
- 6. Definição de pronto
- 7. Bloqueios e dependências
- 8. Entrega e demonstração

---

## 1. Como usar e priorização

**[PROPOSTA]** Backlog exclusivo do MVP reduzido. R0 mínimo e R1 recortado; todos os itens abaixo são essenciais para a entrega funcional. Sem estimativa ou prazo até equipe/pilha/volume. Épicos globais são referenciados, não renumerados no catálogo geral. Histórias usam IDs locais e formato Como / Quero / Para.

## 2. Épicos e ordem de execução

| Épico local | Nome | Etapa | Requisitos |
| --- | --- | --- | --- |
| MVP-E01 | Fundação e acesso | R0 | MVP-RF-01, MVP-RF-02 |
| MVP-E02 | Organização e pessoas | R1 | MVP-RF-03, MVP-RF-04 |
| MVP-E03 | Pedido nominal e código | R1 | MVP-RF-05, MVP-RF-06, MVP-RF-07 |
| MVP-E04 | Revisão e exportação | R1 | MVP-RF-08, MVP-RF-09, MVP-RF-13 |
| MVP-E05 | Especiais | R1 | MVP-RF-10 |
| MVP-E07 | Preços | R1 | MVP-RF-12 |
| MVP-E08 | KPIs e auditoria | R1 | MVP-RF-14, MVP-RF-15 |
| MVP-E09 | Qualidade dos dados | R1 | MVP-RF-11 |

Sequência sugerida: fundação e acesso → estrutura e pessoas → pedido nominal/código → painel e revisão/especiais/duplicidade → preço e fechamento CSV → dashboard e homologação. Auditoria e testes começam na fundação e acompanham cada etapa. Preço pode ser implementado paralelamente ao painel.

## 3. Histórias de usuário e critérios de aceite

### MVP-US-001 — Autenticação

- **Épico:** MVP-E01. **Requisito:** MVP-RF-01 (global: RF-01). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como Todos, quero entrar com minha conta para acessar apenas meu painel.
- **Aceite:** Dado login inicial válido, quando entrar, então exigir troca antes de acessar funções; senha anterior deixa de funcionar.
- **Implementação:** identity; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-002 — Gestão de acessos

- **Épico:** MVP-E01. **Requisito:** MVP-RF-02 (global: RF-17). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como LID, quero criar e manter contas de apontadores para controlar o acesso.
- **Aceite:** Dado apontador desativado, quando tentar enviar pedido, então negar mesmo com sessão antiga.
- **Implementação:** identity; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-003 — Departamentos e trechos

- **Épico:** MVP-E02. **Requisito:** MVP-RF-03 (global: RF-03). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como LID, quero configurar os locais de pedido para organizar a operação.
- **Aceite:** Dado apontador atribuído ao trecho A, quando consultar o trecho B sem atribuição, então negar.
- **Implementação:** organization; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-004 — Base de funcionários

- **Épico:** MVP-E02. **Requisito:** MVP-RF-04 (global: RF-02, RF-18). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como LID, quero carregar a base de funcionários para evitar redigitar nomes.
- **Aceite:** Dado mesmo CSV confirmado duas vezes, quando listar funcionários, então não há duplicados; linhas inválidas têm motivo e não são gravadas.
- **Implementação:** people / importer; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-005 — Pedido nominal

- **Épico:** MVP-E03. **Requisito:** MVP-RF-05 (global: RF-04). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como APO, quero montar a lista de quem vai comer para pedir sem redigitar nomes.
- **Aceite:** Dado três nomes selecionados, quando salvar rascunho, então total é três; nome repetido na lista é recusado.
- **Implementação:** ordering; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-006 — Código de autorização

- **Épico:** MVP-E03. **Requisito:** MVP-RF-06 (global: RF-07, AB-08). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como LID / APO, quero confirmar o envio com código válido para autorizar o pedido.
- **Aceite:** Dado código incorreto, expirado, revogado ou de outro local, quando enviar, então não mudar estado; código válido e usuário autorizado permitem envio uma única vez por versão.
- **Implementação:** ordering; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-007 — Acompanhamento e corte simples

- **Épico:** MVP-E03. **Requisito:** MVP-RF-07 (global: RF-04, RF-05, RF-13). **Prioridade:** Essencial. **Origem:** [PROPOSTA].
- **História:** Como APO / LID, quero acompanhar o pedido e corrigir o rascunho dentro do prazo.
- **Aceite:** Dado pedido enviado ou corte atingido, quando apontador tentar editar, então negar; líder pode ajustar até fechamento.
- **Implementação:** ordering / organization; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-008 — Painel operacional

- **Épico:** MVP-E04. **Requisito:** MVP-RF-08 (global: RF-20). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como LID, quero ver todas as solicitações para consolidar o dia.
- **Aceite:** Dado dois locais com pedidos enviados e um sem pedido, quando abrir painel, então os três locais e seus estados aparecem.
- **Implementação:** ordering; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-009 — Revisão e ajustes

- **Épico:** MVP-E04. **Requisito:** MVP-RF-09 (global: RF-08, RF-05). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como LID, quero revisar e corrigir pedidos para fechar quantidades corretas.
- **Aceite:** Dado pedido aprovado, quando líder alterar uma linha, então retorna a enviado para revisão; histórico mantém antes/depois e motivo.
- **Implementação:** ordering; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-010 — Validação de especial

- **Épico:** MVP-E05. **Requisito:** MVP-RF-10 (global: RF-09, RN-06). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como APO / LID, quero validar cada preparo especial para entregar somente refeições adequadas.
- **Aceite:** Dado quatro especiais, quando líder valida três e recusa com substituição segura o quarto, então ficam três especiais e um padrão, com quatro pessoas e decisões registradas.
- **Implementação:** dietary / ordering; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-011 — Controle de duplicidade

- **Épico:** MVP-E09. **Requisito:** MVP-RF-11 (global: RF-12). **Prioridade:** Essencial. **Origem:** [PROPOSTA].
- **História:** Como LID / SIS, quero identificar nomes repetidos para evitar cobrança duplicada.
- **Aceite:** Dado mesma pessoa em dois pedidos, quando líder tentar fechar sem resolver, então bloquear e indicar pendência.
- **Implementação:** ordering; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-012 — Preço unitário

- **Épico:** MVP-E07. **Requisito:** MVP-RF-12 (global: RF-19). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como LID, quero configurar o valor da marmita para calcular custos.
- **Aceite:** Dado fechamento com preço 20,00 e nova vigência 22,00, quando consultar histórico, então custo fechado anterior permanece 20,00 por linha.
- **Implementação:** supply; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-013 — Consolidar e exportar CSV

- **Épico:** MVP-E04. **Requisito:** MVP-RF-13 (global: RF-21, RF-10 (saída parcial)). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como LID, quero gerar lista consolidada para encaminhar ao restaurante.
- **Aceite:** Dado pedidos aprovados sem pendências e com preço, quando fechar, então CSV e totais correspondem às linhas; repetir download não cria novo fechamento.
- **Implementação:** supply / ordering; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-014 — Dashboard de custos

- **Épico:** MVP-E08. **Requisito:** MVP-RF-14 (global: RF-11). **Prioridade:** Essencial. **Origem:** [DECLARADO].
- **História:** Como CHE, quero consultar volumes e custos para acompanhar despesas.
- **Aceite:** Dado 10 linhas fechadas a 20,00, quando filtrar o dia, então exibir 10 marmitas e R$ 200,00; pedidos pendentes não entram no custo fechado.
- **Implementação:** reporting; interface conforme perfil, validação no servidor, testes positivos e negativos.

### MVP-US-015 — Histórico e auditoria

- **Épico:** MVP-E08. **Requisito:** MVP-RF-15 (global: RF-14, RF-24). **Prioridade:** Essencial. **Origem:** [PROPOSTA].
- **História:** Como SIS / LID, quero consultar o histórico para conferir quem fez cada alteração.
- **Aceite:** Dado ajuste com motivo, quando consultar histórico, então ver autor, horário e alteração; sem senha, código ou diagnóstico.
- **Implementação:** audit; interface conforme perfil, validação no servidor, testes positivos e negativos.

## 4. Itens técnicos

| Origem global | Tarefa mínima | Critério de pronto |
| --- | --- | --- |
| TC-001/002 | Repositório, esquema e migrações | Instalação limpa e migrações testadas |
| TC-003/004/014 | Ambientes, CI e dados fictícios | Build, lint e testes automáticos |
| TC-005/006 | Saúde, logs, backup externo | Restauração comprovada e alertas básicos |
| TC-007/008/009 | Isolamento, auditoria e proteção de dados | Tentativas cruzadas negadas; trilha sem segredos |
| TC-010/012 | Contingência, privacidade e resposta a incidentes | Procedimento aprovado antes de dados reais |
| TC-011/013 | Carga e contrato OpenAPI | Volume acordado e contrato validado |

## 5. Teste de aceitação integrado

| Cenário | Resultado esperado |
| --- | --- |
| Login pré-criado e senha inicial | Troca obrigatória; acesso correto por perfil |
| Cadastro/importação repetida | Sem duplicação; relatório de rejeições |
| Pedido de local não atribuído | 403, sem alteração |
| Código incorreto, expirado e revogado | Recusa; tentativas limitadas |
| Toque duplo ou timeout de envio | Um único efeito |
| Quatro especiais, três aceitos e um indevido | Três especiais, um padrão seguro, quatro pessoas |
| Dúvida alimentar | Pendente, bloqueia fechamento |
| Mesmo nome em dois pedidos | Bloqueio até resolução pelo líder |
| Ajuste de pedido aprovado | Volta para revisão, histórico registrado |
| Fechamento de dez marmitas a R$ 20,00 | Dez linhas, R$ 200,00 no painel, CSV coerente |
| Alterar preço após fechamento | Custo histórico e CSV inalterados |
| Chefia tenta editar pedido | Negado; sem acesso aos detalhes sensíveis |
| Rede/servidor indisponível | Procedimento manual e conciliação testados |

## 6. Definição de pronto

- História atende aceite e permissões; testes de unidade/integração/contrato aplicáveis passam.
- Código revisado, migração e documentação atualizadas; sem dados reais nos testes.
- Fluxo móvel e estados de carregamento/erro testados; preço, quantidade e CSV conferidos.
- Segurança e privacidade revisadas, sem segredos em logs; backup restaurado antes de operação real.
- Piloto só avança após aprovação dos responsáveis e resolução dos bloqueios relevantes.

## 7. Bloqueios e dependências

| Pendência | Impacto |
| --- | --- |
| MVP-AB-01 | MVP-US-006: validade/distribuição do código |
| MVP-AB-02/11 | MVP-US-012/014: preço e limites de métricas |
| MVP-AB-03 | MVP-US-004: CSV real |
| MVP-AB-04/10 | MVP-US-007/009/013: cortes e exceções |
| MVP-AB-05/12 | MVP-US-010/015: validação e privacidade |
| MVP-AB-06/07 | Fundação, carga, prazo e ambiente |
| MVP-AB-08/09 | Contingência do líder e layout de exportação |

## 8. Entrega e demonstração

R0: ambiente, perfis e contas. R1: fluxo completo funcional com os três painéis, CSV, auditoria e custo. Demonstração usa dados fictícios; piloto real exige conferência paralela e critérios aprovados. Não incluir recorrência, portal do restaurante, transferências automatizadas, notificações, GPS, IA ou módulos financeiros completos sem mudança formal de escopo.
