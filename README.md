# Academia API — Sistema Poliglota para Rede de Academias

API REST que gerencia alunos, planos, instrutores, treinos, avaliações físicas e
controle de acesso por token, usando **persistência poliglota**: cada tipo de dado
fica no banco mais adequado a ele.

| Banco | Papel no sistema | O que armazena |
|-------|------------------|----------------|
| **H2** (relacional / JPA) | Dados transacionais e relacionamentos | Planos, Alunos, Instrutores, Treinos, Aluno↔Treino |
| **MongoDB** (documentos) | Dados flexíveis e semiestruturados | Avaliações físicas |
| **Redis** (chave-valor com TTL) | Dados temporários | Tokens de acesso à catraca (expiram em 5 min) |

---

## 1. Stack

- Java 21
- Spring Boot 3.3.5 (Web, Data JPA, Data MongoDB, Data Redis, Actuator, Validation)
- Maven
- springdoc-openapi 2.6.0 (Swagger UI)
- Lombok
- Docker / Docker Compose

---

## 2. Arquitetura em camadas

```
Controller  ->  Service  ->  Repository  ->  Entity/Document  (Banco)
   (REST)      (regras)     (acesso a dados)
```

- **Controller**: recebe a requisição HTTP, valida o corpo (`@Valid`) e delega.
- **Service**: concentra a regra de negócio (ex.: não permitir e-mail duplicado).
- **Repository**: acesso a dados (JPA para H2, MongoRepository para MongoDB).
- **DTOs**: objetos de entrada/saída, para não expor as entidades diretamente.

### Estrutura de pacotes

```
com.academia
├── config/        DataLoader (carga inicial)
├── controller/    AlunoController, TreinoController, AvaliacaoFisicaController, AcessoController
├── dto/           DTOs de request/response
├── document/      AvaliacaoFisica (MongoDB)
├── entity/        Plano, Aluno, Instrutor, Treino, AlunoTreino (H2)
├── enums/         StatusConclusao
├── repository/    JpaRepository + MongoRepository
└── service/       AlunoService, TreinoService, AvaliacaoFisicaService, AcessoService
```

---

## 3. Pré-requisitos

- **Com Docker** (recomendado): apenas Docker + Docker Compose instalados.
- **Sem Docker**: Java 21, Maven 3.9+, e um MongoDB em `localhost:27017` e um Redis em `localhost:6379` rodando.

> O **H2 é em memória** e roda dentro da própria aplicação — não precisa instalar nem subir container.

---

## 4. Como executar

### Opção A — Docker (sobe tudo de uma vez)

Sobe a aplicação + MongoDB + Redis:

```bash
docker compose up --build
```

- Segundo plano: `docker compose up --build -d`
- Derrubar: `docker compose down` (use `-v` para também apagar os dados do Mongo)

### Opção B — Local (sem Docker)

Tenha o MongoDB e o Redis rodando (ex.: `docker run -d -p 27017:27017 mongo` e
`docker run -d -p 6379:6379 redis`) e então:

```bash
mvn spring-boot:run
```

A aplicação sobe em **http://localhost:8080**.

### Painéis úteis

| Recurso | URL |
|---------|-----|
| **Swagger UI** (documentação interativa) | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Console H2 | http://localhost:8080/h2-console |
| Health (Actuator) | http://localhost:8080/actuator/health |

**Console H2** — para inspecionar/inserir dados relacionais:
- JDBC URL: `jdbc:h2:mem:academiadb`
- Usuário: `sa` — Senha: *(em branco)*

---

## 5. Dados carregados na inicialização

Um `CommandLineRunner` (`DataLoader`) insere automaticamente, somente quando o banco
está vazio (Exercício 7):

**Planos**
| id | nomePlano | valor |
|----|-----------|-------|
| 1 | Basico | 79.90 |
| 2 | Premium | 149.90 |

**Instrutores**
| id | nome | cref |
|----|------|------|
| 1 | Joao Silva | CREF-001-SP |
| 2 | Maria Souza | CREF-002-SP |

> Os ids são gerados pelo banco. Como o H2 é em memória, esses dados são recriados
> a cada reinício da aplicação.

---

## 6. Endpoints da API

Base: `http://localhost:8080`. Corpo e resposta em JSON.

### 6.1 Cadastrar Aluno — `POST /api/alunos` (Exercício 8)

Cria um aluno e o vincula a um plano existente. O e-mail precisa ser único.

Request:
```json
{
  "nome": "Carlos",
  "email": "carlos@ex.com",
  "dataNascimento": "1995-03-10",
  "ativo": true,
  "planoId": 1
}
```
```bash
curl -X POST http://localhost:8080/api/alunos \
  -H "Content-Type: application/json" \
  -d '{"nome":"Carlos","email":"carlos@ex.com","dataNascimento":"1995-03-10","ativo":true,"planoId":1}'
```
Resposta `201 Created`:
```json
{
  "id": 1,
  "nome": "Carlos",
  "email": "carlos@ex.com",
  "dataNascimento": "1995-03-10",
  "ativo": true,
  "plano": { "id": 1, "nomePlano": "Basico", "valor": 79.90 }
}
```
Erros possíveis: `400` (campos inválidos), `404` (plano não encontrado), `409` (e-mail já cadastrado).

### 6.2 Cadastrar Treino — `POST /api/treinos` (Exercício 8)

Cria um treino vinculado a um instrutor existente.

Request:
```json
{
  "nomeTreino": "Hipertrofia A",
  "focoPrincipal": "Peito",
  "instrutorId": 1
}
```
```bash
curl -X POST http://localhost:8080/api/treinos \
  -H "Content-Type: application/json" \
  -d '{"nomeTreino":"Hipertrofia A","focoPrincipal":"Peito","instrutorId":1}'
```
Resposta `201 Created` com o treino criado e o instrutor associado.
Erro: `404` se o `instrutorId` não existir.

### 6.3 Listar Alunos ativos — `GET /api/alunos/ativos` (Exercício 8)

Retorna apenas os alunos com `ativo = true` (consulta derivada `findByAtivoTrue`).

```bash
curl http://localhost:8080/api/alunos/ativos
```
Resposta `200 OK`: lista de alunos ativos.

### 6.4 Ranking de Alunos — `GET /api/alunos/ranking` (Exercício 9)

Consulta avançada (JPQL) que retorna o nome do aluno e a **quantidade de treinos
concluídos**, ordenado do maior para o menor.

```bash
curl http://localhost:8080/api/alunos/ranking
```
Resposta `200 OK`:
```json
[
  { "nomeAluno": "Carlos", "treinosConcluidos": 3 },
  { "nomeAluno": "Ana",    "treinosConcluidos": 1 }
]
```

> **Importante:** o ranking conta registros da tabela `aluno_treino` com
> `statusConclusao = CONCLUIDO`. O enunciado não pediu um endpoint para registrar
> conclusões, então, por padrão, **o ranking vem vazio** até existirem esses
> registros. Veja como populá-los na seção 7.

### 6.5 Cadastrar Avaliação Física — `POST /api/avaliacoes` (Exercícios 10 e 11)

Grava um documento no **MongoDB** referenciando o `alunoId` do banco relacional.

Request:
```json
{
  "alunoId": 1,
  "peso": 80.5,
  "altura": 1.78,
  "percentualGordura": 15.2,
  "anotacoesMedicas": "Sem restricoes"
}
```
```bash
curl -X POST http://localhost:8080/api/avaliacoes \
  -H "Content-Type: application/json" \
  -d '{"alunoId":1,"peso":80.5,"altura":1.78,"percentualGordura":15.2,"anotacoesMedicas":"Sem restricoes"}'
```
Resposta `201 Created` com o documento criado (o `id` é um ObjectId do MongoDB, em formato string).

### 6.6 Buscar avaliações de um aluno — `GET /api/avaliacoes/aluno/{alunoId}` (Exercício 11)

```bash
curl http://localhost:8080/api/avaliacoes/aluno/1
```
Resposta `200 OK`: lista de avaliações daquele aluno no MongoDB.

### 6.7 Gerar token de acesso — `POST /api/acessos/gerar/{alunoId}` (Exercício 12)

Gera um token UUID, associa ao aluno e grava no **Redis com expiração de 5 minutos**.

```bash
curl -X POST http://localhost:8080/api/acessos/gerar/1
```
Resposta `200 OK`:
```json
{ "token": "3f9c1e2a-..." }
```

### 6.8 Validar token de acesso — `GET /api/acessos/validar/{token}` (Exercício 12)

Verifica se o token ainda existe no Redis (ou seja, não expirou).

```bash
curl http://localhost:8080/api/acessos/validar/3f9c1e2a-...
```
Resposta `200 OK`:
```json
{ "valido": true }
```
Após 5 minutos (ou para um token inexistente), retorna `{ "valido": false }`.

---

## 7. Fluxo completo de uso (passo a passo)

Roteiro recomendado para exercitar todas as camadas e bancos:

1. **Suba a aplicação** (`docker compose up --build`). Planos e instrutores já são
   criados automaticamente.
2. **Cadastre um aluno** (`POST /api/alunos`) usando `planoId: 1`. Guarde o `id` retornado (ex.: `1`).
3. **Cadastre um treino** (`POST /api/treinos`) com `instrutorId: 1`. Guarde o `id` (ex.: `1`).
4. **Liste os ativos** (`GET /api/alunos/ativos`) e confira que o aluno aparece.
5. **Crie uma avaliação física** (`POST /api/avaliacoes`) com o `alunoId` do passo 2 — isso grava no **MongoDB**.
6. **Consulte as avaliações** (`GET /api/avaliacoes/aluno/1`).
7. **Gere um token** (`POST /api/acessos/gerar/1`) e **valide-o** (`GET /api/acessos/validar/{token}`) — isso usa o **Redis**. Espere 5 min e valide de novo para ver o token expirar.
8. **Veja o ranking** (`GET /api/alunos/ranking`) — para ter resultado, popular `aluno_treino` antes (abaixo).

### Como popular o ranking (tabela `aluno_treino`)

Como não há endpoint para registrar conclusão de treino, insira registros direto pelo
**Console H2** (`http://localhost:8080/h2-console`), após já ter pelo menos um aluno e
um treino cadastrados:

```sql
INSERT INTO aluno_treino (aluno_id, treino_id, data_inicio, status_conclusao)
VALUES (1, 1, CURRENT_DATE, 'CONCLUIDO');

INSERT INTO aluno_treino (aluno_id, treino_id, data_inicio, status_conclusao)
VALUES (1, 1, CURRENT_DATE, 'CONCLUIDO');
```

Depois chame `GET /api/alunos/ranking` e o aluno aparecerá com a contagem de concluídos.

> Os valores válidos para `status_conclusao` são `PENDENTE`, `EM_ANDAMENTO` e `CONCLUIDO`.
> Só os `CONCLUIDO` contam no ranking.

---

## 8. Códigos de status usados

| Código | Quando ocorre |
|--------|---------------|
| 200 OK | Consultas e validações bem-sucedidas |
| 201 Created | Cadastro de aluno, treino ou avaliação |
| 400 Bad Request | Corpo inválido (validação do DTO falhou) |
| 404 Not Found | Plano ou instrutor referenciado não existe |
| 409 Conflict | E-mail de aluno já cadastrado |

---

## 9. Variáveis de ambiente (Docker)

A aplicação lê os hosts dos bancos por variáveis de ambiente (relaxed binding do Spring),
o que permite o mesmo código rodar local e no Compose:

| Variável | Local (padrão) | No Docker Compose |
|----------|----------------|-------------------|
| `SPRING_DATA_MONGODB_HOST` | localhost | mongo |
| `SPRING_DATA_REDIS_HOST` | localhost | redis |

---
