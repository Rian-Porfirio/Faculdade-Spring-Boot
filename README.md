# Hospital API

API REST para gerenciamento hospitalar, desenvolvida em **Java 21** com **Spring Boot 3.3.4**, **PostgreSQL** e **Docker**. O sistema gerencia pacientes, médicos, consultas e internações. Não há frontend — a entrega é exclusivamente o backend.

---

## Índice

1. [Visão geral do que foi desenvolvido](#1-visão-geral-do-que-foi-desenvolvido)
2. [Tecnologias utilizadas](#2-tecnologias-utilizadas)
3. [Arquitetura e responsabilidade de cada camada](#3-arquitetura-e-responsabilidade-de-cada-camada)
4. [Modelo de dados e relacionamentos](#4-modelo-de-dados-e-relacionamentos)
5. [Pré-requisitos](#5-pré-requisitos)
6. [Como executar o projeto](#6-como-executar-o-projeto)
7. [Carga inicial de dados](#7-carga-inicial-de-dados)
8. [Endpoints da API com exemplos](#8-endpoints-da-api-com-exemplos)
9. [Tratamento de erros](#9-tratamento-de-erros)
10. [Como rodar os testes](#10-como-rodar-os-testes)
11. [Decisões de projeto e originalidade](#11-decisões-de-projeto-e-originalidade)
12. [Estrutura de pastas](#12-estrutura-de-pastas)
13. [Solução de problemas comuns](#13-solução-de-problemas-comuns)

---

## 1. Visão geral do que foi desenvolvido

O projeto implementa de ponta a ponta um backend de gestão hospitalar:

- Cadastro, busca, listagem e remoção de **pacientes**, com validação de CPF (incluindo o cálculo real dos dígitos verificadores, não apenas o formato).
- Cadastro e listagem de **médicos**, com CRM único.
- Cadastro de **consultas**, vinculando um paciente e um médico já existentes.
- Entidade de **internações**, com seu relacionamento com paciente mapeado via JPA (não foi pedido endpoint dedicado para internação, apenas a modelagem).
- Um **ranking de médicos por número de consultas realizadas**, ordenado do maior para o menor.
- Carga automática de dados iniciais (2 médicos e 2 pacientes) ao subir a aplicação, sem duplicar registros em reinicializações.
- Tratamento de exceções centralizado, devolvendo respostas HTTP padronizadas e claras.
- Testes unitários (Mockito) cobrindo as regras de negócio dos serviços.
- Testes de integração (MockMvc + Testcontainers) validando o comportamento real da API com um banco PostgreSQL de verdade.
- Containerização completa via Docker e Docker Compose, subindo banco + aplicação com um único comando.

---

## 2. Tecnologias utilizadas

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.3.4 |
| Build | Maven |
| Persistência | Spring Data JPA + Hibernate |
| Banco de dados | PostgreSQL 16 |
| Validação | Bean Validation (Jakarta Validation) |
| Observabilidade | Spring Boot Actuator |
| Testes unitários | JUnit 5 + Mockito |
| Testes de integração | Spring Boot Test + MockMvc + Testcontainers |
| Containerização | Docker + Docker Compose |

Não foram utilizados Lombok, MapStruct, Swagger, Spring Security ou H2 — conforme exigido.

---

## 3. Arquitetura e responsabilidade de cada camada

O projeto segue uma separação clássica em camadas, mas com nomes e organização pensados para o domínio do problema (não é uma estrutura genérica "CRUD copiado"):

### `model/`
Entidades JPA puras (`Paciente`, `Medico`, `Consulta`, `Internacao`). Contêm apenas o mapeamento das tabelas e dos relacionamentos — nenhuma regra de negócio fica aqui.

### `repository/`
Interfaces que estendem `JpaRepository`. Além do CRUD padrão, cada uma expõe **Query Methods** específicos do domínio:
- `PacienteRepository.existsByCpf(String cpf)` — usado para impedir CPF duplicado.
- `MedicoRepository.existsByCrm(String crm)` — usado para impedir CRM duplicado.
- `ConsultaRepository.countByMedicoId(Long medicoId)` — usado para montar o ranking de consultas por médico (Exercício 9).

### `dto/request/`
Objetos de entrada da API (`PacienteRequest`, `MedicoRequest`, `ConsultaRequest`). Concentram as anotações de Bean Validation (`@NotBlank`, `@NotNull`, `@Past`, `@Pattern`, `@Size`), garantindo que dados inválidos nunca cheguem à camada de serviço.

### `dto/response/`
Objetos de saída (`PacienteResponse`, `MedicoResponse`, `ConsultaResponse`, `MedicoRankingResponse`, `ErroResposta`). Cada um é construído a partir da entidade correspondente, evitando expor a entidade JPA diretamente na API (o que evitaria, por exemplo, problemas de serialização em relacionamentos lazy).

### `service/`
Onde vive a regra de negócio. Cada serviço é pequeno e focado em uma única entidade:
- `PacienteService`: cadastra (validando CPF via `ValidadorCpf` e checando duplicidade), busca por id, lista e remove. Usa um método privado (`buscarEntidadePorId`) para centralizar a busca e o lançamento de exceção quando o paciente não existe.
- `MedicoService`: cadastra (checando CRM duplicado), lista e calcula o ranking de consultas, combinando `MedicoRepository` e `ConsultaRepository`.
- `ConsultaService`: valida que o paciente e o médico informados existem antes de criar a consulta.

### `controller/`
Camada HTTP. Apenas recebe a requisição, delega para o serviço e devolve um `ResponseEntity` com o status HTTP correto (`201 Created`, `200 OK`, `204 No Content`, `404 Not Found`, etc). Não existe lógica de negócio aqui.

### `exception/`
- `RegistroNaoEncontradoException`: lançada quando um id buscado não existe (paciente, médico).
- `RegraNegocioException`: lançada quando uma regra de negócio é violada (CPF inválido, CPF duplicado, CRM duplicado).
- `TratadorGlobalDeExcecoes`: um `@RestControllerAdvice` que centraliza a conversão dessas exceções (e também erros de validação de campo) em respostas HTTP padronizadas (`ErroResposta`), em vez de espalhar `try/catch` pelos controllers.

### `util/`
- `ValidadorCpf`: implementa o algoritmo real de validação de CPF (cálculo dos dois dígitos verificadores), e não apenas uma checagem de formato com regex.

### `runner/`
- `CargaInicialRunner`: implementa `CommandLineRunner` e insere os registros iniciais apenas se as tabelas estiverem vazias, evitando duplicação em reinicializações da aplicação.

### Fluxo de uma requisição típica

```
Controller (recebe e valida o JSON com @Valid)
   -> Service (aplica regras de negócio, busca/persiste via Repository)
      -> Repository (acesso ao PostgreSQL via Spring Data JPA)
   <- Service devolve um DTO de resposta
<- Controller devolve ResponseEntity com status HTTP correto
```

Se algo der errado em qualquer etapa, a exceção sobe até o `TratadorGlobalDeExcecoes`, que decide o status HTTP e o corpo da resposta de erro.

---

## 4. Modelo de dados e relacionamentos

| Entidade | Campos | Relacionamentos |
|---|---|---|
| `Paciente` | id, nome, cpf, dataNascimento, telefone | 1\:N com `Consulta`, 1\:N com `Internacao` |
| `Medico` | id, nome, crm, especialidade | 1\:N com `Consulta` |
| `Consulta` | id, dataConsulta, observacoes | N:1 com `Paciente`, N:1 com `Medico` |
| `Internacao` | id, dataEntrada, dataAlta, quarto | N:1 com `Paciente` |

As tabelas são criadas/atualizadas automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`), não havendo necessidade de scripts SQL manuais.

---

## 5. Pré-requisitos

- **Docker** e **Docker Compose** instalados (forma recomendada de execução).
- Caso queira rodar localmente sem Docker: **JDK 21** e **Maven 3.9+** instalados, além de um **PostgreSQL** acessível.
- Para rodar os testes de integração (`mvn test`): **Docker em execução na máquina**, pois eles usam Testcontainers para subir um PostgreSQL real e descartável durante os testes.

---

## 6. Como executar o projeto

### Opção 1 — Com Docker Compose (recomendado)

Na raiz do projeto:

```bash
docker compose up --build
```

Esse comando sobe dois containers:
- `hospital-db`: PostgreSQL 16, com banco, usuário e senha já configurados.
- `hospital-api`: a aplicação Spring Boot, que só inicia depois que o banco reporta estar saudável (`healthcheck`).

A API ficará disponível em `http://localhost:8080`.

Para derrubar o ambiente:

```bash
docker compose down
```

Para derrubar e também apagar os dados persistidos do banco:

```bash
docker compose down -v
```

### Opção 2 — Rodando localmente sem Docker

1. Suba um PostgreSQL local (ou use um container avulso):
   ```bash
   docker run --name hospital-db -e POSTGRES_DB=hospital_db -e POSTGRES_USER=hospital_user -e POSTGRES_PASSWORD=hospital_pass -p 5432:5432 -d postgres:16-alpine
   ```
2. Compile e rode a aplicação:
   ```bash
   mvn spring-boot:run
   ```
   As credenciais padrão em `application.yml` (`hospital_user` / `hospital_pass` / banco `hospital_db` / `localhost:5432`) já batem com o container acima. Se preferir outras credenciais, defina as variáveis de ambiente `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` antes de subir a aplicação.

### Verificando se a aplicação subiu corretamente

```bash
curl http://localhost:8080/actuator/health
```

Resposta esperada:

```json
{ "status": "UP" }
```

---

## 7. Carga inicial de dados

Assim que a aplicação inicia, o `CargaInicialRunner` verifica se já existem registros e, caso as tabelas estejam vazias, insere:

**Médicos**
- Carlos Andrade — CRM-SP-100345 — Cardiologia
- Beatriz Lima — CRM-SP-100872 — Ortopedia

**Pacientes**
- João Silva — CPF 529.982.247-25
- Maria Oliveira — CPF 111.444.777-35

Se a aplicação for reiniciada, esses registros **não são duplicados**, pois a verificação (`count() > 0`) impede novas inserções.

---

## 8. Endpoints da API com exemplos

### Pacientes

**Cadastrar paciente**
```bash
curl -X POST http://localhost:8080/api/pacientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Ana Souza",
    "cpf": "98765432100",
    "dataNascimento": "1995-03-20",
    "telefone": "(11) 91234-5678"
  }'
```
Resposta: `201 Created`
```json
{
  "id": 3,
  "nome": "Ana Souza",
  "cpf": "98765432100",
  "dataNascimento": "1995-03-20",
  "telefone": "(11) 91234-5678"
}
```

**Buscar paciente por id**
```bash
curl http://localhost:8080/api/pacientes/3
```

**Listar pacientes**
```bash
curl http://localhost:8080/api/pacientes
```

**Remover paciente**
```bash
curl -X DELETE http://localhost:8080/api/pacientes/3
```
Resposta: `204 No Content`

### Médicos

**Cadastrar médico**
```bash
curl -X POST http://localhost:8080/api/medicos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Rafael Mendes",
    "crm": "CRM-SP-200456",
    "especialidade": "Neurologia"
  }'
```

**Listar médicos**
```bash
curl http://localhost:8080/api/medicos
```

**Ranking de médicos por número de consultas**
```bash
curl http://localhost:8080/api/medicos/ranking-consultas
```
Resposta (ordenada do maior para o menor número de consultas):
```json
[
  { "medicoId": 2, "nome": "Beatriz Lima", "especialidade": "Ortopedia", "totalConsultas": 5 },
  { "medicoId": 1, "nome": "Carlos Andrade", "especialidade": "Cardiologia", "totalConsultas": 2 }
]
```

### Consultas

**Cadastrar consulta**
```bash
curl -X POST http://localhost:8080/api/consultas \
  -H "Content-Type: application/json" \
  -d '{
    "pacienteId": 1,
    "medicoId": 1,
    "dataConsulta": "2026-07-10T14:30:00",
    "observacoes": "Retorno de rotina"
  }'
```
Resposta: `201 Created`
```json
{
  "id": 1,
  "dataConsulta": "2026-07-10T14:30:00",
  "observacoes": "Retorno de rotina",
  "nomePaciente": "João Silva",
  "nomeMedico": "Carlos Andrade"
}
```

---

## 9. Tratamento de erros

Todas as respostas de erro seguem o mesmo formato, produzido pelo `TratadorGlobalDeExcecoes`:

```json
{
  "momento": "2026-06-30T10:15:30",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Paciente não encontrado com o id 99",
  "campos": null
}
```

| Situação | Status HTTP |
|---|---|
| Recurso não encontrado (paciente/médico inexistente) | 404 |
| Regra de negócio violada (CPF inválido, CPF duplicado, CRM duplicado) | 400 |
| Campos inválidos no corpo da requisição (Bean Validation) | 400, com o campo `campos` preenchido informando qual campo falhou e por quê |
| Erro inesperado não tratado | 500 |

Exemplo de erro de validação de campo:
```json
{
  "momento": "2026-06-30T10:16:00",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Existem campos inválidos na requisição",
  "campos": {
    "cpf": "O CPF deve conter exatamente 11 dígitos numéricos",
    "nome": "O nome é obrigatório"
  }
}
```

---

## 10. Como rodar os testes

### Testes unitários (Mockito)

Não dependem de banco de dados nem de Docker — os repositórios são totalmente simulados (mockados).

```bash
mvn test -Dtest=PacienteServiceTest,MedicoServiceTest
```

Cobrem:
- Cadastro de paciente com sucesso.
- Cadastro de paciente com CPF inválido.
- Cadastro de paciente com CPF duplicado.
- Busca de paciente por id (sucesso e quando não existe).
- Remoção de paciente (sucesso e quando não existe).
- Cadastro de médico com sucesso e com CRM duplicado.
- Cálculo do ranking de consultas por médico.

### Testes de integração (MockMvc + Testcontainers)

Sobem um PostgreSQL real e descartável em container para validar o comportamento ponta a ponta da API (HTTP, JSON e persistência).

**Pré-requisito: o Docker precisa estar em execução na máquina**, pois o Testcontainers cria o container do banco automaticamente.

```bash
mvn test -Dtest=PacienteControllerIntegrationTest
```

Cobrem:
- Cadastro de paciente via HTTP e verificação de que o registro foi persistido no banco.
- Busca do paciente cadastrado.
- Listagem de pacientes.
- Exclusão de paciente e verificação de que foi removido do banco.

### Rodando toda a suíte de testes

```bash
mvn test
```

> Observação: como os testes de integração dependem de Docker, rodar `mvn test` sem o Docker ativo fará esses testes falharem ao tentar subir o container do PostgreSQL. Os testes unitários, por outro lado, rodam normalmente em qualquer ambiente.

---

## 11. Decisões de projeto e originalidade

Algumas escolhas feitas deliberadamente para fugir de uma estrutura "genérica" de CRUD:

- **Validação de CPF real**, não apenas formato: a classe `ValidadorCpf` implementa o cálculo dos dígitos verificadores, então um CPF com 11 dígitos mas matematicamente inválido (ex.: `00000000000` ou `12345678900`) é rejeitado mesmo passando na validação de formato.
- **Ranking de médicos sem JPQL complexa**: em vez de escrever uma consulta `GROUP BY` manual, optei por um Query Method simples (`countByMedicoId`) combinado com ordenação em memória no `MedicoService`. Isso mantém o repositório simples e deixa a regra de ordenação explícita e legível na camada de serviço.
- **DTOs como construtores que recebem a entidade**: `PacienteResponse`, `MedicoResponse` e `ConsultaResponse` são construídos a partir da entidade (`new PacienteResponse(paciente)`), evitando expor a entidade JPA diretamente e evitando bibliotecas de mapeamento automático como o MapStruct (que foi proibido nesta entrega).
- **Tratamento de exceções com duas categorias de domínio** (`RegistroNaoEncontradoException` e `RegraNegocioException`), em vez de uma única exceção genérica — isso deixa explícito, ao ler o código do serviço, se um erro é "não encontrei o recurso" (404) ou "a operação fere uma regra de negócio" (400).
- **Testes de integração com Testcontainers em vez de H2**: como o uso de H2 foi proibido, os testes de integração rodam contra um PostgreSQL real (efêmero, criado e destruído a cada execução), o que aproxima o ambiente de teste do ambiente de produção.

---

## 12. Estrutura de pastas

```text
hospital-api/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── README.md
└── src/
    ├── main/
    │   ├── java/hospital/
    │   │   ├── HospitalApplication.java
    │   │   ├── controller/
    │   │   │   ├── PacienteController.java
    │   │   │   ├── MedicoController.java
    │   │   │   └── ConsultaController.java
    │   │   ├── service/
    │   │   │   ├── PacienteService.java
    │   │   │   ├── MedicoService.java
    │   │   │   └── ConsultaService.java
    │   │   ├── repository/
    │   │   │   ├── PacienteRepository.java
    │   │   │   ├── MedicoRepository.java
    │   │   │   ├── ConsultaRepository.java
    │   │   │   └── InternacaoRepository.java
    │   │   ├── model/
    │   │   │   ├── Paciente.java
    │   │   │   ├── Medico.java
    │   │   │   ├── Consulta.java
    │   │   │   └── Internacao.java
    │   │   ├── dto/
    │   │   │   ├── request/
    │   │   │   │   ├── PacienteRequest.java
    │   │   │   │   ├── MedicoRequest.java
    │   │   │   │   └── ConsultaRequest.java
    │   │   │   └── response/
    │   │   │       ├── PacienteResponse.java
    │   │   │       ├── MedicoResponse.java
    │   │   │       ├── ConsultaResponse.java
    │   │   │       ├── MedicoRankingResponse.java
    │   │   │       └── ErroResposta.java
    │   │   ├── exception/
    │   │   │   ├── RegistroNaoEncontradoException.java
    │   │   │   ├── RegraNegocioException.java
    │   │   │   └── TratadorGlobalDeExcecoes.java
    │   │   ├── util/
    │   │   │   └── ValidadorCpf.java
    │   │   └── runner/
    │   │       └── CargaInicialRunner.java
    │   └── resources/
    │       └── application.yml
    └── test/
        └── java/hospital/
            ├── service/
            │   ├── PacienteServiceTest.java
            │   └── MedicoServiceTest.java
            └── integration/
                ├── IntegrationTestBase.java
                └── PacienteControllerIntegrationTest.java
```

---

## 13. Solução de problemas comuns

**`docker compose up --build` falha ao subir o banco**
Verifique se a porta `5432` já não está em uso por outro PostgreSQL na sua máquina. Se estiver, pare o serviço local ou altere o mapeamento de porta no `docker-compose.yml`.

**A aplicação sobe mas `/actuator/health` retorna erro de conexão com o banco**
Aguarde alguns segundos — o `healthcheck` do `docker-compose.yml` já garante que a API só inicia depois do banco estar pronto, mas a criação das tabelas pelo Hibernate pode levar alguns instantes na primeira subida.

**Os testes de integração falham com erro relacionado a Docker**
O Testcontainers precisa que o Docker esteja em execução na máquina onde os testes rodam. Confirme com `docker ps` que o Docker está ativo antes de rodar `mvn test`.

**Erro `já existe um paciente cadastrado com este CPF` ao tentar recriar a carga inicial**
Isso é esperado: o `CargaInicialRunner` só insere os registros iniciais quando as tabelas estão vazias. Se quiser recomeçar do zero, use `docker compose down -v` para apagar o volume do banco antes de subir novamente.
