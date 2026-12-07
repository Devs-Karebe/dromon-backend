# 09 - CI/CD - Convenções

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 1.0 |
| Data | 2026-12-02 |
| Escopo | Pipeline de CI/CD do Backend |
| Depende de | [07 — Convenções](../docs/07%20-%20Convencoes%20-%20MVP.md) |

## Sumário

- 1. Branches e Fluxo
- 2. Commits
- 3. Pull Requests
- 4. Promoção entre Ambientes
- 5. Workflows do GitHub Actions
- 6. Status Checks Obrigatórios
- 7. GitHub Environments
- 8. Secrets e Variáveis

---

## 1. Branches e Fluxo

### Branches Permanentes

- **develop**: Branch de desenvolvimento integrado
- **homolog**: Branch de homologação/staging
- **main**: Branch de produção

### Branches de Trabalho

- **feature/**: Novas funcionalidades
- **fix/**: Correções de bugs
- **hotfix/**: Correções urgentes em produção
- **chore/**: Tarefas de manutenção
- **refactor/**: Refatorações
- **test/**: Alterações em testes
- **docs/**: Alterações em documentação

### Fluxo Obrigatório

```
feature/xxx → develop
fix/xxx → develop
hotfix/xxx → develop
chore/xxx → develop
refactor/xxx → develop
test/xxx → develop
docs/xxx → develop

develop → homolog
homolog → main
```

**Regras:**
- Branches de trabalho só podem mesclar em `develop`
- Apenas `develop` pode mesclar em `homolog`
- Apenas `homolog` pode mesclar em `main`
- PRs diretos para `homolog` ou `main` são bloqueados pelo fluxo

---

## 2. Commits

### Formato Conventional Commits

```
<tipo>(<escopo>): <descrição>

[corpo opcional]

[rodapé opcional]
```

### Tipos Permitidos

- **feat**: Nova funcionalidade
- **fix**: Correção de bug
- **docs**: Alteração em documentação
- **style**: Formatação, ponto e vírgula, etc (sem alteração de código)
- **refactor**: Refatoração
- **perf**: Melhoria de performance
- **test**: Adição ou alteração de testes
- **chore**: Alterações em build process, ferramentas, bibliotecas
- **build**: Alterações em sistema de build
- **ci**: Alterações em CI/CD
- **revert**: Reversão de commit anterior

### Escopos Comuns

- **ordering**: Sistema de pedidos
- **auth**: Autenticação e autorização
- **api**: Camada de API
- **db**: Banco de dados/migrações
- **security**: Segurança
- **infra**: Infraestrutura

### Exemplos

```
feat(ordering): adicionar validação de código de autorização
fix(auth): corrigir expiração de token JWT
docs(atualizar README com instruções de CI/CD)
ci(configurar workflow de deploy para produção)
```

### Referências

Incluir referências a issues e requisitos quando aplicável:

```
feat(ordering): adicionar validação de código (#123)

Refs: MVP-REQ-004
```

---

## 3. Pull Requests

### Título do PR

Deve seguir o formato Conventional Commits:

```
feat(ordering): adicionar validação de código
fix(auth): corrigir expiração de token
```

### Descrição do PR

Utilizar o template `.github/pull_request_template.md` e incluir:

- Motivo da alteração
- Impacto e riscos
- Lista de alterações principais
- Como foi testado
- Checklist de validação

### Revisores

- Pelo menos um revisor deve ser atribuído
- CODEOWNERS define revisores obrigatórios por área
- Alterações em segurança/infraestrutura requerem aprovação do tech-lead

### Auto-Aprovação

PRs elegíveis para auto-aprovação (apenas para `develop`):

- Não provenientes de forks
- Sem alterações em arquivos sensíveis (workflows, segurança, infraestrutura)
- Todos os status checks obrigatórios passaram
- SHA do PR corresponde ao último commit da branch

---

## 4. Promoção entre Ambientes

### Desenvolvimento (develop)

- Integração contínua ativa
- Testes unitários e de integração
- Validação Docker
- Auto-merge habilitado para PRs elegíveis

### Homologação (homolog)

- Deploy automático após merge em `develop`
- Ambiente de staging para testes de aceitação
- Imagem Docker identificada por SHA
- Health checks pós-deployment
- Requer aprovação manual para promoção a produção

### Produção (main)

- Deploy automático após merge em `homolog`
- Requer aprovação manual
- Imagem validada em homologação
- Health checks pós-deployment
- Procedimento de rollback automático em falha

---

## 5. Workflows do GitHub Actions

### pr-validation.yml

**Trigger:** Pull requests (opened, edited, synchronize, reopened)

**Validações:**
- Prefixo de branch (feature/, fix/, hotfix/, etc)
- Fluxo de origem/destino (branch flow)
- Conventional Commits em todos os commits
- Título do PR (Conventional Commits)
- Descrição do PR (mínimo 20 caracteres)
- Detecção de alterações sensíveis
- Revisores atribuídos

**Concurrency:** Cancela execuções obsoletas

### backend-ci.yml

**Trigger:** Pull requests e push (develop, homolog, main)

**Etapas:**
- Setup JDK 21
- Cache Maven e Maven Wrapper
- Validação do Maven Wrapper
- Compilação
- Testes unitários
- Testes de integração
- Empacotamento
- Upload de artefatos (JAR, relatórios de teste)

**Concurrency:** Cancela execuções obsoletas

### docker-validation.yml

**Trigger:** Pull requests e push (apenas quando arquivos Docker mudam)

**Validações:**
- Dockerfile (multi-stage, non-root user, base image)
- Docker Compose (sintaxe, health checks, volumes)
- .dockerignore (exclusões obrigatórias)

**Testes:**
- Build da imagem Docker
- Geração de chaves JWT temporárias
- Inicialização de PostgreSQL e Redis
- Validação de migrations Flyway
- Inicialização do container da aplicação
- Health checks do Actuator

**Concurrency:** Cancela execuções obsoletas

### auto-approve.yml

**Trigger:** Pull requests (apenas para branch `develop`)

**Condições:**
- PR não é de fork
- Destino é `develop`
- Sem alterações sensíveis
- Todos os checks obrigatórios passaram
- SHA verificado
- Auto-merge habilitado no repositório

**Permissões Mínimas:**
- pull-requests: write
- contents: read

**Concurrency:** Cancela execuções obsoletas

### deploy-homolog.yml

**Trigger:** Push para branch `homolog`

**Condição:** `HOMOLOG_DEPLOYMENT_ENABLED=true`

**Etapas:**
- Build e push da imagem Docker
- Deploy (Kubernetes ou Docker Compose)
- Health checks pós-deployment
- Criação de deployment no GitHub

**Concurrency:** NÃO cancela deployments ativos

### deploy-production.yml

**Trigger:** Push para branch `main`

**Condição:** `PRODUCTION_DEPLOYMENT_ENABLED=true`

**Etapas:**
- Validação da imagem de homologação
- Build e push da imagem Docker
- Deploy (Kubernetes ou Docker Compose)
- Health checks pós-deployment
- Rollback automático em falha
- Criação de deployment no GitHub

**Concurrency:** NÃO cancela deployments ativos

---

## 6. Status Checks Obrigatórios

Para PRs direcionados a `develop`:

- ✅ PR Validation
- ✅ Build and Test
- ✅ Validate Docker Configuration
- ✅ Build and Test Docker Image

Para merges em `homolog`:

- ✅ Todos os checks acima
- ✅ Deploy to Homolog

Para merges em `main`:

- ✅ Todos os checks de homolog
- ✅ Validate Homolog Image
- ✅ Deploy to Production

---

## 7. GitHub Environments

### homolog

- **URL:** Configurável via variável `HOMOLOG_URL`
- **Proteção:** Nenhuma (automático)
- **Secrets:** KUBECONFIG_HOMOLOG (se Kubernetes)

### production

- **URL:** Configurável via variável `PRODUCTION_URL`
- **Proteção:** Aprovação manual obrigatória
- **Secrets:** KUBECONFIG_PRODUCTION (se Kubernetes)

---

## 8. Secrets e Variáveis

### Secrets (Configurar no GitHub)

**Container Registry:**
- `CONTAINER_REGISTRY_USERNAME`
- `CONTAINER_REGISTRY_PASSWORD`

**Kubernetes (se aplicável):**
- `KUBECONFIG_HOMOLOG`
- `KUBECONFIG_PRODUCTION`

### Variáveis de Repositório (Configurar no GitHub)

**Geral:**
- `CONTAINER_REGISTRY`: URL do registry (ex: ghcr.io/dromos)

**Homologação:**
- `HOMOLOG_DEPLOYMENT_ENABLED`: `true` ou `false`
- `HOMOLOG_DEPLOYMENT_TYPE`: `kubernetes` ou `docker-compose`
- `HOMOLOG_URL`: URL do ambiente de homologação
- `HOMOLOG_SSH_HOST`: Host SSH (se Docker Compose)
- `HOMOLOG_DEPLOY_PATH`: Caminho de deploy (se Docker Compose)

**Produção:**
- `PRODUCTION_DEPLOYMENT_ENABLED`: `true` ou `false`
- `PRODUCTION_DEPLOYMENT_TYPE`: `kubernetes` ou `docker-compose`
- `PRODUCTION_URL`: URL do ambiente de produção
- `PRODUCTION_SSH_HOST`: Host SSH (se Docker Compose)
- `PRODUCTION_DEPLOY_PATH`: Caminho de deploy (se Docker Compose)

---

## 9. Configurações Necessárias no GitHub

### Branch Protection Rules

**Branch: develop**
- Require pull request before merging: ✅
- Require approvals: 1
- Dismiss stale PR approvals: ✅
- Require status checks: ✅
  - PR Validation
  - Build and Test
  - Validate Docker Configuration
  - Build and Test Docker Image
- Require branches to be up to date: ✅

**Branch: homolog**
- Require pull request before merging: ✅
- Require approvals: 1 (tech-lead)
- Require status checks: ✅
  - Todos os checks de develop
  - Deploy to Homolog
- Require branches to be up to date: ✅

**Branch: main**
- Require pull request before merging: ✅
- Require approvals: 2 (tech-lead + backend-team)
- Require status checks: ✅
  - Todos os checks de homolog
  - Validate Homolog Image
  - Deploy to Production
- Require branches to be up to date: ✅
- Do not allow bypassing: ✅

### Repository Settings

- **Allow auto-merge**: Habilitar para permitir auto-merge de PRs elegíveis
- **Allow auto-merge on pull requests**: Habilitar
- **Allow rebase merging**: Desabilitar
- **Allow squash merging**: Habilitar
- **Allow merge committing**: Desabilitar

### Rulesets (Opcional)

Criar ruleset para reforçar branch protection:
- Bloquear pushes diretos para branches protegidos
- Exigir PR para alterações
- Exigir aprovações específicas por área

---

## 10. Troubleshooting

### PR não é auto-aprovado

Verificar:
- PR é de fork? (não elegível)
- Destino é `develop`? (apenas develop)
- Alterações sensíveis? (workflows, segurança, infra)
- Status checks passaram?
- Auto-merge habilitado no repositório?

### Deployment não executa

Verificar:
- Variável `*_DEPLOYMENT_ENABLED` está `true`?
- Secrets configurados corretamente?
- Branch correto (homolog/main)?

### Health checks falham

Verificar:
- URL do ambiente configurada corretamente
- Aplicação iniciou corretamente
- Firewall permite acesso
- JWT keys configuradas
