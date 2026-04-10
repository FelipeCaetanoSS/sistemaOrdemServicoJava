# Contexto completo e detalhado do projeto

## 1) Visão geral

Este projeto é um Sistema de Ordem de Serviço (OS) para manutenção de equipamentos, focado em controlar o ciclo de manutenção desde a identificação do problema até a finalização. O sistema centraliza:

- Cadastro e consulta de equipamentos
- Abertura e gerenciamento de ordens de serviço
- Atribuição de técnicos
- Controle de status da OS
- Registro de histórico e intervenções (rastreamento do que foi feito, quando e por quem)

A aplicação será implementada como backend + API REST em Spring Boot, com persistência em H2. O objetivo principal é entregar um MVP funcional executável em curto prazo (2 dias), com documentação explicando as funcionalidades implementadas.

## 2) Problema que o sistema resolve

Em ambientes com muitos equipamentos (TI, indústria, laboratório, manutenção predial), é comum haver:

- Falta de rastreabilidade sobre consertos anteriores
- Dificuldade em saber quem está responsável por cada chamado
- Dificuldade em medir carga de trabalho dos técnicos
- Mudanças de status sem histórico claro

O sistema resolve isso fornecendo uma estrutura padrão: equipamento → OS → intervenções/histórico, com controle de responsáveis e evolução do atendimento.

## 3) Objetivo do MVP (o que precisa estar pronto)

Entregar uma API que permita:

- Gerenciar equipamentos (cadastrar, listar, ver detalhes)
- Gerenciar papéis (roles) e usuários (cadastrar e persistir)
- Criar ordens de serviço vinculadas a um equipamento e a um solicitante
- Atribuir um técnico disponível automaticamente (regra simples)
- Atualizar status da OS ao longo do atendimento
- Registrar histórico e intervenções para auditoria do processo

Sem obrigatoriedade de implementar front-end; se sobrar tempo, pode ser feito depois.

## 4) Escopo funcional detalhado (requisitos)

### 4.1 Equipamentos

- Cadastro de equipamento com informações básicas (ex.: nome, patrimônio/serial, local, ativo)
- Listagem de equipamentos
- Visualização de detalhes de um equipamento (incluindo campos principais)

### 4.2 Papéis (Roles) e Usuários

- Cadastro de papéis (ex.: TECNICO, SOLICITANTE, opcionalmente ADMIN)
- Cadastro de usuários com:
  - nome
  - email (identificador)
  - ativo (boolean)
  - vínculo com papel (role)
- Listagem e visualização de usuários

Observação importante: não haverá autenticação/login. Usuários existem para vincular autoria/atribuição e permitir a regra de técnico disponível.

### 4.3 Ordens de Serviço (OS)

Criação de OS contendo:

- equipamento
- solicitante (usuário)
- descrição do problema
- status inicial
- técnico atribuído automaticamente (se houver disponível)

- Listagem de OS (idealmente com filtros simples por status, opcional)
- Visualização de detalhes da OS (incluindo equipamento, solicitante, técnico, status e histórico)
- Alteração de status (ex.: ABERTA → EM_ANDAMENTO → FINALIZADA; e cancelamento)

### 4.4 Histórico e intervenções

O sistema deve registrar automaticamente eventos importantes no histórico:

- criação da OS
- atribuição (ou ausência) de técnico
- mudança de status

Deve permitir adicionar intervenções (comentários técnicos/ações executadas), que também viram registros de histórico

## 5) Regras de negócio (assumidas para o MVP)

### 5.1 Status da OS

Status mínimos sugeridos:

- ABERTA
- EM_ANDAMENTO
- FINALIZADA
- CANCELADA

Transições recomendadas (simples e explicáveis):

- ABERTA → EM_ANDAMENTO
- EM_ANDAMENTO → FINALIZADA
- ABERTA → CANCELADA
- EM_ANDAMENTO → CANCELADA (opcional, mas útil)

O sistema deve impedir transições inválidas (ex.: FINALIZADA → EM_ANDAMENTO).

### 5.2 Regra de “técnico disponível”

Como não existe agenda nem escala, a regra será simples e objetiva:

- Técnico elegível: usuário com role TECNICO e ativo=true
- “Disponibilidade” aproximada = menor carga de OS abertas: selecionar o técnico com menor número de OS com status ABERTA ou EM_ANDAMENTO

Se não houver técnico elegível:

- a OS pode ser criada sem técnico atribuído
- registrar histórico informando “Sem técnico disponível no momento”

Essa regra é suficiente para o MVP e fácil de justificar na documentação.

## 6) Persistência / Banco

- Persistência obrigatória via H2
- Preferência por H2 em modo arquivo (mantém dados mesmo reiniciando a aplicação), para demonstrar persistência real no MVP
- ORM: Spring Data JPA / Hibernate
- ddl-auto=update para acelerar desenvolvimento do MVP

## 7) Arquitetura e organização do código (meta do projeto)

A aplicação deve seguir uma estrutura simples por camadas, seguindo **Clean Architecture** e **princípios SOLID**:

- Controller (API/HTTP): endpoints, validações de entrada, retorno padronizado
- Service (negócio): regras (atribuição técnico, transição status, histórico)
- Repository (dados): acesso ao banco via JPA
- Entities/Enums: modelo persistido
- DTOs: objetos de request/response (evitar expor entidade diretamente)
- Tratamento de erro: exceções + handler global simples (404, 400)

## 8) Casos de uso (fluxos principais)

### Fluxo A — Preparação do sistema

- Cadastrar roles (TECNICO, SOLICITANTE)
- Cadastrar usuários:
  - técnicos (role=TECNICO)
  - solicitantes (role=SOLICITANTE)
- Cadastrar equipamentos

### Fluxo B — Abertura de OS

Usuário cria OS informando:

- equipamento
- solicitante
- descrição do problema

Sistema define status inicial (ABERTA)  
Sistema tenta atribuir técnico automaticamente  
Sistema cria histórico:

- “OS criada”
- “Técnico atribuído X” ou “Sem técnico disponível”

### Fluxo C — Atendimento e finalização

Técnico/operador adiciona intervenções:

- diagnóstico
- ações executadas
- peças substituídas (opcional como texto)

Mudança de status:

- ABERTA → EM_ANDAMENTO
- EM_ANDAMENTO → FINALIZADA

Cada mudança gera registro no histórico

## 9) Entregáveis obrigatórios

- Aplicação Spring Boot executável rodando localmente
- Banco H2 configurado e funcional
- API REST com endpoints mínimos do escopo
- Documentação de desenvolvimento (README) explicando:
  - visão geral
  - requisitos atendidos
  - como executar
  - modelagem de dados e relacionamentos
  - regras de negócio (status, técnico disponível, histórico)
  - endpoints e exemplos de requests/responses
  - limitações e próximos passos

## 10) Limitações aceitas (para caber em 2 dias)

- Sem autenticação/autorização real (sem login, token, permissões)
- Sem interface front-end (opcional se sobrar tempo)
- Sem regras avançadas de agenda/plantão/turnos
- Sem relatórios/indicadores (opcional futuro)

## 11) Critérios de aceitação (como saber que “passou”)

O projeto é considerado entregue se:

- Consigo cadastrar e listar equipamentos
- Consigo cadastrar roles e usuários
- Consigo criar uma OS vinculada a um equipamento e solicitante
- A OS tenta atribuir técnico automaticamente conforme regra definida
- Consigo listar OS e ver detalhes (incluindo histórico/intervenções)
- Consigo alterar status e isso gera histórico
- Dados persistem no H2 (idealmente em arquivo) e app roda sem depender de ferramentas externas
