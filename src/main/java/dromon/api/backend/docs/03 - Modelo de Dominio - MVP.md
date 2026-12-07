# 03 - Modelo de Domínio - MVP

| Campo | Valor |
|---|---|
| Projeto | DROMOS |
| Versão | 0.2 — proposta de modelo para validação |
| Data | 2026-12-03 |
| Depende de | [02 — Requisitos — MVP](<02 - Requisitos - MVP.md>) |

[DECLARADO] fluxo informado pelo idealizador; [PROPOSTA] modelo técnico; [ABERTO] regra ou atributo pendente. O modelo abaixo é lógico e não equivale a uma migration executada. A documentação geral permanece intacta.

## 1. Limites e linguagem

Funcionário recebe refeição; usuário possui credencial; apontador é funcionário autorizado e vinculado a um local; código autoriza envio; pedido é cabeçalho nominal; item é uma refeição individual. Tipo de refeição (almoço, jantar etc.) não é categoria padrão/especial. Encaminhado significa enviado manualmente ao restaurante, não entregue ou pago.

[PROPOSTA] Seis tabelas de domínio para empresa única. Não criar `company` ou `company_id` agora; futura expansão exige decisão e migration próprias. Se houver necessidade de conservar empresa desde já, será uma sétima tabela, mediante aprovação. `flyway_schema_history` é técnica e não entra na contagem.

## 2. Entidades e atributos

UUID para PK e FK; `timestamptz` para instantes, `date` para consumo, `numeric(12,2)` para dinheiro. Campos em inglês. `created_at` e `updated_at` nas entidades mutáveis. Campos marcados como provisórios não fecham o DDL antes da validação.

| Tabela | Atributos principais e restrições |
|---|---|
| `work_location` | `id`, `name`, `is_active`; [ABERTO] identificador externo e distinção local/trecho. Proposta: lista plana de unidades de pedido, sem hierarquia inicial. |
| `employee` | `id`, `name`, `external_id` (identificador RH a confirmar), `is_active`; vínculo a local somente se lista real/política exigir. Não usar nome como chave única. |
| `app_user` | `id`, `employee_id` (único e obrigatório para apontador; opcional para contas provisionadas), `work_location_id` (obrigatório para apontador), `login` único, `password_hash`, `role`, `is_active`, `must_change_password`. |
| `authorization_code` | `id`, `issued_by`, `code_mac`, `period_kind` (DAILY/WEEKLY), `valid_from`, `expires_at`, `revoked_at`; [ABERTO] FK de escopo por local ou usuário, se necessária. Nunca persistir código em claro. |
| `orders` | `id`, `requested_by`, `work_location_id`, `authorization_code_id`, `meal_date`, `meal_type`, `status`, `submitted_at`, `outside_window` (se política de sinalização), `version`, `reviewed_by`, `reviewed_at`, `review_reason`, `forwarded_by`, `forwarded_at`, `forward_batch_id` (UUID de agrupamento, proposta), `location_name_snapshot` (proposta). Chave de reenvio única por solicitante e fingerprint protegido (proposta técnica). |
| `order_item` | `id`, `order_id`, `employee_id`, `requested_kind`, `effective_kind` (nulo até decisão especial), `preparation` (mínimo necessário, opcional), `special_status`, `reviewed_by`, `reviewed_at`, `review_reason`, `item_status`, `superseded_by_item_id` (opcional), `employee_name_snapshot` (proposta), `unit_price_snapshot` (opcional, condicionado à política de custo). |

Papéis: `SEGMENT_CLERK`, `MEAL_LEADER`, `MANAGEMENT`. Tipos de refeição serão fechados com a empresa; enum no Java/constraint após validação, sem tabela de catálogo inicialmente. Categoria `STANDARD`/`SPECIAL`. Se custo for total por pedido e não unitário, substituir a proposta de campo de item por `orders.cost_total` ou definir representação consistente, sem rateio inventado.

## 3. Diagrama ER lógico

```mermaid
erDiagram
    work_location o|--o{ app_user : atribui
    employee o|--o| app_user : possui_conta
    app_user ||--o{ authorization_code : emite
    app_user ||--o{ orders : solicita
    work_location ||--o{ orders : local
    authorization_code ||--o{ orders : autoriza
    orders ||--|{ order_item : contem
    employee ||--o{ order_item : recebe
    app_user o|--o{ orders : revisa
    app_user o|--o{ orders : encaminha
    app_user o|--o{ order_item : decide
    order_item o|--o| order_item : substitui
```

A cardinalidade opcional de usuário/local e usuário/funcionário existe para líder/gerente provisionados; apontadores exigem ambos. O escopo do código e eventual vínculo funcionário/local não são definitivos. `forward_batch_id` agrupa pedidos encaminhados juntos sem tabela de lote, mas não armazena bytes do PDF. Caso seja exigido arquivo imutável com histórico de reenvios, avaliar entidade própria antes de implementar essa exigência.

## 4. Integridade e concorrência

- FKs e unicidade de login, vínculo conta/funcionário e item por pedido/funcionário. Identificador RH único quando confirmado. Local ativo e usuário ativo verificados no servidor.
- Um item ativo por funcionário/data/tipo entre pedidos não recusados, antes do encaminhamento. Como data/tipo estão no cabeçalho, esta regra exige transação com trava por chave lógica ou restrição física equivalente (não basta `UNIQUE(order_id,employee_id)`). Desempate pela ordem de aceitação no servidor; evitar perda de itens não duplicados. Item anterior passa a `SUPERSEDED`, com referência ao novo. Pedido anterior aprovado afetado retorna para revisão; item já encaminhado não é substituído automaticamente.
- Envio cria cabeçalho e itens em uma transação após validar sessão, escopo, código, data e duplicidades. Reenvio idempotente não é novo pedido. Guardar fingerprint protegido sem segredo em texto.
- Aprovação exige itens efetivos elegíveis, sem especiais pendentes ou conflito de duplicidade. Não aprovar pedido vazio. Versão otimista evita revisão concorrente perdida.
- Encaminhamento registra lote, responsável e instante em transação; [PROPOSTA] não editar conteúdo encaminhado. Capturar nomes/local/preparo efetivo e valores registrados para reprodução do conteúdo; PDF exato e histórico de reenvio dependem da política aprovada.
- Índices sugeridos: `orders(meal_date,meal_type,status,work_location_id)`, `orders(requested_by)`, `order_item(employee_id,item_status)`, `order_item(order_id)`, `authorization_code(expires_at)`; ajustar após testes.

## 5. Estados

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED: envio valido
    SUBMITTED --> APPROVED: revisao do lider
    SUBMITTED --> REJECTED: recusa do lider
    APPROVED --> SUBMITTED: ajuste material
    APPROVED --> FORWARDED: confirmacao manual
    REJECTED --> [*]
    FORWARDED --> [*]
```

[PROPOSTA] Pedido integralmente substituído/sem itens efetivos não é aprovado; líder resolve/recusa. Não há `DRAFT` persistido. Ajuste após encaminhamento fora do fluxo inicial.

| Campo | Valores e efeito |
|---|---|
| `special_status` | `NOT_REQUESTED` para padrão; `PENDING`, `APPROVED`, `REJECTED` para especial. |
| `effective_kind` | `STANDARD` para padrão ou substituição segura autorizada; `SPECIAL` para especial aprovado; nulo para especial pendente/recusado sem substituição. |
| `item_status` | `ACTIVE`, `SUPERSEDED`, `CANCELLED`; somente ativos efetivos são contabilizados para encaminhamento. Especial recusado sem substituição fica cancelado; dúvida permanece pendente. |

Não armazenar comprovação do RH. Registrar apenas decisão, autor, momento e motivo operacional mínimo, sem dados clínicos/religiosos.

## 6. Cálculos e evolução

Quantidade = contagem de itens elegíveis; padrão/especial conforme tipo efetivo. KPIs são consultas derivadas, não tabelas. Custo somente quando informado e com unidade definida; total parcial deve ser identificado como parcial. Não inferir entrega física a partir de encaminhamento.

Entidades adiadas da 0.1: `company`, `department`, `segment` (substituídos conceitualmente por `work_location`), `scope_assignment`, `import_job`, `order_decision`, `meal_price`, `dispatch`, `dispatch_order`, `audit_log`. `person` passa a `employee`, `order_line` a `order_item`. Sessão persistida, se exigida pela estratégia de segurança, será estrutura técnica separada, não entidade de negócio. Não sacrificar revogação de sessão para manter contagem de tabelas.

## 7. Ordem da migration

`work_location` → `employee` → `app_user` → `authorization_code` → `orders` → `order_item`. Confirmar `flyway_schema_history` antes de escolher V1 ou próxima versão; não editar migration já aplicada. O DDL deve aguardar identificação RH, escopo de código, tipos de refeição e política de custo, ou separar fundação de evolução posterior. Testar instalação limpa e atualização em PostgreSQL local e Docker.
