# 02 - Requisitos - MVP

| Campo | Valor |
|---|---|
| Projeto | DROMOS |
| Versão | 0.2 — revisão para validação |
| Data | 2026-12-03 |
| Escopo | Operação inicial de refeições em uma empresa |
| Depende de | 00 geral; 01 — Visão de Produto — MVP |

**[DECLARADO]** decisão relatada pelo idealizador; **[PROPOSTA]** solução técnica ou operacional sugerida; **[ABERTO]** política pendente de confirmação. Esta revisão substitui o recorte 0.1 para fins de alinhamento, após aprovação, sem alterar a documentação geral. IDs antigos são preservados como referência, não como compromisso de implementar todas as funcionalidades anteriores.

## 1. Objetivo e entregas

Validar o fluxo líder → apontador → líder → restaurante, com pedidos nominais e conferência de refeições especiais. Uma empresa é atendida inicialmente; não há administração de múltiplas empresas. O gerente acompanha indicadores em entrega posterior.

- E1: contas, funcionários, locais/trechos e códigos de autorização.
- E2: solicitação, revisão, aprovação, consolidação e registro de encaminhamento; custo informado pelo líder quando disponível.
- E3: dashboard gerencial, após validação de E1 e E2.

## 2. Perfis

| Perfil | Código | Responsabilidade |
|---|---|---|
| Apontador | `SEGMENT_CLERK` | Funcionário autorizado; solicita refeições somente para o local atribuído e consulta seus pedidos. |
| Líder de refeição | `MEAL_LEADER` | Gerencia cadastros, acessos, códigos, pedidos, especiais, custos e encaminhamento. |
| Gerente / chefia | `MANAGEMENT` | Consulta gerencial, sem edição operacional. Dashboard em E3. |

[DECLARADO] Líder e gerente são provisionados pelo desenvolvedor; não existe cadastro público. Funcionário sem conta ativa de apontador não pode solicitar, mesmo com código válido. RH e restaurante não possuem acesso ao sistema neste recorte.

## 3. Requisitos funcionais e aceite

| ID (origem 0.1) | Entrega | Requisito e aceite mínimo |
|---|---|---|
| MVP-RF-01 | E1 | Autenticar contas internas. [PROPOSTA] Senha inicial temporária, troca obrigatória e logout. Conta inválida/inativa não acessa funções. |
| MVP-RF-02 | E1 | Líder seleciona funcionário e concede/revoga acesso de apontador. Desativação impede novos pedidos, inclusive com sessão anterior. |
| MVP-RF-03 | E1 | Catalogar locais e trechos a partir das listas do líder. Apontador possui um local atribuído inicialmente; servidor rejeita pedido para outro. Hierarquia e layout reais pendentes. |
| MVP-RF-04 | E1 | Catalogar funcionários provenientes do RH. [PROPOSTA] Cadastro simples e importação por colagem tabular, CSV ou Excel após definição das colunas; validar antes de persistir, não duplicar nem excluir ausentes automaticamente. |
| MVP-RF-06 | E1/E2 | Líder gera código de seis caracteres [PROPOSTA], diário ou semanal; apontador informa no envio. Código válido pode ser reutilizado no período; inválido, expirado ou revogado não autoriza. Escopo, formato e cálculo de validade pendentes. |
| MVP-RF-05 | E2 | Formulário nominal com data de consumo, tipo de refeição, funcionários e marcação de especial. Um item por funcionário no pedido. Salvar somente no envio válido; total calculado pelo servidor. |
| MVP-RF-07 | E2 | Normalmente solicitar para o dia seguinte em janela de horário da empresa. Apontador não altera pedido enviado. [ABERTO] Bloqueio fora da janela ou aceite sinalizado ao líder; horários por tipo de refeição. |
| MVP-RF-08 | E2 | Líder lista pedidos por data, local, tipo e estado, consulta itens e identifica especiais e atrasos quando aplicável. |
| MVP-RF-09 | E2 | Líder pode ajustar funcionários e refeições, aprovar ou recusar antes do encaminhamento. [PROPOSTA] Ajuste material invalida aprovação anterior; registrar autor, instante e motivo. |
| MVP-RF-10 | E2 | Líder valida cada especial manualmente, consultando RH quando necessário. Não armazenar comprovação, diagnóstico ou religião. Especial pendente ou recusado não é exportado como especial; conversão a padrão somente após confirmação de segurança e política aprovada. |
| MVP-RF-11 | E2 | Duplicidade: prevalece a solicitação mais recente para o mesmo funcionário/data/tipo [PROPOSTA de chave]. Item anterior deixa de contar, sem apagar histórico. Não substituir automaticamente item já encaminhado; conflito exige decisão do líder. |
| MVP-RF-12 | E2/E3 | Líder informa custo simples. [ABERTO] Valor por unidade ou total do quantitativo, diferença padrão/especial e momento de registro. Não bloquear fluxo por ausência de custo enquanto política não aprovada. |
| MVP-RF-13 | E2 | Consolidar pedidos aprovados, gerar tabela para encaminhamento externo (PDF preferido, a confirmar), registrar responsável, data e horário de encaminhamento. Download não equivale a envio. |
| MVP-RF-14 | E3 | Gerente consulta pedidos, refeições, locais, autoria e custos disponíveis. Não confundir encaminhamento com entrega efetiva nem estimativa com pagamento. |
| MVP-RF-15 | E1/E2 | [PROPOSTA] Rastreabilidade mínima em campos de autoria, datas e decisões; histórico detalhado e auditoria dedicada adiados. Nunca registrar segredos. |

## 4. Regras de negócio

| ID | Regra |
|---|---|
| MVP-RN-01 | Líder administra operação; gerente somente leitura gerencial; apontador não aprova nem edita após enviar. |
| MVP-RN-02 | Apontador ativo vinculado a um local; escopo verificado no servidor em todas as operações. |
| MVP-RN-03 | Um item nominal equivale a uma refeição; tipo (almoço etc.) é distinto de categoria padrão/especial. |
| MVP-RN-04 | Janela de solicitação parametrizável; data de consumo distinta de data de envio. Política fora da janela pendente. |
| MVP-RN-05 | Última solicitação válida prevalece por funcionário/data/tipo, antes de encaminhar; desempate determinístico no servidor; concorrência tratada em transação. |
| MVP-RN-06 | Especial só pode ser encaminhado após decisão do líder; sem substituição automática insegura. |
| MVP-RN-07 | Código autoriza envio, não substitui autenticação ou escopo; expiração, revogação e limite de tentativas no servidor. |
| MVP-RN-08 | Credenciais individuais protegidas; revogar acesso ao desativar ou redefinir senha. |
| MVP-RN-09 | Registrar autoria e horário de ajustes e decisões; revalidar aprovação quando houver alteração material. |
| MVP-RN-10 | Encaminhamento confirmado manualmente; [PROPOSTA] congelar conteúdo enviado e impedir alteração pelo fluxo normal. |
| MVP-RN-11 | Uma empresa inicial; não implementar multitenancy agora. |
| MVP-RN-12 | Dados de preparo mínimos; chefia não acessa detalhes sensíveis; sem laudos. |
| MVP-RN-13 | Custos não informados são desconhecidos, não zero; preservar valores registrados no encaminhamento. |
| MVP-RN-14 | Importação usa identificador estável a confirmar com RH; preservar histórico de funcionários inativos. |
| MVP-RN-15 | Líder cria apenas apontadores; impedir autoelevação e desativação do último líder por operação comum. |

## 5. Requisitos técnicos e não funcionais

Java/Spring Boot, PostgreSQL, Flyway, Swagger/OpenAPI; execução local pelo IntelliJ ou Docker Compose; DBeaver para inspeção. Migrações versionadas, testes de integração no PostgreSQL e validação de permissões. HTTPS fora de desenvolvimento, hash de senha, proteção do código, limites de tentativas, segredos fora do Git, dados fictícios em testes. Datas civis na zona operacional da empresa (a confirmar), instantes UTC. Interface em português, responsiva. Backup e privacidade/retenção a validar antes do piloto real. Sem metas de carga ou SLA assumidas.

## 6. Permissões

| Ação | Apontador | Líder | Gerente |
|---|---|---|---|
| Login, própria senha, logout | Sim | Sim | Sim |
| Gerenciar funcionários, locais, contas de apontador e códigos | Não | Sim | Não |
| Listar funcionários ativos (dados mínimos) e local atribuído | Sim | Sim | Não |
| Enviar pedido | Próprio local, com código | Não previsto inicialmente | Não |
| Consultar pedidos | Próprios | Todos | Agregados em E3 |
| Ajustar, decidir especiais, aprovar, recusar, encaminhar | Não | Sim | Não |
| Registrar custos | Não | Sim | Não |
| Dashboard | Não | Dados operacionais | E3 |

## 7. Pontos em aberto e limites

| Tema | Validação necessária |
|---|---|
| Base RH e organização | Amostra real anonimizada, identificador único, colunas, relação local/trecho, método de entrada e atualização. |
| Código | Compartilhado, por local ou individual; numérico/alfanumérico; 24h/7 dias ou calendário; canal e substituição de códigos. |
| Refeições e prazo | Catálogo real, janela por tipo, dias permitidos e ação fora do horário. |
| Duplicidade | Confirmar prevalência quando pedido anterior aprovado, empate e tratamento depois do encaminhamento. |
| Especiais | Confirmação de conversão segura ou cancelamento; critérios do RH fora do sistema. |
| Consolidação | Layout PDF, agrupamento, campos indispensáveis, reenvio e correção pós-envio. |
| Custos | Unidade ou total, valores distintos, momento de registro, indicadores posteriores. |
| Segurança e piloto | Política de retenção, volume e acesso autorizado a dados reais. |

Fora da primeira implementação: multitenancy, hierarquia departamental complexa, múltiplos escopos por apontador, rascunhos persistidos, importações assíncronas com histórico dedicado, laudos, integração RH/restaurante, vigências complexas de preço, auditoria completa e dashboard E3. A arquitetura 04 e backlog 06 da versão anterior devem ser reconciliados posteriormente.
