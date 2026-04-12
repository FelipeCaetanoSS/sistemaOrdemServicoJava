# Testando a API no Postman

Guia passo a passo para importar e executar a collection de testes do **Sistema de Ordem de Serviço** no Postman Desktop.

---

## 1. Pré-requisitos

- **Postman Desktop** instalado → [download](https://www.postman.com/downloads/)
- **Aplicação Spring Boot rodando** em `http://localhost:8080`:
  ```bash
  ./mvnw spring-boot:run
  ```
  Aguarde a mensagem `Started SistemaOrdemServicoApplication in X seconds`.

---

## 2. Importar a collection e o environment

1. Abra o Postman.
2. Clique em **Import** (canto superior esquerdo, ao lado de *My Workspace*).
3. Arraste os dois arquivos desta pasta para a janela de import:
   - `SistemaOS.postman_collection.json`
   - `SistemaOS.postman_environment.json`
4. Clique em **Import**.

Você deve ver:
- Uma collection **Sistema OS - Ordem de Serviço** na aba *Collections* (sidebar esquerda).
- Um environment **Sistema OS - Local** na aba *Environments*.

---

## 3. Selecionar o environment

No canto **superior direito** do Postman há um seletor de environment (provavelmente mostrando *No Environment*). Clique nele e selecione **Sistema OS - Local**.

> Sem isso, as variáveis `{{baseUrl}}`, `{{roleTechnicianId}}`, etc. ficarão vazias e os requests vão falhar.

---

## 4. Executar a collection inteira (Collection Runner)

Esta é a forma mais rápida de ver **todos os 36 requests e 48 asserções** rodando de uma vez.

1. Na sidebar, clique com o botão direito na collection **Sistema OS - Ordem de Serviço**.
2. Selecione **Run collection**.
3. Na tela do *Runner*:
   - Mantenha todos os requests marcados (ordem já está correta: Roles → Users → Equipments → Service Orders).
   - Confirme que o environment selecionado é **Sistema OS - Local**.
   - Clique no botão azul **Run Sistema OS - Ordem de Serviço**.
4. Acompanhe a execução em tempo real. Ao final você verá algo como:

   ```
   ✅ 36 requests · 48 assertions · 0 failed
   ```

Cada request tem os testes definidos na aba **Tests** (status code, formato do response, etc.), e você pode clicar em cada linha do runner para inspecionar request, response e asserções individualmente.

---

## 5. Executar request por request (modo manual)

Útil para explorar a API, depurar ou entender o fluxo.

1. Expanda a collection **Sistema OS - Ordem de Serviço** na sidebar.
2. Abra as pastas na ordem sugerida e execute os requests **de cima para baixo**:

### Ordem obrigatória (as variáveis são encadeadas)

| # | Pasta | Request | O que faz |
|---|---|---|---|
| 1 | 1. Roles | `POST Create Role - Technician` | Cria role `TECHNICIAN_<runId>` e salva `roleTechnicianId` |
| 2 | 1. Roles | `POST Create Role - Requester`  | Cria role `REQUESTER_<runId>` e salva `roleRequesterId` |
| 3 | 2. Users | `POST Create User - Requester`  | Cria usuário solicitante, salva `userRequesterId` |
| 4 | 2. Users | `POST Create User - Technician` | Cria usuário técnico, salva `userTechnicianId` |
| 5 | 3. Equipments | `POST Create Equipment`    | Cria equipamento, salva `equipmentId` |
| 6 | 4. Service Orders | `POST Create Service Order` | Cria OS, salva `serviceOrderId` |
| 7 | 4. Service Orders | `POST Add Intervention`     | Adiciona intervenção na OS |
| 8 | 4. Service Orders | `PATCH ... OPEN → IN_PROGRESS` | Muda status |
| 9 | 4. Service Orders | `PATCH ... IN_PROGRESS → FINISHED` | Muda status |

Os demais requests (GETs, cenários de 400/404) podem ser rodados em qualquer ordem depois desses 9.

> ⚠️ Se você pular os POSTs iniciais, os requests seguintes vão falhar porque `{{roleTechnicianId}}`, `{{userRequesterId}}`, `{{equipmentId}}` e `{{serviceOrderId}}` estarão vazios.

---

## 6. Como ver as variáveis sendo preenchidas

Depois de rodar um POST "happy path":

1. Canto superior direito → clique no **ícone de olho** 👁 ao lado do seletor de environment.
2. Um popup mostra os valores atuais de cada variável (`roleTechnicianId = 5`, `userRequesterId = 12`, etc.).
3. Esses valores foram setados pelo script da aba **Tests** do request via `pm.environment.set(...)`.

Alternativamente: aba **Environments** na sidebar → clique em *Sistema OS - Local* → você vê uma tabela editável com todas as variáveis.

---

## 7. Interpretando os resultados dos testes

Cada request tem uma aba **Test Results** no painel de response (parte inferior). Exemplos:

- ✅ Verde `status 201` — o request retornou o status esperado.
- ✅ Verde `is array` — o body é um JSON array.
- ❌ Vermelho — a asserção falhou; clique para ver a mensagem (ex.: `expected 200 but got 404`).

Nos testes de erro (`→ 400`, `→ 404`, `→ 409`) o objetivo é justamente **confirmar que a API rejeita inputs inválidos com o código correto** — um 400 aqui é sucesso do teste, não um bug.

---

## 8. Cenários cobertos (resumo)

| Categoria | Qtd | Exemplos |
|---|---|---|
| **Happy path** | 14 | Criar role/user/equipment/OS, listar, buscar por id, transições válidas |
| **Validação (400)** | 9 | Campos obrigatórios vazios, email inválido, enum inválido, campo ausente |
| **Not Found (404)** | 8 | IDs inexistentes em GET/POST/PATCH, FKs inválidas |
| **Conflict (409)** | 1 | Transição de status inválida (`FINISHED → OPEN`) |
| **Filtros/query** | 4 | Listagem por `?status=OPEN`, status inválido |

**Total: 36 requests · 48 asserções.**

---

## 9. Dicas úteis

### Re-executar do zero
A collection é **idempotente**: um pre-request script na raiz da collection gera um `runId = Date.now()` único por execução, e os POSTs usam `TECHNICIAN_{{runId}}`, `maria_{{runId}}@empresa.com`, `SN-HP-{{runId}}`. Isso evita colisões de unique constraints no banco H2 quando você roda várias vezes sem limpar os dados.

### Mudar a URL da API
Se a app rodar em outra porta/host, edite o environment **Sistema OS - Local** → variável `baseUrl`.

### Ver os requests em formato cURL
Em qualquer request, clique em **Code** (botão `</>` no canto direito do painel de request) → selecione *cURL*. Útil para copiar e rodar no terminal.

### Rodar via linha de comando (Newman)
Se preferir CI/CD ou terminal:
```bash
npx newman run postman/SistemaOS.postman_collection.json \
  -e postman/SistemaOS.postman_environment.json
```

---

## 10. Troubleshooting

| Sintoma | Causa provável | Solução |
|---|---|---|
| `Could not get response` / `ECONNREFUSED` | App Spring Boot não está rodando | `./mvnw spring-boot:run` e aguardar inicialização |
| Todos os requests retornam 404 em `/api/...` | `baseUrl` errado ou environment não selecionado | Selecione *Sistema OS - Local* no canto superior direito |
| `POST Create User` retorna 404 "Role não encontrada" | Pulou os POSTs de role | Rode `POST Create Role - Technician` e `- Requester` antes |
| `POST Create Service Order` retorna 400/404 | `equipmentId` ou `userRequesterId` vazios | Rode os POSTs das pastas 1, 2 e 3 antes da pasta 4 |
| Assertion `status 201` falha com `409 Conflict` | Banco já tem registros do run anterior e o `runId` não está sendo aplicado | Use o Collection Runner (executa o pre-request da collection) em vez de executar um único request isolado |

---

## Estrutura dos arquivos

```
postman/
├── README.md                              ← este guia
├── SistemaOS.postman_collection.json      ← 36 requests organizados em 4 pastas
└── SistemaOS.postman_environment.json     ← baseUrl + variáveis encadeadas
```
