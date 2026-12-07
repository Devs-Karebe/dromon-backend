# 04 - Arquitetura - MVP

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 0.1 (rascunho para alinhamento) |
| Data | 2026-11-30 |
| Escopo | MVP reduzido — demonstração e piloto Domusa (R0 mínimo + R1 recortado) |
| Depende de | 00 geral ; [02 — Requisitos](<02 - Requisitos - MVP.md>), [03 — Modelo de Domínio](<03 - Modelo de Dominio - MVP.md>) |
| Documento de origem | 04 — Arquitetura (base geral de 25/11/2026) |

Etiquetas: **[DECLARADO]** relato do idealizador; **[PROPOSTA]** sugestão para validação; **[ABERTO]** decisão pendente.

Esta é uma documentação derivada. O documento 00 e os arquivos 01 a 08 gerais permanecem intactos. Os IDs globais são referências de origem; os IDs com prefixo `MVP-` pertencem apenas a esta entrega. Para implementação do MVP, prevalece o recorte do documento 02-MVP após aprovação. Nenhuma proposta altera automaticamente o produto completo.

## Sumário

- 1. Direcionadores e estilo arquitetural
- 2. Visão de contexto
- 3. Módulos e responsabilidades
- 4. Pilha e implantação
- 5. Persistência e concorrência
- 6. Segurança e privacidade
- 7. Fluxos críticos
- 8. Testes e continuidade
- 9. Registro de decisões (ADR)
- 10. Riscos e pontos em aberto

---

## 1. Direcionadores e estilo arquitetural

**[PROPOSTA]** Monólito modular, aplicação web responsiva, API REST, banco relacional único. Reaproveita ADR-001/002/003/005/006 da arquitetura geral, sem pressupor aprovação da pilha. Três interfaces por perfil compartilham API e dados. R0 mínimo prepara acesso e infraestrutura; R1 entrega o fluxo completo reduzido.

| Direcionador | Implicação |
| --- | --- |
| Operação diária de campo | Interface leve, reenvio idempotente e corte no servidor |
| Três perfis | Autorização no servidor por perfil, empresa e local |
| Preço e lista final | Transação, valores decimais e retrato imutável |
| Dados de restrição | Minimização, acesso restrito e auditoria |
| Servidor dedicado (16 GB/250 GB na base geral) | Implantação simples, TLS e backup externo; capacidade a medir |

## 2. Visão de contexto

```mermaid
flowchart TB
    A[Apontador celular] --> WEB[Web responsiva]
    L[Líder computador ou celular] --> WEB
    C[Chefia computador] --> WEB
    WEB --> API[API REST e módulos]
    API --> DB[(Banco relacional)]
    CSV[CSV de funcionários] --> API
    API --> X[CSV consolidado]
    X --> R[Restaurante via envio manual]
    DB --> B[Backup cifrado externo]
```

## 3. Módulos e responsabilidades

| Módulo | Responsabilidade | Requisitos |
| --- | --- | --- |
| identity | Sessão, senha, conta e perfil | MVP-RF-01/02 |
| organization | Departamentos, trechos, escopo, corte | MVP-RF-03/07 |
| people / importer | Cadastro, CSV e prévia | MVP-RF-04 |
| ordering | Pedido, código, estado, duplicidade e painel | MVP-RF-05/06/07/08/09/11 |
| dietary | Decisão de preparo especial por linha | MVP-RF-10 |
| supply | Preço e fechamento/exportação | MVP-RF-12/13 |
| reporting | Indicadores derivados e autoria | MVP-RF-14 |
| audit | Trilha protegida | MVP-RF-15 |
| platform | Configuração, saúde, implantação e backup | RNF-07/09/10/11 |

As interfaces públicas de módulos evitam acesso direto às tabelas alheias. O caso de uso de fechamento coordena `ordering` e `supply` em uma única transação; `reporting` consulta visões autorizadas; eventos internos e auditoria na mesma transação quando críticos. Sem mensageria externa, microsserviços ou cache distribuído.

## 4. Pilha e implantação

| Camada | Proposta | Alternativa / observação |
| --- | --- | --- |
| Front-end | Web responsiva | PWA instalável opcional após medir necessidade |
| Back-end | TypeScript/Node.js ou Python/Django/FastAPI | Escolher uma pilha que a equipe domine (MVP-AB-07) |
| Banco | PostgreSQL | Restrições e segurança por linha |
| Execução | Docker Compose | Instalação direta se justificada |
| Proxy/TLS | Nginx ou Caddy | Acesso externo seguro, sem expor banco |
| Backup | Cópia consistente e cifrada fora do servidor | Para RPO curto, backup base + arquivamento WAL se PostgreSQL |

Ambientes: desenvolvimento com dados fictícios, homologação com dados fictícios, produção piloto segregada. Segredos fora do Git. Migrações versionadas; testar restauração e rollback. Health check, logs, alertas de indisponibilidade e rotina de suporte na janela diária.

## 5. Persistência e concorrência

- `company_id` derivado da sessão; chaves estrangeiras compostas ou validação equivalente de empresa; RLS se PostgreSQL, com papel de aplicação sem bypass e contexto por transação.
- Unicidade de pedido por local/data/tipo com tratamento explícito do trecho nulo; unicidade de linha ativa por pessoa/pedido; preço sem vigências sobrepostas.
- `orders.version` e `If-Match` para alterações; transação serializável ou trava de escopo empresa/data para submissão, revisão e fechamento concorrentes; revalidar duplicidades e estado dentro da transação.
- Fechamento congela preço, tipo efetivo, local, identificação de entrega e CSV; hash e re-download estável. Não reabrir fechamento pelo fluxo normal.
- Índices em empresa/data/status, pessoa/linhas ativas, escopo do apontador e vigência de preço.

## 6. Segurança e privacidade

- Hash lento de senhas (Argon2id ou equivalente), credencial temporária única, troca obrigatória, expiração e revogação de sessão, limite de login e TLS.
- Código de seis dígitos gerado com fonte criptográfica pelo servidor a pedido do líder, exibido uma vez, compartilhado fora do painel do apontador. Guardar MAC com segredo separado, comparação constante, limitar tentativas por conta/local e origem, auditar sem código; revogação invalida imediatamente. Validade diária/semanal permanece aberta. Código compartilhado confirma posse do código, não identidade nem localização; login e escopo continuam obrigatórios.
- Permissão nega por padrão. Contas de chefia e primeiro líder provisionadas por operador autorizado; líder não eleva apontador a outro perfil pelo painel.
- Não armazenar laudos nesta proposta; preparo e eventual referência mínima sob acesso restrito e cifragem quando necessário. Chefia vê agregados e autoria, CSV apenas campos operacionais necessários. Validar política LGPD e retenção antes de dados reais.
- CSV de entrada: tamanho e conteúdo validados; saída neutraliza fórmulas e escapa delimitadores. Auditoria append-only, sem segredos, backups cifrados.

## 7. Fluxos críticos

```mermaid
sequenceDiagram
    participant A as Apontador
    participant API as API
    participant D as Banco
    participant L as Líder
    A->>API: POST submit com código e versão
    API->>D: Valida sessão, escopo, prazo, código e versão
    D-->>API: Pedido SUBMITTED em transação
    API-->>A: Estado atualizado
    L->>API: Revisar especiais e aprovar
    L->>API: Fechar lista
    API->>D: Revalidar pendências e congelar preço/CSV
    API-->>L: ID do fechamento e CSV
```

Consulta de indicadores usa somente linhas fechadas para custo, e retorna pendências separadas. Sem integração automática com restaurante.

## 8. Testes e continuidade

Unidade: regras de estado, preço, código e especial. Integração: importação repetida, concorrência, transação de fechamento, histórico e escopo. Contrato: HTTP e campos do 05-MVP. Ponta a ponta: três perfis e CSV reconciliado. Testar carga depois de medir volume; validar restauração externa. Se cair durante janela crítica, operar manualmente com lista autorizada e conciliar antes do fechamento; exceções após fechamento exigem procedimento acordado (MVP-AB-04/10).

## 9. Registro de decisões (ADR)

Todas as escolhas abaixo são **[PROPOSTA]**, não aprovadas.

| ADR local | Origem global | Contexto / decisão / consequência |
| --- | --- | --- |
| MVP-ADR-001 | ADR-001/002 | Equipe e volume indefinidos; monólito em vez de microsserviços; menor operação, fronteiras mantidas |
| MVP-ADR-002 | ADR-003/005 | Integridade e futuro isolamento; PostgreSQL e RLS propostos; exige testes e migração |
| MVP-ADR-003 | ADR-006 | Uso em campo; web responsiva em vez de nativo; conexão necessária |
| MVP-ADR-004 | ADR-008 | Código agora autoriza pedido coletivo; emissão aleatória por líder, MAC e revogação em vez de código individual determinístico; validação diária/semanal pendente |
| MVP-ADR-005 | ADR-007/009 | Histórico financeiro; fechamento imutável e custo congelado; correção pós-fechamento fora do fluxo |
| MVP-ADR-006 | ADR-010 | Minimização; validação por linha e referência mínima em vez de laudos; RH participa das regras |
| MVP-ADR-007 | ADR-011 | CSV manual e contingência em vez de integração com restaurante; envio registrado pelo líder |
| MVP-ADR-008 | ADR-004/012 | Contêineres e Mermaid, portabilidade e documentação revisável; dependem da pilha |

## 10. Riscos e pontos em aberto

Servidor único, rede móvel, ausência do líder, acesso sensível e duplicidade concorrente são riscos do piloto. MVP-AB-01, MVP-AB-05 a MVP-AB-09 e MVP-AB-12 precisam ser resolvidos antes da operação real. Não há dimensionamento validado nem escolha final de framework.
