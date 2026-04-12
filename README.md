# Sistema de Ordem de Serviço (OS) — API REST

Sistema para gerenciamento de ordens de serviço de manutenção de equipamentos. Controla o ciclo completo: cadastro de equipamentos, abertura de OS, atribuição automática de técnicos, controle de status com validação de transições e registro de histórico/intervenções.

## Tecnologias

- **Java 17** + **Spring Boot 3.2**
- **Spring Data JPA** / Hibernate
- **H2 Database** (modo arquivo — dados persistem entre reinícios)
- **Bean Validation** (Jakarta Validation)
- **Clean Architecture** (model → repository → usecase → controller)

## Como Executar

```bash
# Clonar e entrar no diretório
cd sistema-ordem-servico

# Executar (Maven Wrapper incluso)
./mvnw spring-boot:run
```

A aplicação inicia em **http://localhost:8080**.

### H2 Console (Debug)

Acesse http://localhost:8080/h2-console com:
- **JDBC URL:** `jdbc:h2:file:./data/ordem_servico`
- **User:** `sa`
- **Password:** *(vazio)*

## Modelagem de Dados

```
┌──────────────┐     ┌──────────────────────┐     ┌──────────────┐
│    roles     │     │       users          │     │  equipments  │
├──────────────┤     ├──────────────────────┤     ├──────────────┤
│ id (PK)      │◄────│ role_id (FK)         │     │ id (PK)      │
│ name         │     │ id (PK)              │     │ name         │
└──────────────┘     │ name                 │     │ serial_number│
                     │ email                │     │ location     │
                     │ active               │     │ active       │
                     └──────────┬───────────┘     └──────┬───────┘
                                │                        │
                     ┌──────────┴────────────────────────┴───────┐
                     │          service_orders                    │
                     ├───────────────────────────────────────────┤
                     │ id (PK)                                   │
                     │ equipment_id (FK → equipments)            │
                     │ requester_id (FK → users)                 │
                     │ technician_id (FK → users, nullable)      │
                     │ description                               │
                     │ status (OPEN|IN_PROGRESS|FINISHED|CANCELED)│
                     │ created_at                                 │
                     └──────────────────┬────────────────────────┘
                                        │
                     ┌──────────────────┴────────────────────────┐
                     │          service_history                   │
                     ├───────────────────────────────────────────┤
                     │ id (PK)                                   │
                     │ service_order_id (FK → service_orders)    │
                     │ event_type (CREATED|ASSIGNED|STATUS_CHANGED│
                     │            |INTERVENTION)                 │
                     │ description                               │
                     │ timestamp                                 │
                     └───────────────────────────────────────────┘
```

## Regras de Negócio

### Status da OS e Transições Válidas

| Status Atual  | Transições Permitidas       |
|---------------|-----------------------------|
| OPEN          | IN_PROGRESS, CANCELED       |
| IN_PROGRESS   | FINISHED, CANCELED          |
| FINISHED      | *(nenhuma — estado final)*  |
| CANCELED      | *(nenhuma — estado final)*  |

Transições inválidas retornam **HTTP 409 Conflict**.

### Atribuição Automática de Técnico

Ao criar uma OS, o sistema seleciona automaticamente o técnico com **menor carga de OS ativas** (status OPEN ou IN_PROGRESS). Critérios:

- Usuário com role `TECNICO`
- `active = true`
- Menor contagem de OS em andamento

Se nenhum técnico elegível existir, a OS é criada sem técnico e o histórico registra "Sem técnico disponível no momento".

### Histórico Automático

Toda ação relevante gera entrada automática no histórico:

| Evento          | Quando                                   |
|-----------------|------------------------------------------|
| CREATED         | OS é criada                              |
| ASSIGNED        | Técnico é atribuído (ou não disponível)  |
| STATUS_CHANGED  | Status da OS muda                        |
| INTERVENTION    | Intervenção técnica é adicionada         |

## Endpoints da API

### Roles

| Método | Endpoint          | Descrição        |
|--------|-------------------|------------------|
| POST   | `/api/roles`      | Criar role       |
| GET    | `/api/roles`      | Listar roles     |
| GET    | `/api/roles/{id}` | Buscar role por ID |

```bash
# Criar role
curl -X POST http://localhost:8080/api/roles \
  -H "Content-Type: application/json" \
  -d '{"name": "TECNICO"}'
```

### Usuários

| Método | Endpoint          | Descrição          |
|--------|-------------------|--------------------|
| POST   | `/api/users`      | Criar usuário      |
| GET    | `/api/users`      | Listar usuários    |
| GET    | `/api/users/{id}` | Buscar por ID      |

```bash
# Criar usuário
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Carlos Silva", "email": "carlos@empresa.com", "roleId": 1}'
```

### Equipamentos

| Método | Endpoint               | Descrição              |
|--------|------------------------|------------------------|
| POST   | `/api/equipments`      | Criar equipamento      |
| GET    | `/api/equipments`      | Listar equipamentos    |
| GET    | `/api/equipments/{id}` | Buscar por ID          |

```bash
# Criar equipamento
curl -X POST http://localhost:8080/api/equipments \
  -H "Content-Type: application/json" \
  -d '{"name": "Impressora HP", "serialNumber": "HP-001", "location": "Sala 101"}'
```

### Ordens de Serviço

| Método | Endpoint                                  | Descrição                 |
|--------|-------------------------------------------|---------------------------|
| POST   | `/api/service-orders`                     | Criar OS                  |
| GET    | `/api/service-orders`                     | Listar OS (filtro ?status=)|
| GET    | `/api/service-orders/{id}`                | Detalhes + histórico      |
| PATCH  | `/api/service-orders/{id}/status`         | Alterar status            |
| POST   | `/api/service-orders/{id}/interventions`  | Adicionar intervenção     |

```bash
# Criar OS
curl -X POST http://localhost:8080/api/service-orders \
  -H "Content-Type: application/json" \
  -d '{"equipmentId": 1, "requesterId": 3, "description": "Impressora não liga"}'

# Listar OS abertas
curl http://localhost:8080/api/service-orders?status=OPEN

# Ver detalhes com histórico
curl http://localhost:8080/api/service-orders/1

# Alterar status
curl -X PATCH http://localhost:8080/api/service-orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}'

# Adicionar intervenção
curl -X POST http://localhost:8080/api/service-orders/1/interventions \
  -H "Content-Type: application/json" \
  -d '{"description": "Diagnosticado problema na fonte de alimentação"}'
```

## Tratamento de Erros

| HTTP Status | Cenário                                    |
|-------------|---------------------------------------------|
| 400         | Validação de campos / status inválido       |
| 404         | Entidade não encontrada                     |
| 409         | Transição de status inválida / role duplicada|

Exemplo de resposta de erro:
```json
{
  "timestamp": "2026-04-11T17:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Transição de status inválida: FINISHED → IN_PROGRESS. Transições permitidas: []"
}
```

## Dados Iniciais (Seed)

A aplicação vem pré-carregada com:
- 2 Roles: TECNICO, SOLICITANTE
- 2 Técnicos: Carlos Silva, Ana Souza
- 1 Solicitante: João Santos
- 2 Equipamentos: Impressora HP LaserJet, Notebook Dell Latitude

## Limitações (MVP)

- Sem autenticação/autorização (sem login, token, permissões)
- Sem interface front-end
- Sem regras avançadas de agenda/plantão/turnos
- Sem relatórios/indicadores

## Próximos Passos

- Implementar autenticação JWT
- Interface web (React/Angular)
- Filtros avançados e paginação
- Relatórios e dashboard de indicadores
- Notificações por email
- Swagger/OpenAPI para documentação interativa
