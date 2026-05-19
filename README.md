# 🚌 Passagens API — Spring Boot

Projeto desenvolvido como exercício prático de Spring Boot, cobrindo os
**Exercícios 1 ao 16** da atividade.

> API de gerenciamento de passagens de **ônibus**.

---

## 📁 Estrutura de Pastas

```
passagens-api/                          ← Projeto principal (Maven)
└── src/main/java/com/example/passagensapi/
    ├── PassagensApiApplication.java    ← Exercício 1 — ponto de entrada
    ├── controllers/
    │   └── PassagemController.java     ← Exercício 8–14
    ├── services/
    │   └── PassagemService.java        ← Exercício 5–6, 9–15
    ├── mappers/
    │   └── PassagemMapper.java         ← Exercício 7 — MapStruct
    ├── dtos/
    │   ├── PassagemRequestDTO.java     ← Exercício 4
    │   └── PassagemResponseDTO.java    ← Exercício 4
    └── models/
        └── Passagem.java               ← Exercício 3

passagens-api-cli/                      ← Projeto secundário (Gradle / Spring CLI)
```

---

## 🚀 Como executar o projeto principal

### Pré-requisitos
- Java 17+
- Maven 3.8+

```bash
cd passagens-api
./mvnw spring-boot:run
```

A API estará disponível em: **http://localhost:8080**

---

## ⚙️ Exercício 1 — Spring Initializr + Spring Boot CLI

### Via Spring Initializr (web)
Acesse **https://start.spring.io** e configure:
| Campo        | Valor                        |
|--------------|------------------------------|
| Project      | Maven                        |
| Language     | Java                         |
| Spring Boot  | 3.2.x                        |
| Group        | com.example                  |
| Artifact     | passagens-api                |
| Java         | 17                           |
| Dependencies | Spring Web, DevTools, Lombok |

### Via Spring Boot CLI (terminal)
```bash
# Instalar Spring CLI (via SDKMAN)
sdk install springboot

# Gerar projeto Gradle
spring init \
  --dependencies=web,devtools,lombok \
  --build=gradle \
  --java-version=17 \
  --group-id=com.example \
  --artifact-id=passagens-api-cli \
  passagens-api-cli
```

---

## 📦 Resumo dos Exercícios

| # | O que foi feito |
|---|-----------------|
| 1 | Dois projetos: Maven (Spring Initializr) + Gradle (Spring CLI) |
| 2 | Pacotes: `controllers`, `services`, `mappers`, `dtos`, `models` |
| 3 | `Passagem.java` com `@Data`, `@AllArgsConstructor`, `@NoArgsConstructor` |
| 4 | `PassagemRequestDTO` e `PassagemResponseDTO` sem validações |
| 5 | `PassagemService` com `@Service`, lista em memória e `idCounter` |
| 6 | Construtor com 3 passagens pré-cadastradas |
| 7 | `PassagemMapper` com MapStruct — `toEntity()`, `toResponseDTO()` e `updateEntityFromDTO()` |
| 8 | `GET /passagens` retorna lista completa |
| 9 | `POST /passagens` cria passagem e retorna **201 Created** |
| 10 | Validação: assento duplicado lança **400 Bad Request** |
| 11 | `GET /passagens/{id}` — **404** se não encontrado |
| 12 | `PUT /passagens/{id}` atualiza e retorna objeto — **404** se não encontrado |
| 13 | `DELETE /passagens/{id}` remove e retorna **204 No Content** — **404** se não encontrado |
| 14 | `GET /passagens/busca?destino=xxx` filtra por destino |
| 15 | Qualquer operação com ID inexistente lança **404** via `ResponseStatusException` |
| 16 | Testes com Postman/Insomnia (ver seção abaixo) |

---

## 🗺️ PassagemMapper — MapStruct

O pacote `mappers` contém a interface `PassagemMapper`, processada em tempo de
compilação pelo MapStruct, que gera automaticamente a implementação
(`PassagemMapperImpl`) em `target/generated-sources`.

| Método | Direção | Observação |
|--------|---------|------------|
| `toEntity(dto)` | `RequestDTO → Passagem` | Ignora o campo `id` (atribuído pelo Service) |
| `toResponseDTO(passagem)` | `Passagem → ResponseDTO` | Mapeamento direto, mesmos nomes de campo |
| `updateEntityFromDTO(dto, @MappingTarget passagem)` | `RequestDTO → Passagem existente` | Atualiza em-place sem criar novo objeto — usado no `PUT` |

> **Atenção no `pom.xml`:** o Lombok deve ser declarado **antes** do MapStruct
> nos `annotationProcessorPaths`, para que os getters/setters já existam quando
> o MapStruct gerar o código de mapeamento.

---

## 🧪 Exercício 16 — Guia de Testes (Postman / Insomnia)

### Base URL: `http://localhost:8080`

---

### ✅ GET /passagens — Listar todas
```
GET http://localhost:8080/passagens
```
**Resposta esperada:** `200 OK` com array de passagens.

---

### ✅ GET /passagens/{id} — Buscar por ID
```
GET http://localhost:8080/passagens/1
```
**Resposta esperada:** `200 OK` com a passagem de id 1.

```
GET http://localhost:8080/passagens/999
```
**Resposta esperada:** `404 Not Found`.

---

### ✅ POST /passagens — Criar passagem
```
POST http://localhost:8080/passagens
Content-Type: application/json

{
  "passageiro": "Dilera",
  "assento": 45,
  "origem": "São Paulo (Tietê)",
  "destino": "Campinas (Terminal Central)",
  "data": "2025-12-01",
  "status": "CONFIRMADO"
}
```
**Resposta esperada:** `201 Created` com o objeto criado.

**Teste de assento duplicado (assento 12 já existe):**
```json
{
  "passageiro": "Nhegas",
  "assento": 12,
  "origem": "Recife (TIP)",
  "destino": "Natal (Rodoviária Nova)",
  "data": "2025-11-10",
  "status": "PENDENTE"
}
```
**Resposta esperada:** `400 Bad Request`.

---

### ✅ PUT /passagens/{id} — Atualizar passagem
```
PUT http://localhost:8080/passagens/2
Content-Type: application/json

{
  "passageiro": "Lula",
  "assento": 7,
  "origem": "Brasília (Rodoviária do Plano Piloto)",
  "destino": "Fortaleza (Rodoviária Engenheiro João Thomé)",
  "data": "2025-08-05",
  "status": "CONFIRMADO"
}
```
**Resposta esperada:** `200 OK` com objeto atualizado.

---

### ✅ DELETE /passagens/{id} — Remover passagem
```
DELETE http://localhost:8080/passagens/3
```
**Resposta esperada:** `204 No Content`.

```
DELETE http://localhost:8080/passagens/999
```
**Resposta esperada:** `404 Not Found`.

---

### ✅ GET /passagens/busca?destino= — Filtrar por destino
```
GET http://localhost:8080/passagens/busca?destino=Fortaleza
```
**Resposta esperada:** `200 OK` com passagens cujo destino contém "Fortaleza".

```
GET http://localhost:8080/passagens/busca?destino=campinas
```
**Resposta esperada:** `200 OK` com passagens para Campinas (busca case-insensitive).

---

## 📝 Observações Técnicas

- **Armazenamento:** dados ficam em memória (`ArrayList`). Ao reiniciar a aplicação, as 3 passagens iniciais são recarregadas.
- **Datas:** usar formato ISO `yyyy-MM-dd` nas requisições JSON.
- **Assento:** a validação de duplicidade é global (não por viagem), conforme o enunciado.
- **Case-insensitive:** a busca por destino usa `.toLowerCase()` em ambos os lados.