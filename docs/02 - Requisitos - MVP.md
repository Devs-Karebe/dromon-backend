# 02 - Requisitos - MVP

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 0.1 (rascunho para alinhamento) |
| Data | 2026-11-30 |
| Escopo | MVP reduzido — demonstração e piloto Domusa (R0 mínimo + R1 recortado) |
| Depende de | 00 geral ; [01 — Visão de Produto](<01 - Visao de Produto - MVP.md>) |
| Documento de origem | 02 — Requisitos (base geral de 25/11/2026) |

Etiquetas: **[DECLARADO]** relato do idealizador; **[PROPOSTA]** sugestão para validação; **[ABERTO]** decisão pendente.

Esta é uma documentação derivada. O documento 00 e os arquivos 01 a 08 gerais permanecem intactos. Os IDs globais são referências de origem; os IDs com prefixo `MVP-` pertencem apenas a esta entrega. Para implementação do MVP, prevalece o recorte do documento 02-MVP após aprovação. Nenhuma proposta altera automaticamente o produto completo.

## Sumário

- 1. Introdução e convenções
- 2. Perfis de acesso
- 3. Requisitos funcionais
- 4. Regras de negócio
- 5. Requisitos não funcionais
- 6. Restrições e premissas
- 7. Catálogo de indicadores
- 8. Importação e exportação
- 9. Matriz de permissões
- 10. Matriz de rastreabilidade
- 11. Pontos em aberto do MVP

---

## 1. Introdução e convenções

Este catálogo contém apenas os requisitos implementáveis desta entrega. O prefixo `MVP-` evita redefinir IDs do catálogo global. A coluna de origem conserva a rastreabilidade com o documento 02 geral. Critérios de aceite são propostas de teste mesmo quando o comportamento é declarado. Todos os RF abaixo são essenciais para o recorte proposto.

## 2. Perfis de acesso

| ID global | Perfil | Código | Escopo |
| --- | --- | --- | --- |
| PF-02 | Apontador / responsável | `SEGMENT_CLERK` (APO) | Locais atribuídos |
| PF-03 | Líder de refeições | `MEAL_LEADER` (LID) | Empresa piloto, operação |
| PF-04 | Chefia | `MANAGEMENT` (CHE) | Empresa piloto, consulta gerencial |

SIS é ação interna do sistema, não um quarto perfil. Funcionário é pessoa cadastrada, sem acesso por padrão. Restaurante é destinatário externo do CSV.

## 3. Requisitos funcionais

### MVP-RF-01 — Autenticação

- **Descrição:** Entrar com credencial individual pré-configurada; trocar senha inicial no primeiro acesso; sair. Sem cadastro público.
- **Perfis:** Todos. **Prioridade:** Essencial. **Épico:** MVP-E01. **Origem:** [DECLARADO]. **Referência global:** RF-01.
- **Critério de aceite:** Dado login inicial válido, quando entrar, então exigir troca antes de acessar funções; senha anterior deixa de funcionar.

### MVP-RF-02 — Gestão de acessos

- **Descrição:** Criar e desativar contas de apontador, vincular pessoa e escopo, redefinir senha temporária. Primeiro líder e chefia provisionados por implantação, sem tela administrativa extra [PROPOSTA].
- **Perfis:** LID. **Prioridade:** Essencial. **Épico:** MVP-E01. **Origem:** [DECLARADO]. **Referência global:** RF-17.
- **Critério de aceite:** Dado apontador desativado, quando tentar enviar pedido, então negar mesmo com sessão antiga.

### MVP-RF-03 — Departamentos e trechos

- **Descrição:** Cadastrar e desativar departamentos e trechos; atribuir apontadores a um ou mais locais. Departamento sem trecho é local válido. Cargos e geração automática de faixas ficam depois [PROPOSTA].
- **Perfis:** LID. **Prioridade:** Essencial. **Épico:** MVP-E02. **Origem:** [DECLARADO]. **Referência global:** RF-03.
- **Critério de aceite:** Dado apontador atribuído ao trecho A, quando consultar o trecho B sem atribuição, então negar.

### MVP-RF-04 — Base de funcionários

- **Descrição:** Cadastrar, editar, desativar e importar lista CSV com identificador estável, nome, departamento e trecho quando aplicável. Prévia e relatório simples [PROPOSTA]. Pessoas importadas não recebem login automaticamente.
- **Perfis:** LID. **Prioridade:** Essencial. **Épico:** MVP-E02. **Origem:** [DECLARADO]. **Referência global:** RF-02, RF-18.
- **Critério de aceite:** Dado mesmo CSV confirmado duas vezes, quando listar funcionários, então não há duplicados; linhas inválidas têm motivo e não são gravadas.

### MVP-RF-05 — Pedido nominal

- **Descrição:** Selecionar local autorizado, data do dia e pessoas ativas; cada linha representa uma marmita para uma pessoa; total calculado. Permitir solicitação de preparo especial por linha.
- **Perfis:** APO. **Prioridade:** Essencial. **Épico:** MVP-E03. **Origem:** [DECLARADO]. **Referência global:** RF-04.
- **Critério de aceite:** Dado três nomes selecionados, quando salvar rascunho, então total é três; nome repetido na lista é recusado.

### MVP-RF-06 — Código de autorização

- **Descrição:** Líder emite código de seis dígitos; apontador informa ao enviar pedido coletivo. Validade diária ou semanal e distribuição pendentes. Escopo por local, revogação, limite de tentativas e entrega externa são propostas.
- **Perfis:** LID / APO. **Prioridade:** Essencial. **Épico:** MVP-E03. **Origem:** [DECLARADO]. **Referência global:** RF-07, AB-08.
- **Critério de aceite:** Dado código incorreto, expirado, revogado ou de outro local, quando enviar, então não mudar estado; código válido e usuário autorizado permitem envio uma única vez por versão.

### MVP-RF-07 — Acompanhamento e corte simples

- **Descrição:** Apontador consulta pedidos de seu escopo; edita rascunho até corte único configurado pelo líder; depois do envio somente líder ajusta. Recusa pode devolver a rascunho antes do corte, exigindo novo código.
- **Perfis:** APO / LID. **Prioridade:** Essencial. **Épico:** MVP-E03. **Origem:** [PROPOSTA]. **Referência global:** RF-04, RF-05, RF-13.
- **Critério de aceite:** Dado pedido enviado ou corte atingido, quando apontador tentar editar, então negar; líder pode ajustar até fechamento.

### MVP-RF-08 — Painel operacional

- **Descrição:** Listar pedidos por data, departamento, trecho, autor e estado, com contagem de linhas especiais pendentes e locais sem pedido. Atualização por consulta simples [PROPOSTA].
- **Perfis:** LID. **Prioridade:** Essencial. **Épico:** MVP-E04. **Origem:** [DECLARADO]. **Referência global:** RF-20.
- **Critério de aceite:** Dado dois locais com pedidos enviados e um sem pedido, quando abrir painel, então os três locais e seus estados aparecem.

### MVP-RF-09 — Revisão e ajustes

- **Descrição:** Aprovar, ajustar, recusar ou cancelar pedido antes do fechamento; adicionar/remover linhas nominais e criar pedido diretamente se necessário [PROPOSTA], registrando motivo e autoria; ajustes após aprovação exigem reaprovação.
- **Perfis:** LID. **Prioridade:** Essencial. **Épico:** MVP-E04. **Origem:** [DECLARADO]. **Referência global:** RF-08, RF-05.
- **Critério de aceite:** Dado pedido aprovado, quando líder alterar uma linha, então retorna a enviado para revisão; histórico mantém antes/depois e motivo.

### MVP-RF-10 — Validação de especial

- **Descrição:** Apontador sinaliza preparo solicitado; líder avalia individualmente e aprova especial ou recusa especial substituindo por padrão para a mesma pessoa, sem duplicar. Se houver dúvida de segurança alimentar, manter pendência e consultar RH/pessoa antes de substituir [PROPOSTA].
- **Perfis:** APO / LID. **Prioridade:** Essencial. **Épico:** MVP-E05. **Origem:** [DECLARADO]. **Referência global:** RF-09, RN-06.
- **Critério de aceite:** Dado quatro especiais, quando líder valida três e recusa com substituição segura o quarto, então ficam três especiais e um padrão, com quatro pessoas e decisões registradas.

### MVP-RF-11 — Controle de duplicidade

- **Descrição:** Detectar pessoa repetida na data da refeição entre pedidos ativos; líder resolve removendo a linha redundante antes de aprovar/fechar. Exceção de duas marmitas fica fora.
- **Perfis:** LID / SIS. **Prioridade:** Essencial. **Épico:** MVP-E09. **Origem:** [PROPOSTA]. **Referência global:** RF-12.
- **Critério de aceite:** Dado mesma pessoa em dois pedidos, quando líder tentar fechar sem resolver, então bloquear e indicar pendência.

### MVP-RF-12 — Preço unitário

- **Descrição:** Definir preço da marmita em BRL com início de vigência; preservar histórico. Preço único padrão e especial como premissa inicial a validar; se preço distinto necessário, configurar valores separados antes do piloto.
- **Perfis:** LID. **Prioridade:** Essencial. **Épico:** MVP-E07. **Origem:** [DECLARADO]. **Referência global:** RF-19.
- **Critério de aceite:** Dado fechamento com preço 20,00 e nova vigência 22,00, quando consultar histórico, então custo fechado anterior permanece 20,00 por linha.

### MVP-RF-13 — Consolidar e exportar CSV

- **Descrição:** Prévia consolidada de pedidos aprovados da data; fechamento gera versão imutável e CSV para envio manual pelo líder. Registrar envio manual separadamente; restaurante sem login.
- **Perfis:** LID. **Prioridade:** Essencial. **Épico:** MVP-E04. **Origem:** [DECLARADO]. **Referência global:** RF-21, RF-10 (saída parcial).
- **Critério de aceite:** Dado pedidos aprovados sem pendências e com preço, quando fechar, então CSV e totais correspondem às linhas; repetir download não cria novo fechamento.

### MVP-RF-14 — Dashboard de custos

- **Descrição:** Mostrar quantidade de pedidos e marmitas, padrão/especial, custo estimado total e médio, por dia/período/trecho/departamento e autoria; separar fechado e pendente.
- **Perfis:** CHE. **Prioridade:** Essencial. **Épico:** MVP-E08. **Origem:** [DECLARADO]. **Referência global:** RF-11.
- **Critério de aceite:** Dado 10 linhas fechadas a 20,00, quando filtrar o dia, então exibir 10 marmitas e R$ 200,00; pedidos pendentes não entram no custo fechado.

### MVP-RF-15 — Histórico e auditoria

- **Descrição:** Registrar criação, envio, ajustes, validação, aprovação, fechamento, configuração e acesso sensível; consulta operacional pelo líder, chefia vê autoria sem dados sensíveis.
- **Perfis:** SIS / LID. **Prioridade:** Essencial. **Épico:** MVP-E08. **Origem:** [PROPOSTA]. **Referência global:** RF-14, RF-24.
- **Critério de aceite:** Dado ajuste com motivo, quando consultar histórico, então ver autor, horário e alteração; sem senha, código ou diagnóstico.

## 4. Regras de negócio

| ID local | Regra | Origem global | Etiqueta |
| --- | --- | --- | --- |
| MVP-RN-01 | Somente líder aprova, ajusta, fecha e registra envio. Chefia consulta. | RN-01 | DECLARADO |
| MVP-RN-02 | Apontador só opera em locais atribuídos; servidor valida o escopo em toda chamada. | RN-02 | DECLARADO / PROPOSTA |
| MVP-RN-03 | Uma linha nominal ativa = uma marmita; total derivado; sem extras anônimos. | RN-03 | DECLARADO / PROPOSTA |
| MVP-RN-04 | Corte configurável único; após submissão apontador não edita salvo devolução antes do corte. Líder ajusta até fechamento. | RN-04 | PROPOSTA |
| MVP-RN-05 | Uma pessoa por dia/tipo de refeição em pedidos fecháveis; duplicidade pendente bloqueia aprovação e fechamento. | RN-05 | PROPOSTA |
| MVP-RN-06 | Especial só é efetivo após decisão humana. Recusa substitui por padrão seguro; dúvida alimentar bloqueia fechamento da linha até resolução. | RN-06 | DECLARADO / PROPOSTA |
| MVP-RN-07 | Código de seis dígitos é exigido ao submeter pedido do apontador; não substitui login. Escopo e validade verificados no servidor. | RN-07 / AB-08 (recorte alterado) | DECLARADO / PROPOSTA |
| MVP-RN-08 | Senha inicial de uso único; troca obrigatória e revogação de sessões em desativação/reset. | RN-10 | DECLARADO / PROPOSTA |
| MVP-RN-09 | Ajustes e decisões têm autor, instante, motivo quando aplicável e histórico sem segredos. | RN-12 | PROPOSTA |
| MVP-RN-10 | Fechamento é imutável; download repetido não altera pedido; envio manual é registro separado. | RN-13 | PROPOSTA |
| MVP-RN-11 | Isolar dados por empresa mesmo com piloto único. | RN-14 | PROPOSTA |
| MVP-RN-12 | Acesso mínimo ao preparo especial; sem diagnóstico, religião, laudo ou motivo sensível no CSV/dashboard. | RN-15 | PROPOSTA |
| MVP-RN-13 | Custo fechado = soma dos preços unitários congelados por linha; preço ausente bloqueia fechamento. | RN-16 | PROPOSTA |
| MVP-RN-14 | Importação por identificador estável; ausência em CSV não exclui pessoa; desativação preserva histórico. | RN-17 | PROPOSTA |
| MVP-RN-15 | Não desativar último líder ativo; não permitir autoelevação de perfil. | RN-20 | PROPOSTA |

## 5. Requisitos não funcionais

Metas herdadas como propostas a validar, não garantias contratadas.

| Origem global | Aplicação no MVP | Aceite proposto |
| --- | --- | --- |
| RNF-01, RNF-03, RNF-14, RNF-16 | Web responsiva, acessível, fluxo em até três etapas | Testar celular real; alvo p95 de leitura 2 s/gravação 1 s; teclado e contraste |
| RNF-02, RNF-12, RNF-15 | Disponibilidade e rede variável | Medir volume e janela; retentativa segura; testar carga com volume acordado |
| RNF-04, RNF-08 | Autenticação, TLS, permissões, isolamento e limite de tentativas | Testes de acesso indevido, códigos inválidos, revogação e empresa cruzada |
| RNF-05, RNF-18 | Privacidade e retenção | Política validada antes de dados reais; acesso mínimo e trilha |
| RNF-06, RNF-09 | Auditoria e manutenção | Testes de regras críticas e migrações; histórico protegido |
| RNF-07, RNF-10, RNF-11 | Backup, observabilidade e portabilidade | Cópia externa cifrada, restauração testada; health check e logs; alvo RPO 15 min / RTO 2 h a validar |
| RNF-13, RNF-17 | Data civil local, UTC para instantes; pt-BR | Testar virada de dia e exibir BRL/português |

## 6. Restrições e premissas

- RS-01/02: servidor dedicado informado na base geral (16 GB RAM, 250 GB de armazenamento); capacidade e exposição ainda não validadas.
- RS-04: lista inicial de funcionários disponível em CSV, formato real pendente.
- RS-05: rotina diária de pedidos; não assumir os horários do processo antigo como configuração final.
- PR-02: um tipo de refeição (almoço) e preço único inicialmente [PROPOSTA], a confirmar.
- PR-03: empresa única, `company_id` preservado [PROPOSTA].
- PR-05/06: envio manual e web responsiva online [PROPOSTA].

## 7. Catálogo de indicadores

| ID global | Indicador | Cálculo / população | Recorte |
| --- | --- | --- | --- |
| KPI-01 | Pedidos fechados | Contar pedidos distintos incluídos em fechamento | Data/local/autor |
| KPI-02 | Marmitas fechadas | Contar linhas efetivas; separar padrão/especial | Data/local |
| KPI-03 | Custo total e médio estimado | Somar preço congelado; dividir pelo total de linhas (nulo se zero) | Data/local |
| KPI-04 | Custo por local | Somar custo fechado por departamento e trecho sem dupla contagem | Data/período |
| KPI-05 | Autoria | Pedidos fechados por autor original; ajuste tem autor próprio | Data/local |
| KPI-07/08 (operacional) | Pendências | Duplicidades e especiais pendentes, fora de custo fechado | Data/local |

**[PROPOSTA]** Mostrar quantidade pendente à parte. Sem fatura, pagamento, receita, referência de economia ou confirmação de consumo, não chamar custo de gasto realizado, lucro ou rentabilidade.

## 8. Importação e exportação

Entrada proposta UTF-8, delimitador `;`: `external_id;name;department;segment;is_active`. Identificador, nome, departamento e situação obrigatórios; trecho obrigatório quando departamento usa trechos. Prévia, confirmação, relatório de criados/atualizados/sem mudança/rejeitados. Sem criar contas automaticamente. Locais devem existir. Não apagar ausentes.

Saída proposta UTF-8, delimitador `;`, uma linha por marmita: `meal_date;department;segment;person_name;meal_kind;preparation;quantity`. Nome condicionado à necessidade de identificação no restaurante (MVP-AB-09); se não necessário, substituir por referência operacional acordada. Sem dados médicos, religiosos, códigos, senhas ou preços na exportação do fornecedor. Escapar delimitadores e fórmulas de planilha. Uma prévia interna apresenta os totais por local e tipo; CSV final corresponde ao fechamento.

## 9. Matriz de permissões

| Ação | APO | LID | CHE |
| --- | --- | --- | --- |
| Login e própria senha | Sim | Sim | Sim |
| Gerenciar contas de apontador, locais, pessoas/importação | Não | Sim | Não |
| Listar pessoas | Escopo / mínimo | Empresa | Não |
| Emitir e revogar código | Não | Sim | Não |
| Montar/submeter pedido | Escopo com código | Criação excepcional auditada | Não |
| Ler pedido / estado | Escopo | Empresa | Agregado/autoria |
| Ajustar, aprovar, cancelar, validar especial | Não | Sim antes de fechar | Não |
| Configurar preço e corte | Não | Sim | Não |
| Fechar, baixar CSV e registrar envio | Não | Sim | Não |
| Consultar dashboard gerencial | Não | Valores operacionais | Sim |
| Histórico | Próprio escopo sem dados sensíveis | Operacional | Autoria/agregados |

## 10. Matriz de rastreabilidade

| Requisito MVP | Origem global | Épico MVP | Módulo |
| --- | --- | --- | --- |
| MVP-RF-01 | RF-01 | MVP-E01 | identity |
| MVP-RF-02 | RF-17 | MVP-E01 | identity |
| MVP-RF-03 | RF-03 | MVP-E02 | organization |
| MVP-RF-04 | RF-02, RF-18 | MVP-E02 | people / importer |
| MVP-RF-05 | RF-04 | MVP-E03 | ordering |
| MVP-RF-06 | RF-07, AB-08 | MVP-E03 | ordering |
| MVP-RF-07 | RF-04, RF-05, RF-13 | MVP-E03 | ordering / organization |
| MVP-RF-08 | RF-20 | MVP-E04 | ordering |
| MVP-RF-09 | RF-08, RF-05 | MVP-E04 | ordering |
| MVP-RF-10 | RF-09, RN-06 | MVP-E05 | dietary / ordering |
| MVP-RF-11 | RF-12 | MVP-E09 | ordering |
| MVP-RF-12 | RF-19 | MVP-E07 | supply |
| MVP-RF-13 | RF-21, RF-10 (saída parcial) | MVP-E04 | supply / ordering |
| MVP-RF-14 | RF-11 | MVP-E08 | reporting |
| MVP-RF-15 | RF-14, RF-24 | MVP-E08 | audit |

## 11. Pontos em aberto do MVP

Este registro é local; não edita o Apêndice B do documento 00 geral. Cada linha segue aberta até validação explícita.

| ID local | Origem global | Pergunta | Validador sugerido | Premissa provisória [PROPOSTA] |
| --- | --- | --- | --- | --- |
| MVP-AB-01 | AB-08 | Validade diária ou semanal; escopo do código e canal de distribuição | LID / idealizador | Código por local, diário como recomendação; configurar uma opção no piloto. |
| MVP-AB-02 | AB-10, AB-03 | Preço igual para padrão e especial? Outros tipos de refeição? | LID / financeiro | Um almoço e um preço; se houver diferença, rever modelo antes de uso real. |
| MVP-AB-03 | AB-11 | Colunas e chave única do CSV real | RH / LID | Usar matrícula ou identificador estável; fornecer modelo provisório. |
| MVP-AB-04 | AB-13, AB-05 | Horário de corte, possibilidade de ajustes depois de enviar e exceções pós-fechamento | LID | Um corte, ajustes do líder até fechar; pós-fechamento fora do fluxo normal. |
| MVP-AB-05 | AB-16, AB-22, AB-27 | Evidência e critérios para especiais; acesso, retenção e encaminhamento de dúvida de segurança | RH / LID / jurídico | Sem laudos anexados; registrar decisão e referência mínima quando autorizada. |
| MVP-AB-06 | AB-07, AB-09, AB-17, AB-24 | Volume, conectividade, local do servidor e acesso remoto | Equipe / cliente | Medir antes do piloto; web responsiva online e contingência manual. |
| MVP-AB-07 | AB-23, AB-26 | Pilha, equipe, responsabilidades e estimativas | Idealizador | Monólito modular e PostgreSQL propostos, sem data de entrega. |
| MVP-AB-08 | AB-14, AB-15 | Substituto do líder e acesso financeiro do líder | Cliente | Chefia somente leitura gerencial; líder vê valores para configuração e fechamento. |
| MVP-AB-09 | AB-04, AB-02 | Layout CSV aceito, nomes necessários e canal de envio | LID / restaurante | CSV manual, por local e preparo; nomes só se necessários para entrega. |
| MVP-AB-10 | AB-21, AB-05 | Extras sem nome e pedidos complementares necessários no piloto? | LID | Adiar ambos; tratar exceção em contingência documentada. |
| MVP-AB-11 | AB-03 | Fonte de gasto faturado, economia, orçamento ou rentabilidade | Chefia / financeiro | Sem integração financeira; mostrar custo estimado, não lucro. |
| MVP-AB-12 | RNF-18, AB-27 | Retenção, privacidade e autorização do piloto com dados reais | Cliente / jurídico | Aprovar política antes de usar dados reais. |
