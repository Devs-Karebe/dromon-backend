# 08 - Mapas de Competências - MVP

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 0.1 (rascunho para alinhamento) |
| Data | 2026-11-30 |
| Escopo | MVP reduzido — demonstração e piloto Domusa (R0 mínimo + R1 recortado) |
| Depende de | 00 geral ; [01 — Visão de Produto](<01 - Visao de Produto - MVP.md>), [02 — Requisitos](<02 - Requisitos - MVP.md>), [03 — Modelo de Domínio](<03 - Modelo de Dominio - MVP.md>), [04 — Arquitetura](<04 - Arquitetura - MVP.md>), [05 — Contrato de API](<05 - Contrato de API - MVP.md>), [06 — Backlogs](<06 - Backlogs - MVP.md>), [07 — Convenções](<07 - Convencoes - MVP.md>) |
| Documento de origem | 08 — Mapas de Competências (base geral de 25/11/2026) |

Etiquetas: **[DECLARADO]** relato do idealizador; **[PROPOSTA]** sugestão para validação; **[ABERTO]** decisão pendente.

Esta é uma documentação derivada. O documento 00 e os arquivos 01 a 08 gerais permanecem intactos. Os IDs globais são referências de origem; os IDs com prefixo `MVP-` pertencem apenas a esta entrega. Para implementação do MVP, prevalece o recorte do documento 02-MVP após aprovação. Nenhuma proposta altera automaticamente o produto completo.

## Sumário

- 1. Como usar e escala
- 2. Papéis
- 3. Competências técnicas e de negócio
- 4. Mapa por épico
- 5. Matriz da equipe e plano de lacunas
- 6. Treinamento e operação

---

## 1. Como usar e escala

**[PROPOSTA]** Competências para construir, implantar e operar apenas o MVP. A equipe ainda não foi definida (MVP-AB-07); papéis podem ser acumulados.

| Nível | Descrição |
| --- | --- |
| 0 | Nenhum |
| 1 | Básico, com apoio |
| 2 | Funcional, com autonomia |
| 3 | Avançado, resolve e revisa |
| 4 | Referência, define padrões |

## 2. Papéis

| Origem | Responsabilidade |
| --- | --- |
| PAP-01/02 | Produto, requisitos e decisões pendentes |
| PAP-03/04/06 | Arquitetura, back-end, dados e transações |
| PAP-05/10 | Front-end e UX das três áreas |
| PAP-07 | Testes e conciliação |
| PAP-08/09 | Infraestrutura, segurança e privacidade |
| PAP-11/12 | Implantação, treinamento e validação com cliente |

## 3. Competências técnicas e de negócio

| ID global | Competência | Nível alvo | Aplicação |
| --- | --- | --- | --- |
| CT-01/02/03 | Banco relacional e migrações | 3 | Pessoas, pedidos e custos |
| CT-04/05 | API REST e framework | 3 | Back-end |
| CT-06/07 | Domínio e concorrência | 3 | Estados e fechamento |
| CT-08/09/10 | Autenticação e segurança | 3 | Código, sessão, escopo |
| CT-11 | Privacidade | 2 | Especiais e CSV |
| CT-12/13 | Web responsiva e acessibilidade | 2 | Três interfaces |
| CT-14/15 | Importação e exportação CSV | 2 | Cadastros e fechamento |
| CT-17/18/28 | Servidor e rede | 3 | Implantação |
| CT-19/20 | Backup e observabilidade | 3 | Continuidade |
| CT-21/22/23 | CI e testes | 3 | Qualidade e acesso |
| CT-24/25/26 | Carga, Git e documentação | 2 | Entrega |
| CN-01/07 | Operação e cadastro de pessoas | 3 | Lista nominal |
| CN-02/10 | Regras alimentares e privacidade | 3 | Validação manual segura |
| CN-03/04 | Fornecedor e custos | 2 | CSV e painel |

## 4. Mapa por épico

| Épico MVP | Competências de origem |
| --- | --- |
| MVP-E01 | CT-08/09/10, CT-17/21 |
| MVP-E02 | CT-01/03/14, CN-07 |
| MVP-E03 | CT-04/06/07/12, CN-01 |
| MVP-E04 | CT-06/07/15, CN-03 |
| MVP-E05 | CT-11, CN-02/10 |
| MVP-E07 | CT-01, CN-04 |
| MVP-E08 | CT-02/22/23, CN-04 |
| MVP-E09 | CT-01/07, CN-01 |

## 5. Matriz da equipe e plano de lacunas

| Competência | Alvo | Responsável | Nível atual | Ação |
| --- | --- | --- | --- | --- |
| Autenticação e escopo | 3 | A definir | — | Revisão e testes negativos |
| Banco e concorrência | 3 | A definir | — | Prova de fechamento transacional |
| Front-end móvel | 2 | A definir | — | Teste em aparelho real |
| CSV e custos | 2 | A definir | — | Conciliar dados fictícios |
| Segurança e privacidade | 3 | A definir | — | Revisão especializada |
| Backup e operação | 3 | A definir | — | Testar restauração |

Lacuna = máximo entre zero e alvo menos nível atual. Não atribuir níveis sem avaliar a equipe. Para competências críticas, buscar responsável avançado e segunda pessoa funcional ou apoio externo.

## 6. Treinamento e operação

| Perfil | Exercício de aceite |
| --- | --- |
| Apontador | Entrar, selecionar nomes, solicitar especial, usar código e consultar status |
| Líder | Cadastrar pessoas, emitir código, revisar especial, corrigir, fechar e baixar CSV |
| Chefia | Filtrar dia e trecho, conferir quantidade e custo estimado |
| Suporte | Restaurar backup, revogar acesso e aplicar contingência |

Antes do piloto, validar critérios alimentares com RH, layout com restaurante, custos com chefia e rede com responsável técnico. Definir substituto do líder, canal de suporte e responsáveis de privacidade. Não incluir competências de GPS, IA, microsserviços ou aplicativos nativos nesta entrega. Pendências: MVP-AB-05/06/07/08/09/12.
