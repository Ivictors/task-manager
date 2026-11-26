# Task Manager - Gerenciador de Hábitos

API REST para gerenciamento de hábitos pessoais, construída com **Quarkus** seguindo uma arquitetura em camadas (Resource → Service → Repository → Entity) com autenticação JPA e validação robusta.

## Stack Tecnológica

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Quarkus 3.17.7 |
| REST | quarkus-rest-jackson |
| Persistência | Hibernate ORM + Panache |
| Banco de Dados | PostgreSQL 16 |
| Segurança | quarkus-security-jpa (Basic Auth) |
| Validação | Hibernate Validator + Bean Validation |
| Testes | JUnit 5 + REST Assured |
| Containerização | Docker Compose |
| Build | Maven |

## Arquitetura

```
┌──────────────────────────────────────────────────────────┐
│                    Task Manager API                       │
├──────────────────────────────────────────────────────────┤
│                   Resources (REST)                       │
│  ├── HabitResource   →  /api/habits                     │
│  └── LogResource     →  /api/habits/{id}/logs           │
│                         /api/logs/{id}                   │
├──────────────────────────────────────────────────────────┤
│                     Services                             │
│  ├── HabitService   →  CRUD, soft-delete, filtros       │
│  └── LogService     →  toggle, date-range               │
├──────────────────────────────────────────────────────────┤
│                  Repositories (JPA)                      │
│  ├── HabitRepository                                     │
│  ├── LogRepository                                       │
│  └── UserRepository                                      │
├──────────────────────────────────────────────────────────┤
│                   Entities (JPA)                         │
│  ├── Habit     →  nome, descrição, frequência, soft-delete│
│  ├── HabitLog  →  registro de conclusão por data        │
│  └── User      →  autenticação (security-jpa)           │
└──────────────────────────────────────────────────────────┘
```

## Decisões Técnicas

| Decisão | Implementação | Motivo |
|---|---|---|
| Padrão Repository | Interface + `EntityManager` | Mais explícito que Panache Active Record para aprendizado |
| Injeção | Construtor (CDI) | Melhor que field injection — testável e explícito |
| DTOs | Records imutáveis | Concisos, sem boilerplate |
| Views JSON | `@JsonView(Public)` / `@JsonView(Detailed)` | Controla quais campos expor em listagem vs detalhe |
| Soft-delete | `Habit.active = false` | Preserva histórico de logs |
| Toggle | PATCH `/api/habits/{id}/toggle` | Cria ou remove log do dia atual (alterna) |
| Autenticação | Basic Auth via JPA (`@UserDefinition`) | Simples para API REST, sem dependência externa |
| Testes | PostgreSQL via Docker Compose | Testcontainers incompatível com Docker Desktop 29 |

## Funcionalidades

### Hábitos
- ✅ Criar hábito (autenticado)
- ✅ Listar hábitos (público) com filtro por frequência
- ✅ Buscar hábito por ID (público)
- ✅ Atualizar hábito (autenticado)
- ✅ Excluir hábito (soft-delete, autenticado)

### Logs de Conclusão
- ✅ Registrar conclusão de hábito por data (autenticado)
- ✅ Listar logs de um hábito com filtro por período
- ✅ Alternar (toggle) conclusão do dia — cria ou remove
- ✅ Excluir log (autenticado)

### Infraestrutura
- ✅ Tratamento global de exceções (404, 400, 500)
- ✅ Logging automático de todas as requisições
- ✅ CORS habilitado para consumo de frontend
- ✅ Seed data via `import.sql`

## Endpoints

| Método | Endpoint | Descrição | Autorização |
|---|---|---|---|
| `GET` | `/api/habits` | Listar hábitos (com filtro `?frequency=DIARIO`) | Público |
| `GET` | `/api/habits/{id}` | Buscar hábito por ID | Público |
| `POST` | `/api/habits` | Criar novo hábito | `user` |
| `PUT` | `/api/habits/{id}` | Atualizar hábito | `user` |
| `DELETE` | `/api/habits/{id}` | Excluir hábito (soft-delete) | `user` |
| `GET` | `/api/habits/{id}/logs` | Listar logs (com `?startDate=` e `?endDate=`) | Público |
| `POST` | `/api/habits/{id}/logs` | Registrar conclusão | `user` |
| `PATCH` | `/api/habits/{id}/toggle` | Alternar conclusão do dia | `user` |
| `DELETE` | `/api/logs/{id}` | Excluir log | `user` |

## Pré-requisitos

- Java 21+
- Maven 3.9+
- Docker e Docker Compose
- PostgreSQL 16 (via Docker)

## Configuração

### 1. Clone o repositório

```bash
git clone https://github.com/Ivictors/task-manager.git
cd task-manager
```

### 2. Configure as variáveis de ambiente

```bash
cp .env.example .env
```

Edite o `.env` com suas credenciais:

```env
POSTGRES_USER=seu_usuario
POSTGRES_PASSWORD=sua_senha
POSTGRES_DB=taskmanager
DATASOURCE_URL=jdbc:postgresql://localhost:5432/taskmanager
```

### 3. Configure o seed data (opcional)

```bash
cp src/main/resources/import.sql.example src/main/resources/import.sql
```

Edite o `import.sql` se desejar alterar as senhas dos usuários padrão.

### 4. Inicie o banco de dados

```bash
docker compose up -d
```

### 5. Execute a aplicação

```bash
mvn quarkus:dev
```

A aplicação estará disponível em: `http://localhost:8080/api/habits`

## Variáveis de Ambiente

| Variável | Descrição |
|---|---|
| `POSTGRES_USER` | Usuário do PostgreSQL |
| `POSTGRES_PASSWORD` | Senha do PostgreSQL |
| `POSTGRES_DB` | Nome do banco de dados |
| `DATASOURCE_URL` | URL JDBC de conexão |
| `TEST_DB_USERNAME` | Usuário para testes (padrão: `test`) |
| `TEST_DB_PASSWORD` | Senha para testes (padrão: `test`) |

## Execução

```bash
# Desenvolvimento (dev mode com hot reload)
docker compose up -d
mvn quarkus:dev

# Testes
docker compose up -d
mvn test

# Parar banco
docker compose down
```

## Testes

```bash
docker compose up -d
mvn test
```

| Classe | Quantidade | Cobertura |
|---|---|---|
| `HabitResourceTest` | 10 testes | CRUD, filtros, autenticação, validação |
| `LogResourceTest` | 9 testes | Logs, toggle, filtro por data, autenticação |

## Estrutura do Projeto

```
task-manager/
├── pom.xml
├── .env.example
├── src/main/java/com/taskmanager/
│   ├── entity/          Habit, HabitLog, User, Frequency
│   ├── repository/      HabitRepository, LogRepository, UserRepository
│   ├── dto/             CreateHabitRequest, UpdateHabitRequest, CreateLogRequest
│   │   └── response/   HabitResponse, LogResponse, ErrorResponse
│   ├── mapper/          HabitMapper, LogMapper
│   ├── service/         HabitService, LogService
│   ├── resource/        HabitResource, LogResource
│   └── exception/       ResourceNotFoundException, GlobalExceptionMapper
├── src/main/resources/
│   ├── application.properties
│   └── import.sql.example
└── src/test/
    ├── resources/       application.properties (perfil test)
    └── java/com/taskmanager/
        ├── HabitResourceTest.java
        └── LogResourceTest.java
```

## Padrão de documentação e configuração

Este repositório existe para praticar o desenvolvimento de uma aplicação de gerenciamento de tarefas. O README acima apresenta o escopo, a arquitetura e as tecnologias específicas do projeto; esta seção padroniza o ponto de entrada para quem deseja reproduzi-lo localmente.

### Clonar e configurar

~~~powershell
git clone https://github.com/Ivictors/task-manager.git
cd task-manager
~~~

Consulte os pré-requisitos e comandos de execução descritos neste README antes de iniciar. Use variáveis de ambiente, arquivos locais ignorados pelo Git e serviços de desenvolvimento para credenciais; não substitua placeholders por segredos no README e não versione chaves, tokens ou senhas.
