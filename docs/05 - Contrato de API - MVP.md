# 05 - Contrato de API - MVP

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 0.1 (rascunho para alinhamento) |
| Data | 2026-11-30 |
| Escopo | MVP reduzido — demonstração e piloto Domusa (R0 mínimo + R1 recortado) |
| Depende de | 00 geral ; [02 — Requisitos](<02 - Requisitos - MVP.md>), [03 — Modelo de Domínio](<03 - Modelo de Dominio - MVP.md>), [04 — Arquitetura](<04 - Arquitetura - MVP.md>) |
| Documento de origem | 05 — Contrato de API (base geral de 25/11/2026) |

Etiquetas: **[DECLARADO]** relato do idealizador; **[PROPOSTA]** sugestão para validação; **[ABERTO]** decisão pendente.

Esta é uma documentação derivada. O documento 00 e os arquivos 01 a 08 gerais permanecem intactos. Os IDs globais são referências de origem; os IDs com prefixo `MVP-` pertencem apenas a esta entrega. Para implementação do MVP, prevalece o recorte do documento 02-MVP após aprovação. Nenhuma proposta altera automaticamente o produto completo.

## Sumário

- 1. Princípios do contrato
- 2. Autenticação, autorização e concorrência
- 3. Catálogo de endpoints
- 4. Exemplos dos fluxos principais
- 5. Erros e limites

---

## 1. Princípios do contrato

**[PROPOSTA]** REST sobre HTTPS, base `/api/v1`, JSON em inglês, `snake_case`, UUID, datas civis `YYYY-MM-DD`, instantes ISO 8601 UTC e dinheiro em string decimal BRL. Empresa vem da sessão, nunca do corpo. Listas retornam `data` e `page.next_cursor`; limite padrão 50, máximo 200. Ações de negócio usam POST. Recurso criado retorna 201 e Location; leitura 200; remoção lógica 204. Os exemplos são ilustrativos e o OpenAPI será produzido na implementação.

## 2. Autenticação, autorização e concorrência

Sessão autenticada com token curto e renovação rotativa/revogável; credenciais em TLS. Se `must_change_password`, só troca e logout são permitidos. APO = apontador, LID = líder, CHE = chefia; asterisco indica escopo atribuído. Nega por padrão; 403 para perfil/escopo, 404 para outro tenant. POST com efeito usa `Idempotency-Key`; mesma chave e mesmo corpo devolve resultado anterior, corpo diferente 409; persistir fingerprint protegido, não código em texto. Alteração de pedido exige `If-Match` com versão; 412 quando diverge. Fechamento valida versão e pendências no servidor.

## 3. Catálogo de endpoints

| Método e rota | Perfil | Entrada / resultado | Requisito MVP |
| --- | --- | --- | --- |
| POST `/auth/login` | Todos | login, password; sessão, role, must_change_password | 01 |
| POST `/auth/refresh` | Todos | Renovar sessão | 01 |
| POST `/auth/logout` | Todos | Revogar sessão | 01 |
| POST `/auth/change-password` | Todos | current_password, new_password | 01 |
| GET `/auth/me` | Todos | Perfil e escopos | 01 |
| GET, POST `/users` | LID | Listar/criar apontador com person_id, login; senha temporária uma vez | 02 |
| PATCH `/users/{id}` | LID | is_active, revogar sessão quando desativado | 02 |
| POST `/users/{id}/reset-password` | LID | Credencial temporária de uso único | 02 |
| GET `/departments`, `/segments` | LID/APO* | Listas de locais | 03 |
| POST `/departments`, `/departments/{id}/segments` | LID | name, has_segments ou faixa opcional | 03 |
| PATCH `/departments/{id}`, `/segments/{id}` | LID | Editar/desativar local | 03 |
| POST `/scope-assignments` | LID | user_id, department_id, segment_id opcional | 03 |
| DELETE `/scope-assignments/{id}` | LID | Revogar atribuição | 03 |
| GET `/people` | LID/APO* | Filtro department_id, segment_id, search; APO só campos necessários | 04/05 |
| POST `/people` | LID | external_id, name, department_id, segment_id, is_active | 04 |
| PATCH `/people/{id}` | LID | Atualizar/desativar | 04 |
| POST `/imports` | LID | multipart CSV; id e prévia | 04 |
| GET `/imports/{id}` | LID | Prévia/relatório paginado | 04 |
| POST `/imports/{id}/confirm` | LID | Confirmar prévia | 04 |
| POST `/authorization-codes` | LID | local, period_kind; código só na emissão | 06 |
| GET `/authorization-codes` | LID | Metadados, sem código | 06 |
| POST `/authorization-codes/{id}/revoke` | LID | Revogar | 06 |
| GET, PATCH `/cutoff-policy` | LID (GET também APO) | cutoff_time; alteração para dias futuros | 07 |
| POST `/orders` | APO*/LID | local, meal_date, lines; motivo obrigatório na criação excepcional LID | 05/09 |
| GET `/orders`, `/orders/{id}` | APO*/LID | Estado e linhas conforme escopo | 07/08 |
| PUT `/orders/{id}/lines` | APO* | Substituir linhas de rascunho | 05/07 |
| POST `/orders/{id}/submit` | APO* | authorization_code, If-Match | 06 |
| POST `/orders/{id}/cancel` | APO* (rascunho)/LID | Motivo quando LID | 07/09 |
| GET `/orders/board` | LID | Data, local, estado, locais sem pedido, pendências | 08 |
| POST `/orders/{id}/adjust` | LID | lines, reason; reabre aprovado | 09/11 |
| POST `/orders/{id}/reject` | LID | reason; devolve antes do corte | 09 |
| POST `/orders/{id}/approve` | LID | Verifica especiais e duplicidade | 09 |
| POST `/orders/{id}/lines/{line_id}/special-decision` | LID | decision, preparation ou reason, standard_safe | 10 |
| GET `/orders/duplicates` | LID | meal_date; pessoas e pedidos conflitantes | 11 |
| GET, POST `/meal-prices` | LID | amount, valid_from; histórico | 12 |
| POST `/dispatches/preview` | LID | meal_date; totais, pendências, versões elegíveis | 13 |
| POST `/dispatches` | LID | meal_date, expected_orders; fechamento transacional | 13 |
| GET `/dispatches/{id}/file` | LID | CSV congelado, attachment | 13 |
| GET `/dispatches` | LID | Histórico de fechamentos/envios | 13 |
| POST `/dispatches/{id}/mark-sent` | LID | channel, confirmação do envio externo | 13 |
| GET `/dashboard` | CHE | from, to, department_id, segment_id; KPIs e autoria | 14 |
| GET `/orders/{id}/changes` | LID/APO* | Histórico com projeção por perfil | 15 |

## 4. Exemplos dos fluxos principais

### 4.1 Pedido nominal e confirmação

```http
POST /api/v1/orders
Idempotency-Key: exemplo-criar-01
Content-Type: application/json
```
```json
{"department_id":"<uuid>","segment_id":"<uuid>","meal_date":"2026-11-30","lines":[{"person_id":"<uuid-1>","requested_kind":"STANDARD"},{"person_id":"<uuid-2>","requested_kind":"SPECIAL","preparation":"Sem carne"}]}
```
Resposta 201: `id`, `status: DRAFT`, `version: 1`, `meal_count: 2`, `lines` com IDs. O servidor valida pessoas ativas, local e data. Não aceita total, preço, status, autor ou empresa enviados pelo cliente.

```http
POST /api/v1/orders/<uuid>/submit
If-Match: "1"
Idempotency-Key: exemplo-envio-01
```
```json
{"authorization_code":"012345"}
```
Código é string com seis dígitos, inclusive zeros iniciais. 200: pedido `SUBMITTED`, versão incrementada. Código de exemplo fictício. Erro não muda estado. Limitar tentativas; revogação imediata.

### 4.2 Emissão e decisão de especiais

`POST /authorization-codes`: `department_id`, `segment_id` (nulo para departamento sem trecho), `period_kind` DAILY ou WEEKLY conforme configuração aprovada. Resposta 201 inclui `id`, `code` uma única vez, `valid_from`, `expires_at`; consultas posteriores retornam só metadados. Emissão substitui/revoga código anterior do local; evitar cache de resposta com segredo.

`POST /orders/{id}/lines/{line_id}/special-decision` com `If-Match`: aprovação `{ "decision": "APPROVE", "preparation": "Sem carne" }`; recusa `{ "decision": "REJECT_STANDARD", "reason": "SPECIAL_NOT_ELIGIBLE", "standard_safe": true }`. Se dúvida alimentar, não concluir recusa; manter PENDING e encaminhar verificação. Retorna linha e versão do pedido. Não expor detalhes internos de restrição.

### 4.3 Fechamento e CSV

`POST /dispatches/preview` com `meal_date` retorna `orders` (IDs e versões), `meal_count`, `pending_count`, `estimated_total` e avisos. `POST /dispatches` recebe `meal_date` e `expected_orders` (lista de `{id, version}`) e chave idempotente; trava o escopo diário, revalida todos os pedidos e preços, guarda snapshot e retorna 201 com `id`, `closed_at`, `meal_count`, `estimated_total`, `file_url`, `sent_at: null`. Pendência ativa impede fechamento; confirmar que locais sem pedido foram conferidos pelo líder. `GET .../file` devolve bytes imutáveis, sem custos nem diagnóstico. `mark-sent` apenas registra ação externa, não transmite arquivo.

### 4.4 Dashboard

```http
GET /api/v1/dashboard?from=2026-11-30&to=2026-11-30
```
```json
{"currency":"BRL","closed_order_count":2,"closed_meal_count":10,"standard_count":7,"special_count":3,"estimated_total":"200.00","estimated_average":"20.00","pending_meal_count":0,"by_location":[{"department":"Campo","segment":"Km 0 a 10","meal_count":10,"estimated_total":"200.00"}],"by_author":[{"author_name":"Usuário fictício A","order_count":1},{"author_name":"Usuário fictício B","order_count":1}]}
```
Sem linhas fechadas: quantidade zero, total `0.00`, média nula. Não retorna nomes de comensais, laudos ou indicadores de lucro. Exemplo exclusivamente fictício.

## 5. Erros e limites

Formato Problem Details (RFC 9457), `application/problem+json`: `type`, `title`, `status`, `code`, `detail`, `request_id`, opcional `errors`. Mensagens pt-BR.

| HTTP | code | Situação |
| --- | --- | --- |
| 401 | UNAUTHENTICATED | Sessão inválida |
| 403 | FORBIDDEN / PASSWORD_CHANGE_REQUIRED | Sem permissão / troca obrigatória |
| 404 | NOT_FOUND | Recurso não localizado no tenant |
| 409 | AFTER_CUTOFF / INVALID_STATE | Prazo ou estado impede ação |
| 409 | DUPLICATE_PERSON / PENDING_SPECIAL / PRICE_MISSING | Pendência de fechamento |
| 409 | IDEMPOTENCY_KEY_REUSED | Chave usada com outro corpo |
| 412 | VERSION_CONFLICT | Recarregar estado |
| 422 | INVALID_CODE / VALIDATION_ERROR | Código inválido (sem revelar motivo detalhado), campos inválidos |
| 423 | ACCOUNT_LOCKED | Bloqueio de conta |
| 429 | RATE_LIMITED | Limite de tentativas/requisições |
| 500 | INTERNAL_ERROR | Falha genérica; request_id para suporte |

Limites de CSV, sessões e tentativas a validar; nunca registrar senha, token ou código. Filtrar e paginar listagens. Testar cada rota permitida e negada; publicar contrato OpenAPI antes de integrar front-end. MVP-AB-01/03/04/05/09 definem detalhes pendentes.
