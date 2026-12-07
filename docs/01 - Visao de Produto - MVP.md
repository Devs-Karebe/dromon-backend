# 01 - Visão de Produto - MVP

| Campo | Valor |
| --- | --- |
| Projeto | PROJETO DROMOS |
| Versão | 0.1 (rascunho para alinhamento) |
| Data | 2026-11-30 |
| Escopo | MVP reduzido — demonstração e piloto Domusa (R0 mínimo + R1 recortado) |
| Depende de | 00 geral |
| Documento de origem | 01 — Visão de Produto (base geral de 25/11/2026) |

Etiquetas: **[DECLARADO]** relato do idealizador; **[PROPOSTA]** sugestão para validação; **[ABERTO]** decisão pendente.

Esta é uma documentação derivada. O documento 00 e os arquivos 01 a 08 gerais permanecem intactos. Os IDs globais são referências de origem; os IDs com prefixo `MVP-` pertencem apenas a esta entrega. Para implementação do MVP, prevalece o recorte do documento 02-MVP após aprovação. Nenhuma proposta altera automaticamente o produto completo.

## Sumário

- 1. Resumo executivo
- 2. Problema, oportunidade e objetivos
- 3. Proposta de valor e três frentes
- 4. Personas e jornadas
- 5. Jornada integrada e telas
- 6. Escopo e fora de escopo
- 7. Indicadores de sucesso
- 8. Demonstração e piloto
- 9. Riscos e hipóteses
- 10. Decisões pendentes

---

## 1. Resumo executivo

**[DECLARADO]** O MVP do Dromos deve demonstrar o núcleo do produto para a Domusa: um apontador ou responsável de departamento pede marmitas nominalmente, o líder de refeições centraliza e valida os pedidos, e a chefia acompanha quantidades e custos. A lista final é exportada para o restaurante, sem necessidade de construir um portal para o fornecedor nesta entrega.

A visão global 00 continua sendo a referência do produto completo. Este recorte reduz inclusive parte do R1 originalmente previsto; não altera a ambição de evolução do sistema.

## 2. Problema, oportunidade e objetivos

| Problema global | Objetivo global | Resultado no MVP |
| --- | --- | --- |
| P-01: listas heterogêneas | OBJ-01 | Pedido por nomes cadastrados |
| P-02: alterações sem registro | OBJ-02 | Revisão central e histórico básico |
| P-03: busca manual de especiais | OBJ-03 (parcial) | Fila de solicitações especiais, decisão humana |
| P-04: duplicidade | OBJ-04 | Alerta e resolução de nomes repetidos |
| P-07: falta de visão financeira | OBJ-06 | Quantidade e custo estimado por local e período |
| P-08: janela crítica | OBJ-07 (parcial) | Corte simples e fechamento central |

## 3. Proposta de valor e três frentes

| Frente | Perfil | Valor demonstrável |
| --- | --- | --- |
| 1 — Solicitação | Apontador / responsável de departamento | Selecionar funcionários e confirmar pedido com código de seis dígitos |
| 2 — Operação | Líder de refeições | Pré-configurar contas e funcionários; receber, revisar, validar, fechar e exportar |
| 3 — Gestão | Chefia / gerente / proprietário | Entender volumes, autoria e custo estimado por dia e local |

**[PROPOSTA]** Uma aplicação web, três áreas conforme perfil, uma base de dados. Não são três aplicações independentes.

## 4. Personas e jornadas

### 4.1 Apontador (PF-02)

Usa acesso individual pré-criado pelo líder. Seleciona seu trecho ou departamento, marca os funcionários que receberão refeição e sinaliza especiais quando necessário. Confere total, informa o código e envia. Consulta o resultado sem acessar dados de outros locais.

### 4.2 Líder de refeições (PF-03)

Mantém estrutura, lista de pessoas, contas, códigos e preço. Recebe pedidos em painel, ajusta divergências, valida cada especial, resolve duplicidades e gera CSV. Recusa apenas a solicitação especial indevida e preserva a refeição padrão quando segura; não cancela automaticamente a refeição da pessoa. O restaurante prepara e entrega fora do sistema.

### 4.3 Chefia (PF-04)

Consulta o dia e períodos anteriores, quantidades de pedidos e marmitas, custo estimado e distribuição por trechos/departamentos. Não precisa revisar ou aprovar pedidos. Sem informação de receitas ou faturas, o painel não calcula rentabilidade nem confirma despesa paga.

## 5. Jornada integrada e telas

```mermaid
flowchart LR
    A[Configuração pelo líder] --> B[Apontador seleciona nomes]
    B --> C[Confirma com código]
    C --> D[Painel do líder]
    D --> E[Revisão e especiais]
    E --> F[Fechamento]
    F --> G[CSV para restaurante]
    F --> H[Dashboard da chefia]
```

| Área | Telas mínimas propostas |
| --- | --- |
| Comum | Login, troca de senha, saída |
| Apontador | Novo pedido com lista e busca; revisão e código; meus pedidos |
| Líder | Painel do dia; detalhe/revisão; pessoas/importação; locais/contas; códigos/preço; consolidação e exportação |
| Chefia | Dashboard com filtros e detalhamento agregado por local/autor |

## 6. Escopo e fora de escopo

| Entra | Fica para evolução (recorte proposto) |
| --- | --- |
| Três perfis e contas pré-configuradas | Login de cada funcionário, TI com painel, restaurante com portal |
| Cadastro nominal e importação simples | Integração com RH/folha, cadastro de cargos completo, onboarding guiado |
| Pedido coletivo por trecho ou departamento | Pedido individual autônomo, recorrência, extras sem nome, transferência automatizada |
| Código de autorização e revisão | Notificações automáticas, escala de motoristas, regras específicas de terceirizados |
| Decisão manual dos especiais | Automação de elegibilidade, armazenamento de laudos, alertas de vencimento |
| Exportação CSV e envio manual | Integração WhatsApp/e-mail, PDF, confirmação digital do restaurante, rastreio de entrega |
| Custo estimado, histórico e filtros | Faturamento, pagamento, ROI, relatórios avançados, multiempresa comercial, GPS, IA, app nativo |

Segurança, backup e integridade não são retirados por se tratar de MVP. Escopo de operação real depende das pendências do documento 02-MVP.

## 7. Indicadores de sucesso

**[PROPOSTA]** Medir antes/depois sem inventar metas: tempo de montagem do pedido, tempo de consolidação, diferença de contagem contra lista manual, pendências resolvidas antes do fechamento, adoção nos locais piloto e conferência de custo. Metas numéricas após linha de base. KPIs gerenciais no 02-MVP.

## 8. Demonstração e piloto

1. Preparar dados fictícios: dois trechos e administração; usuários dos três perfis; preço ilustrativo R$ 20,00.
2. Apontador envia 10 nomes (incluindo quatro especiais) usando código correto; repetir com código inválido para provar bloqueio.
3. Líder aprova três especiais, converte um indevido em padrão quando seguro, resolve eventuais duplicidades e fecha.
4. Exportar CSV, registrar envio manual e abrir chefia: 10 marmitas, três especiais, sete padrões, R$ 200,00 estimados com preço único.
5. Antes de dados reais, validar privacidade, critérios alimentares, CSV, infraestrutura e contingência; rodar paralelo com processo atual; expandir somente após conciliação.

## 9. Riscos e hipóteses

| Origem global | Risco | Mitigação |
| --- | --- | --- |
| RK-01 | Apontador retorna ao WhatsApp | Testar fluxo móvel e poucos toques |
| RK-02 | Rede ruim | Reenvio idempotente e procedimento manual |
| RK-03 | Ausência do líder | Definir substituto antes do piloto |
| RK-04 | Exposição de dados sensíveis | Sem laudos no MVP; visibilidade mínima |
| RK-05 | Crescimento de escopo | Priorizar as três frentes e registrar mudanças |
| RK-09 | Preço desatualizado | Vigência e histórico congelado |

## 10. Decisões pendentes

O catálogo único de pendências MVP-AB está no 02-MVP. Não foram decididos cronograma, equipe, pilha, preço real ou validade definitiva do código. O roteiro de apresentação é proposta; os exemplos são fictícios.
