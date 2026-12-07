# 07 - Convenções - MVP

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 0.1 (rascunho para alinhamento) |
| Data | 2026-11-30 |
| Escopo | MVP reduzido — demonstração e piloto Domusa (R0 mínimo + R1 recortado) |
| Depende de | 00 geral ; [02 — Requisitos](<02 - Requisitos - MVP.md>), [03 — Modelo de Domínio](<03 - Modelo de Dominio - MVP.md>), [04 — Arquitetura](<04 - Arquitetura - MVP.md>), [05 — Contrato de API](<05 - Contrato de API - MVP.md>), [06 — Backlogs](<06 - Backlogs - MVP.md>) |
| Documento de origem | 07 — Convenções (base geral de 25/11/2026) |

Etiquetas: **[DECLARADO]** relato do idealizador; **[PROPOSTA]** sugestão para validação; **[ABERTO]** decisão pendente.

Esta é uma documentação derivada. O documento 00 e os arquivos 01 a 08 gerais permanecem intactos. Os IDs globais são referências de origem; os IDs com prefixo `MVP-` pertencem apenas a esta entrega. Para implementação do MVP, prevalece o recorte do documento 02-MVP após aprovação. Nenhuma proposta altera automaticamente o produto completo.

## Sumário

- 1. Princípios e idioma
- 2. Nomenclatura
- 3. Banco, código e API
- 4. Segurança e dados
- 5. Testes, Git e versionamento
- 6. Interface, acessibilidade e documentação
- 7. Checklist de revisão
- 8. Exceções e pontos em aberto

---

## 1. Princípios e idioma

**[PROPOSTA]** Aplicar as convenções do documento 07 geral ao recorte MVP, sem criar padrões concorrentes. Código em inglês, interface e documentação em português do Brasil. Segurança, privacidade e testes são parte da entrega. A linguagem e as ferramentas ficam pendentes de MVP-AB-07.

## 2. Nomenclatura

| Elemento | Padrão | Exemplo |
| --- | --- | --- |
| Tabelas e campos | Singular e snake_case | `person`, `order_line`, `orders` |
| Chaves | `id`, `<entity>_id` | `person_id` |
| Booleanos | `is_`, `has_`, `must_` | `is_active` |
| Instantes e datas | `_at`, `_date` | `closed_at`, `meal_date` |
| Rotas | Plural e kebab-case | `/authorization-codes` |
| Enumerações e erros | UPPER_SNAKE_CASE | `PENDING_SPECIAL` |
| Eventos | Entidade e verbo no passado | `order.submitted` |
| Casos de uso | Verbo + objeto | `SubmitOrder`, `CloseDispatch` |
| Configuração | Prefixo `DROMOS_` | `DROMOS_DATABASE_URL` |

Glossário conforme o 03-MVP: apontador (`segment_clerk`), líder (`meal_leader`), chefia (`management`), funcionário cadastrado (`person`), credencial (`app_user`), código (`authorization_code`), fechamento/envio (`dispatch`), preço (`meal_price`). Código não é senha nem prova de identidade individual.

## 3. Banco, código e API

- UUID gerado no servidor; `company_id` nas entidades de negócio; instantes UTC e data civil no fuso da empresa. Dinheiro decimal(12,2), jamais float.
- FKs, unicidade, CHECK e índices protegem integridade. Desativar em vez de apagar cadastro com histórico; auditoria somente inclusão, sujeita à política de retenção aprovada.
- Migrações versionadas e testadas; jamais alterar migração aplicada. Atualizar Mermaid ER no mesmo PR; marcar PK/FK/UK e usar pé de galinha.
- Monólito modular com `interface`, `application`, `domain`, `infrastructure`. Casos de uso coordenam transações; nenhuma regra crítica só no front-end. Acesso ao banco por infraestrutura, módulos comunicam-se por interfaces explícitas.
- REST `/api/v1`, JSON `snake_case`, RFC 9457, `Idempotency-Key` e `If-Match` conforme 05-MVP. Validação explícita de campos; negar permissões por padrão; não expor erros internos.

## 4. Segurança e dados

TLS; senhas com hash lento, códigos com MAC protegido, expiração e limite de tentativas; segredos fora do repositório. Não registrar senha, código, token, laudo, diagnóstico ou detalhes sensíveis. Logs estruturados com `request_id`, ação, instante e identificadores mínimos; auditoria de decisões separada. Dados fictícios em teste. CSV validado e neutralizado contra fórmulas de planilha. Backup cifrado externo e restauração testada. Isolamento por empresa e escopo testado em cada rota. Retenção, fundamento de tratamento e informações alimentares devem ser validados antes do piloto real (MVP-AB-05/12).

## 5. Testes, Git e versionamento

| Tipo | Obrigatório para o MVP |
| --- | --- |
| Unidade | Estados, código, corte, especiais, duplicidade, preço |
| Integração | Transações, reimportação, concorrência, fechamento imutável |
| Contrato | HTTP, campos, erros e projeção por perfil |
| Segurança | Usuário desativado, escopo, tenant, tentativas e dados sensíveis |
| Ponta a ponta | Três perfis, CSV e dashboard reconciliados |
| Operação | Restauração, contingência e carga medida |

Formato Dado/Quando/Então; relógio injetável, dados determinísticos. CI executa formatador, análise estática, testes e dependências. `main` protegido, branches pequenas (`feature/MVP-US-006`), revisão e squash quando apropriado. Commits no padrão `feat(ordering): validar código` com referências à história e requisito. Idioma de commits e comentários: português recomendado, a confirmar. Versionamento semântico e notas de entrega; compatibilidade de API e migrações planejadas.

## 6. Interface, acessibilidade e documentação

Apontador: fluxo móvel curto, busca nominal, total sempre visível, confirmação e retorno de status; código como texto de seis dígitos, não número. Líder: pendências destacadas por texto e estado, não apenas cor; decisões explícitas e motivo obrigatório quando pertinente. Chefia: valores em BRL, filtros por período/local, rótulo de custo estimado. Todas as telas com estados de vazio, carregamento, erro e sucesso; teclado, contraste e rótulos acessíveis.

Docs as Code: preservar 00 e 01–08 gerais; manter estes oito arquivos numa pasta MVP separada. Alterações atualizam requisito, domínio, API, backlog e ADR na mesma revisão. Novos itens usam IDs locais `MVP-`; mapear origem global quando existir. Pendências no 02-MVP, sem modificar Apêndice B do 00 geral. README e OpenAPI serão produzidos no repositório.

## 7. Checklist de revisão

- [ ] Requisito e história vinculados; aceite positivo e negativo testado.
- [ ] Permissões e escopo no servidor; nenhuma exposição de dados sensíveis.
- [ ] Mudanças de estado e preço histórico consistentes; operações idempotentes.
- [ ] Interface móvel acessível, mensagens pt-BR; CSV e painel reconciliados.
- [ ] Migração, diagrama, contrato e documentação revisados; CI verde.
- [ ] Backup/contingência verificados antes do piloto; decisões abertas registradas.

## 8. Exceções e pontos em aberto

Qualquer desvio de convenção requer justificativa e registro. Framework, ferramentas, retenção e metas de operação dependem de MVP-AB-06/07/12. Esta documentação não significa que o código, testes ou infraestrutura já foram implementados.
