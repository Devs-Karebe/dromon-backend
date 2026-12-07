# 03 - Modelo de Domínio - MVP

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 0.1 (rascunho para alinhamento) |
| Data | 2026-11-30 |
| Escopo | MVP reduzido — demonstração e piloto Domusa (R0 mínimo + R1 recortado) |
| Depende de | 00 geral ; [01 — Visão de Produto](<01 - Visao de Produto - MVP.md>), [02 — Requisitos](<02 - Requisitos - MVP.md>) |
| Documento de origem | 03 — Modelo de Domínio (base geral de 25/11/2026) |

Etiquetas: **[DECLARADO]** relato do idealizador; **[PROPOSTA]** sugestão para validação; **[ABERTO]** decisão pendente.

Esta é uma documentação derivada. O documento 00 e os arquivos 01 a 08 gerais permanecem intactos. Os IDs globais são referências de origem; os IDs com prefixo `MVP-` pertencem apenas a esta entrega. Para implementação do MVP, prevalece o recorte do documento 02-MVP após aprovação. Nenhuma proposta altera automaticamente o produto completo.

## Sumário

- 1. Princípios e linguagem ubíqua
- 2. Entidades e atributos
- 3. Diagramas ER
- 4. Agregados e invariantes
- 5. Máquinas de estado
- 6. Eventos e cálculos
- 7. Dados e pontos em aberto

---

## 1. Princípios e linguagem ubíqua

**[PROPOSTA]** Pessoa é quem recebe a refeição; usuário é quem tem credencial; pedido é um agregado nominal; código de autorização não é senha. Empresa é o limite de isolamento. Sem recorrência, escala, extra anônimo ou cadastro clínico neste recorte.

| Contexto | Entidades | Requisitos |
| --- | --- | --- |
| Organização | `company`, `department`, `segment`, `scope_assignment` | MVP-RF-03, MVP-RF-07 |
| Pessoas e acesso | `person`, `app_user`, `import_job` | MVP-RF-01 a MVP-RF-04 |
| Pedidos | `orders`, `order_line`, `authorization_code`, `order_decision` | MVP-RF-05 a MVP-RF-11 |
| Fornecimento | `meal_price`, `dispatch`, `dispatch_order` | MVP-RF-12, MVP-RF-13 |
| Indicadores e auditoria | consultas derivadas, `audit_log` | MVP-RF-14, MVP-RF-15 |

## 2. Entidades e atributos

**[PROPOSTA]** Campos em inglês; UUID para IDs, `company_id` nas entidades de negócio, instantes UTC, datas civis e valores decimais. Todos os relacionamentos devem respeitar a empresa. Campos comuns `id`, `created_at`, `updated_at` omitidos das descrições, exceto auditoria imutável. Atributos abaixo são lógicos; migrações definem o físico.

| Entidade | Campos principais e restrições |
| --- | --- |
| `company` | `name`, `timezone`, `cutoff_time`, `is_active`; uma empresa piloto |
| `department` | `name`, `has_segments`, `is_active`; nome único por empresa |
| `segment` | `department_id`, `name`, `is_active`; nome único no departamento; faixa de km opcional |
| `person` | `external_id` único por empresa, `name`, `department_id`, `segment_id` opcional quando sem trecho, `is_active` |
| `app_user` | `person_id` único, `login` único na empresa, `password_hash`, `role`, `must_change_password`, `is_active`, `locked_until` |
| `scope_assignment` | `user_id`, `department_id`, `segment_id` opcional; chave única por usuário/local; atribuição ativa |
| `import_job` | `file_digest`, `status`, `created_by`, `result_summary`, linhas temporárias de prévia com retenção definida |
| `authorization_code` | `department_id`, `segment_id` opcional, `code_mac`, `valid_from`, `expires_at`, `revoked_at`, `issued_by`, `period_kind` (DAILY/WEEKLY); sem texto puro persistido |
| `orders` | `department_id`, `segment_id` opcional, `meal_date`, `meal_type` (LUNCH provisório), `status`, `created_by`, `submitted_at`, `authorization_code_id` opcional (criação excepcional pelo líder), `version` |
| `order_line` | `order_id`, `person_id`, `requested_kind` (STANDARD/SPECIAL), `effective_kind` (STANDARD/SPECIAL ou nulo enquanto pendente), `preparation` (mínimo necessário), `special_status`, `is_active`, `unit_price_snapshot` (nulo até fechar); quantidade implícita 1 |
| `order_decision` | `order_id`, `order_line_id` opcional, `decision_type`, `reason_code`, `decided_by`, `decided_at`; referência mínima de validação quando autorizada, sem laudo |
| `meal_price` | `amount` decimal(12,2), `currency` BRL, `valid_from` data, `valid_to` data exclusiva opcional; sem vigências sobrepostas |
| `dispatch` | `meal_date`, `closed_by`, `closed_at`, `csv_snapshot`, `content_hash`, `sent_at` opcional, `sent_by` opcional, `channel` opcional; um fechamento por dia/tipo |
| `dispatch_order` | `dispatch_id`, `order_id` único; cada pedido entra em um fechamento apenas |
| `audit_log` | `actor_id`, `action`, `entity`, `entity_id`, `at`, `request_id`, `safe_diff`; somente inclusão; sem segredos ou dados sensíveis desnecessários |

## 3. Diagramas ER

### 3.1 Organização e acesso

```mermaid
erDiagram
    company ||--o{ department : has
    department ||--o{ segment : contains
    department ||--o{ person : assigns
    segment o|--o{ person : locates
    person ||--o| app_user : authenticates
    app_user ||--o{ scope_assignment : receives
    department ||--o{ scope_assignment : scopes
    segment o|--o{ scope_assignment : narrows
    company ||--o{ import_job : imports
    department ||--o{ authorization_code : authorizes
    segment o|--o{ authorization_code : narrows
```

### 3.2 Pedidos, fechamento e custo

```mermaid
erDiagram
    department ||--o{ orders : originates
    segment o|--o{ orders : locates
    app_user ||--o{ orders : creates
    authorization_code o|--o{ orders : authorizes
    orders ||--o{ order_line : contains
    person ||--o{ order_line : receives
    orders ||--o{ order_decision : records
    order_line o|--o{ order_decision : targets
    dispatch ||--|{ dispatch_order : contains
    orders ||--o| dispatch_order : included
    company ||--o{ meal_price : defines
    company ||--o{ audit_log : records
    orders {
        uuid id PK
        uuid company_id FK
        date meal_date
        uuid department_id FK
        uuid segment_id FK
        text status
        int version
    }
    order_line {
        uuid id PK
        uuid order_id FK
        uuid person_id FK
        text effective_kind
        text special_status
        decimal unit_price_snapshot
    }
    dispatch_order {
        uuid id PK
        uuid dispatch_id FK
        uuid order_id FK,UK
    }
```

## 4. Agregados e invariantes

| ID local | Invariante | Regra |
| --- | --- | --- |
| MVP-INV-01 | Pedido e linhas alterados em transação e versão única | MVP-RN-09 |
| MVP-INV-02 | Um pedido não cancelado por empresa/local/data/tipo; tratar `segment_id` nulo explicitamente na unicidade | MVP-RN-02 |
| MVP-INV-03 | Pessoa ativa e do local ao incluir; uma linha ativa por pessoa no pedido | MVP-RN-03 |
| MVP-INV-04 | Não aprovar ou fechar duplicidades entre locais; verificar na transação de fechamento | MVP-RN-05 |
| MVP-INV-05 | Especial pendente nunca é exportado; recusa segura troca tipo efetivo sem criar nova linha | MVP-RN-06 |
| MVP-INV-06 | Código válido, não revogado, escopo e período corretos, sessão e corte válidos no instante de submissão | MVP-RN-07 |
| MVP-INV-07 | Preço vigente na data, congelado por linha efetiva; preço ausente bloqueia fechar | MVP-RN-13 |
| MVP-INV-08 | Fechamento imutável; nova configuração não altera CSV, nomes ou custos históricos | MVP-RN-10 |
| MVP-INV-09 | Usuário e entidades relacionados à mesma empresa; último líder ativo protegido | MVP-RN-11, MVP-RN-15 |

## 5. Máquinas de estado

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> SUBMITTED: código válido
    DRAFT --> CANCELLED: cancelar
    SUBMITTED --> APPROVED: líder aprova
    SUBMITTED --> DRAFT: líder devolve antes do corte
    SUBMITTED --> CANCELLED: líder cancela
    APPROVED --> SUBMITTED: líder ajusta
    APPROVED --> CANCELLED: líder cancela
    APPROVED --> CLOSED: fechamento
    CLOSED --> [*]
    CANCELLED --> [*]
```

Criação excepcional pelo líder entra em SUBMITTED com motivo, sem código de apontador; não pula validação/aprovação. O apontador não altera SUBMITTED. `CLOSED` significa fechado, não entregue nem pago. O `dispatch.sent_at` só é preenchido após confirmação manual do líder.

| Estado especial | Transição |
| --- | --- |
| `NOT_REQUESTED` | Padrão, sem decisão especial |
| `PENDING` | Solicitação especial aguarda análise; `effective_kind` nulo |
| `APPROVED` | Líder valida; tipo efetivo SPECIAL e instrução de preparo |
| `REJECTED_STANDARD` | Líder rejeita especial e confirma padrão seguro; tipo efetivo STANDARD |

Dúvida médica/alergia mantém PENDING até resolução, nunca converte automaticamente. Alteração de preparo pelo líder invalida decisão anterior e reabre PENDING.

## 6. Eventos e cálculos

| Evento de domínio | Efeito |
| --- | --- |
| `order.submitted` | Entrada no painel e auditoria |
| `order.adjusted`, `order.rejected`, `order.cancelled` | Histórico, versão e estado |
| `order_line.special_decided` | Registrar decisão e tipo efetivo |
| `order.approved` | Elegível a fechamento, se sem pendência |
| `dispatch.closed` | Congelar linhas, custos, nomes/local e CSV |
| `dispatch.sent` | Registrar envio manual |
| `authorization_code.issued`, `authorization_code.revoked` | Auditar sem segredo |

Custo total = soma de `unit_price_snapshot` das linhas fechadas; quantidade = contagem das mesmas linhas; custo médio = total/quantidade, nulo se zero. Quantidade pendente e custo fechado não se misturam. Snapshots preservam nomes e locais históricos ainda que cadastro seja alterado.

## 7. Dados e pontos em aberto

Nomes são dados pessoais; preparo pode revelar informação sensível. Restringir a finalidade e os perfis; detalhes de comprovação ficam fora do MVP, com referência mínima somente se validada. Código, senha, tokens não entram em auditoria. MVP-AB-01, MVP-AB-02, MVP-AB-03, MVP-AB-05 e MVP-AB-12 afetam o modelo; contrato de retenção e regras físicas serão validados antes do piloto.
