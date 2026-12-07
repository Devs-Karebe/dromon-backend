# 05 - Contrato de API - MVP

| Campo | Valor |
|---|---|
| Projeto | DROMOS |
| Versão | 0.2 — contrato proposto para validação |
| Data | 2026-12-03 |
| Depende de | [02 — Requisitos](<02 - Requisitos - MVP.md>); [03 — Modelo de Domínio](<03 - Modelo de Dominio - MVP.md>) |

Este contrato substitui a proposta 0.1 após aprovação. Os caminhos e payloads são propostas de implementação; não representam endpoints existentes. A arquitetura 04 e o backlog 06 precisam ser reconciliados com este recorte. As políticas pendentes são explicitadas; exemplos não as tornam obrigatórias.

## 1. Convenções

REST, base `/api/v1`, JSON em inglês `snake_case`, UUID, datas `YYYY-MM-DD`, instantes ISO 8601 UTC, dinheiro BRL em string decimal. Spring Boot com PostgreSQL e Flyway; contrato publicado pelo Swagger/OpenAPI. Não repetir `/api/v1` nos controllers quando configurado como context path. HTTPS fora de desenvolvimento. Listas paginadas (proposta: `page`, `size`, `content`, `total_elements`); filtros validados. Criação retorna 201, consulta/ação com resultado 200, ação sem corpo 204. Erros em `application/problem+json`.

APO = `SEGMENT_CLERK`; LID = `MEAL_LEADER`; CHE = `MANAGEMENT`. Sessão identifica usuário e local atribuído; não confiar em autor, perfil, estado ou total vindos do cliente. Checar conta ativa e permissões no servidor. Login interno, sem cadastro público. Senha temporária e troca inicial propostas; mecanismo de sessão (token/sessão e renovação) a confirmar com implementação de segurança, incluindo logout e revogação efetivos. Código do pedido é independente da sessão.

## 2. Catálogo de operações

### E1 — Fundação

| Método e caminho | Perfil | Entrada / finalidade | Requisito |
|---|---|---|---|
| POST `/auth/login` | Público (credencial interna) | `login`, `password`; retorna sessão e perfil | 01 |
| POST `/auth/logout` | Todos autenticados | Encerra/revoga sessão | 01 |
| GET `/auth/me` | Todos | Identidade, papel, local atribuído, troca de senha | 01/03 |
| POST `/auth/change-password` | Todos | Senha atual e nova; revoga sessões anteriores | 01 |
| GET `/work-locations` | LID/APO | LID lista locais; APO apenas atribuído | 03 |
| POST `/work-locations` | LID | `name`; identificador externo a confirmar | 03 |
| PATCH `/work-locations/{id}` | LID | Editar/desativar sem apagar histórico | 03 |
| GET `/employees` | LID/APO | Filtros e paginação; APO recebe dados mínimos de funcionários ativos elegíveis | 04/05 |
| POST `/employees` | LID | Nome e identificador RH (layout pendente) | 04 |
| PATCH `/employees/{id}` | LID | Editar/desativar; revogar conta se necessário | 04 |
| GET `/users` | LID | Listar contas de apontador | 02 |
| POST `/users` | LID | `employee_id`, `work_location_id`, `login`; senha temporária uma vez | 02/03 |
| PATCH `/users/{id}` | LID | Ativar/desativar apontador ou alterar local; revogar sessão conforme necessário | 02/03 |
| POST `/users/{id}/reset-password` | LID | Redefinir credencial temporária | 02 |
| POST `/authorization-codes` | LID | `period_kind`; escopo a confirmar; retorna código uma vez | 06 |
| GET `/authorization-codes` | LID | Consultar metadados, sem segredo | 06 |
| POST `/authorization-codes/{id}/revoke` | LID | Revogar código | 06 |

As operações de importação em lote de funcionários e locais serão contratadas após receber amostra real do RH. Alternativas: texto tabulado colado do Excel, CSV ou XLSX; validar/mostrar prévia antes de confirmar, sem entidade `import_job` inicialmente. Não definir payload de importação definitivo antes do layout. Renovação de sessão poderá exigir endpoint técnico adicional, conforme estratégia adotada.

### E2 — Operação

| Método e caminho | Perfil | Entrada / finalidade | Requisito |
|---|---|---|---|
| POST `/orders` | APO | Data, tipo, itens, código; valida e persiste em uma transação | 05/06/07/11 |
| GET `/orders` | APO/LID | APO próprios pedidos; LID todos; filtros data/local/tipo/status | 07/08 |
| GET `/orders/{id}` | APO/LID | Detalhe autorizado e itens | 07/08 |
| PATCH `/orders/{id}` | LID | Ajustar itens/local conforme política, motivo e versão; antes de encaminhar | 09/11 |
| POST `/orders/{id}/items/{item_id}/review` | LID | Decidir especial; registrar autor e instante | 10 |
| POST `/orders/{id}/approve` | LID | Aprovar após revalidar elegibilidade, especiais e duplicidade | 09/10/11 |
| POST `/orders/{id}/reject` | LID | Recusar pedido com motivo | 09 |
| POST `/orders/export` | LID | Gerar PDF proposto para IDs e versões de pedidos aprovados; não marca envio | 13 |
| POST `/orders/forward` | LID | Confirmar envio externo dos IDs e versões conferidos; registrar lote e autoria | 13 |

Registro de custo: incluir no ajuste do pedido (`PATCH`) ou operação própria quando definida unidade/total e momento de registro. Não expor campos de custo definitivos antes dessa decisão. Se horários, tipos ou códigos exigirem configuração persistida dinâmica, avaliar extensão do modelo e API; inicialmente política configurada pelo servidor, sem endpoint administrativo de configuração pressuposto.

### E3 — Gerencial (adiada)

| Método e caminho | Perfil | Finalidade | Requisito |
|---|---|---|---|
| GET `/dashboard/summary` | CHE | Indicadores por período, tipo, local e autor; custos disponíveis | 14 |

E3 só começa após validação E1/E2. Não retornar detalhes sensíveis dos itens ao gerente. Não criar tabela de indicadores.

## 3. Exemplos de contratos

### 3.1 Login

```http
POST /api/v1/auth/login
Content-Type: application/json
```
```json
{"login":"apontador01","password":"senha-de-exemplo"}
```

Resposta 200: sessão conforme estratégia de autenticação definida, `role`, `must_change_password`, `work_location_id` quando aplicável. Senha não retorna. Credenciais temporárias são entregues por canal interno seguro. Se troca obrigatória estiver ativa, limitar acesso até a troca.

### 3.2 Geração de código

```http
POST /api/v1/authorization-codes
```
```json
{"period_kind":"WEEKLY"}
```

Resposta 201 ilustrativa:
```json
{"id":"4e778564-0a0a-46c1-8479-9600be912a61","code":"012345","period_kind":"WEEKLY","valid_from":"2026-12-03T18:00:00Z","expires_at":"2026-12-10T18:00:00Z"}
```

Exemplo usa seis dígitos e sete dias decorridos, não decisão final. Código é string, preservando zeros iniciais. Escopo e cálculo diário/semanal a confirmar; geração criptograficamente segura, MAC protegido por segredo separado, expiração, revogação e limite de tentativas. Não persistir nem registrar código em claro; exibir uma vez, evitar cache de respostas com segredo.

### 3.3 Enviar pedido nominal

```http
POST /api/v1/orders
Idempotency-Key: pedido-exemplo-01
Content-Type: application/json
```
```json
{
  "meal_date":"2026-12-04",
  "meal_type":"LUNCH",
  "authorization_code":"012345",
  "items":[
    {"employee_id":"adaf6c7a-0216-41a4-9d9d-8f2515e23021","requested_kind":"STANDARD"},
    {"employee_id":"f41c67ad-b86b-4792-91ee-4fc0a8549696","requested_kind":"SPECIAL","preparation":"Sem carne"}
  ]
}
```

Local deriva da conta do apontador; não aceitar local arbitrário do cliente. `LUNCH` é exemplo, catálogo a confirmar. `preparation` opcional e mínimo. Validar funcionário elegível, conta ativa, código, data/janela e duplicidades. Código inválido não grava pedido. Resposta 201 com `Location`:

```json
{"id":"cfe265ec-bedd-419f-8917-ccf0c1c63091","status":"SUBMITTED","meal_count":2,"pending_special_count":1,"version":1,"outside_window":false}
```

`outside_window` aplica-se se política de sinalização for aprovada. Se bloqueio for escolhido, retornar 409 fora do prazo. Não há endpoint de rascunho ou envio posterior. Duplicidade interna ao mesmo formulário é erro; duplicidade entre pedidos válidos segue prevalência do mais recente por funcionário/data/tipo, em transação. Não substituir item encaminhado; retornar conflito para resolução. Mesmo `Idempotency-Key` e corpo devolvem resultado anterior sem nova substituição; chave com corpo diferente retorna 409. Fingerprint protegido, sem código em claro.

### 3.4 Revisão de especial

```http
POST /api/v1/orders/{id}/items/{item_id}/review
If-Match: "1"
```
```json
{"decision":"APPROVE","preparation":"Sem carne"}
```

Alternativas propostas: `REJECT_CANCEL` (cancelar refeição) ou `REJECT_STANDARD` (somente se política aprovada e confirmação `standard_safe:true`). Dúvida permanece pendente. Registrar somente motivo operacional mínimo, sem laudo. Retornar item atualizado e nova versão do pedido. Ajustes e decisões após aprovação materialmente alterada exigem nova aprovação; não alterar encaminhados.

### 3.5 Exportação e encaminhamento

```http
POST /api/v1/orders/export
Content-Type: application/json
```
```json
{"orders":[{"id":"cfe265ec-bedd-419f-8917-ccf0c1c63091","version":3}]}
```

Resposta 200 `application/pdf` com `Content-Disposition: attachment`, caso formato seja confirmado. Revalidar versões, aprovação e itens elegíveis. PDF inclui somente dados operacionais necessários (data, tipo, local, quantitativo, preparo mínimo; nomes se necessários). Sem diagnóstico, religião, credenciais ou custos por padrão. Layout e agrupamento pendentes. Exportar não comprova envio.

Após envio externo, `POST /orders/forward` com mesma seleção/versionamento e chave idempotente; resposta 200 com `forward_batch_id`, `forwarded_at`, quantidade de pedidos e refeições. Servidor registra `forwarded_by` da sessão. Revalidar versões e elegibilidade em transação; se seleção mudou, recusar confirmação e exigir nova exportação. Preservar conteúdo operacional encaminhado; não prometer re-download byte a byte sem mecanismo de persistência do PDF definido.

### 3.6 Dashboard (posterior)

`GET /api/v1/dashboard/summary?from=2026-12-01&to=2026-12-31`

Campos propostos: `order_count`, `meal_count`, `standard_count`, `special_count`, `by_location`, `by_author`, `estimated_total`, `cost_coverage`. Separar recebidos, aprovados e encaminhados; custo desconhecido não é zero. Critérios definitivos de KPI e precificação serão alinhados em E3.

## 4. Concorrência, erros e segurança

Operações de alteração de pedido exigem `If-Match` ou versões explícitas para lotes; versão divergente retorna 412. Usar transações e trava por chave de funcionário/data/tipo para evitar duplicidade concorrente. Reenvios de criação/encaminhamento idempotentes. Permissões negadas por padrão; APO não consulta pedidos de outros apontadores nem altera enviados.

| HTTP | Código de aplicação | Caso |
|---|---|---|
| 400 | BAD_REQUEST | JSON inválido ou cabeçalho ausente/inválido |
| 401 | UNAUTHENTICATED | Credencial ou sessão inválida |
| 403 | FORBIDDEN / PASSWORD_CHANGE_REQUIRED | Perfil, escopo ou troca obrigatória |
| 404 | NOT_FOUND | Recurso inexistente ou não visível |
| 409 | INVALID_STATE / OUTSIDE_WINDOW | Estado incompatível ou política de bloqueio |
| 409 | DUPLICATE_FORWARDED / PENDING_SPECIAL | Conflito operacional ou especial pendente |
| 409 | IDEMPOTENCY_KEY_REUSED | Chave reutilizada com corpo diferente |
| 412 | VERSION_CONFLICT | Versão desatualizada |
| 422 | INVALID_CODE / VALIDATION_ERROR | Código ou dados inválidos, sem revelar segredos |
| 429 | RATE_LIMITED | Limite de tentativas |
| 500 | INTERNAL_ERROR | Erro genérico com identificador de correlação |

Formato Problem Details: `type`, `title`, `status`, `detail`, `code`, `request_id`, `errors` opcional. Mensagens em português. Não registrar senha, sessão, código ou detalhes de saúde. Testar cada rota com perfil permitido e negado, escopo incorreto, estado inválido e reenvio concorrente. Publicar OpenAPI antes de integração front-end.

## 5. Pendências e exclusões

Confirmar layout da base RH, locais/trechos, método de importação, formato/escopo/validade do código, catálogo de refeições, janela e exceções, regra de substituição especial, custo e layout PDF. Sem API de multitenancy, departamentos hierárquicos, escopos múltiplos, rascunhos, histórico de importação, laudos, integração com restaurante ou vigência de preço. Sem endpoint de confirmação de entrega física nesta fase. A lista é incremental e não exige implementar todas as rotas antes de validar E1.
    