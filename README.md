# 📦 Armazém Simples

Sistema de cadastro de clientes com **API REST** (Spring Boot + MariaDB) e interface web (Angular + Tailwind CSS).

## 🛠️ Tecnologias

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Data JPA, Bean Validation |
| Banco de dados | MariaDB |
| Documentação da API | Swagger UI (springdoc-openapi 3.x) |
| Frontend | Angular 22, TypeScript, Tailwind CSS v4 |
| Testes | Swagger/cURL (funcionais), JUnit 5 / Mockito (backend), Vitest (frontend) |

## ✅ Pré-requisitos

- JDK 21
- Maven (ou o `./mvnw` incluso no projeto)
- Node.js e npm
- MariaDB com o banco `armazem` criado

## 🚀 Como executar

### Backend (porta 8080)
Configure a conexão com o banco em `backend/src/main/resources/application.properties` (URL, usuário e senha) e execute:

```bash
cd backend
./mvnw spring-boot:run
```

### Frontend (porta 4200)
```bash
cd frontend
npm install
npm start
```

Acesse: http://localhost:4200

### Executando testes automatizados
```bash
# Backend
cd backend
./mvnw test

# Frontend (Vitest)
cd frontend
npm test
```

## 📚 Documentação da API

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **Contrato OpenAPI:** [docs/openapi.json](docs/openapi.json)

| Método | Rota | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/clientes` | Cadastra um cliente | 201 | 400 |
| GET | `/clientes` | Lista todos os clientes | 200 | – |
| GET | `/clientes/{id}` | Busca um cliente pelo ID | 200 | 404 |
| PUT | `/clientes/{id}` | Atualiza um cliente | 200 | 400, 404 |
| DELETE | `/clientes/{id}` | Remove um cliente | 204 | 404 |

### Modelo de dados

| Campo | Tipo | Observação |
|---|---|---|
| `id_cliente` | número (`long`) | Gerado automaticamente pelo banco |
| `nome` | texto (`string`) | Obrigatório, não pode ficar em branco (`@NotBlank`) |

---

### Exemplos de requisições

#### `POST /clientes` — cadastrar
```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome": "Ana Costa"}'
```
**Resposta `201 Created`:**
```json
{
  "id_cliente": 6,
  "nome": "Ana Costa"
}
```

#### `GET /clientes` — listar
```bash
curl http://localhost:8080/clientes
```
**Resposta `200 OK`:**
```json
[
  { "id_cliente": 1, "nome": "João Fernando" },
  { "id_cliente": 2, "nome": "João da Cruz" },
  { "id_cliente": 5, "nome": "Maria Silva" }
]
```

#### `GET /clientes/{id}` — buscar por ID
```bash
curl http://localhost:8080/clientes/1
```
**Resposta `200 OK`:**
```json
{
  "id_cliente": 1,
  "nome": "João Fernando"
}
```

#### `PUT /clientes/{id}` — atualizar
```bash
curl -X PUT http://localhost:8080/clientes/6 \
  -H "Content-Type: application/json" \
  -d '{"nome": "Ana Costa Oliveira"}'
```
**Resposta `200 OK`:**
```json
{
  "id_cliente": 6,
  "nome": "Ana Costa Oliveira"
}
```

#### `DELETE /clientes/{id}` — excluir
```bash
curl -X DELETE http://localhost:8080/clientes/6
```
**Resposta `204 No Content`** (sem corpo).

---

### ⚠️ Padrão de erros

#### `400 Bad Request` — nome em branco ou ausente (`POST` e `PUT`)
```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome": ""}'
```
```json
{
  "erros": {
    "nome": "O nome do cliente é obrigatório"
  },
  "timestamp": "2026-12-02T15:41:34.673152349",
  "status": 400
}
```

#### `404 Not Found` — ID inexistente (`GET`, `PUT` e `DELETE`)
```bash
curl http://localhost:8080/clientes/9999
```
```json
{
  "mensagem": "Cliente com ID 9999 não encontrado!",
  "timestamp": "2026-12-02T15:41:34.647829520",
  "status": 404
}
```

---

## 🧪 Testes e Qualidade

### ✅ Testes funcionais executados (12/12 aprovados)

Testes realizados manualmente contra a API em execução. Os cenários de erro validaram o tratamento de exceções sem alterar registros existentes no banco, e o `GET` após o `DELETE` confirmou a remoção efetiva do registro.

| # | Cenário testado | Método / Rota | Status | Resultado observado |
|---|---|---|---|---|
| 1 | Cadastrar cliente com nome válido | `POST /clientes` | `201` | Cliente criado e retornado com `id_cliente` |
| 2 | Listar todos os clientes | `GET /clientes` | `200` | Lista de clientes cadastrados retornada |
| 3 | Buscar cliente existente (`/1` e `/5`) | `GET /clientes/{id}` | `200` | `{"id_cliente":1,"nome":"João Fernando"}` |
| 4 | Atualizar cliente com nome válido | `PUT /clientes/{id}` | `200` | Registro atualizado com sucesso |
| 5 | Excluir cliente existente (`/6`) | `DELETE /clientes/{id}` | `204` | Registro removido sem corpo na resposta |
| 6 | Buscar cliente já excluído (`/6`) | `GET /clientes/6` | `404` | `"Cliente com ID 6 não encontrado!"` |
| 7 | Buscar ID inexistente | `GET /clientes/9999` | `404` | `"Cliente com ID 9999 não encontrado!"` |
| 8 | Cadastrar com nome vazio (`{"nome": ""}`) | `POST /clientes` | `400` | `{"erros":{"nome":"O nome do cliente é obrigatório"}}` |
| 9 | Cadastrar com corpo vazio (`{}`) | `POST /clientes` | `400` | `{"erros":{"nome":"O nome do cliente é obrigatório"}}` |
| 10 | Atualizar ID inexistente | `PUT /clientes/9999` | `404` | `"Cliente com ID 9999 não encontrado!"` |
| 11 | Atualizar cliente existente (`/5`) com nome vazio | `PUT /clientes/5` | `400` | `"O nome do cliente é obrigatório"` |
| 12 | Excluir ID inexistente | `DELETE /clientes/9999` | `404` | `"Cliente com ID 9999 não encontrado!"` |

### 🔍 Testes de validação e borda (Checklist)

Cenários mapeados para validação complementar de robustez e tratamento de exceções:

| # | Cenário | Comportamento esperado | Status |
|---|---|---|---|
| 1 | Nome apenas com espaços (`"   "`) | `400` (coberto por `@NotBlank`) | ⏳ Pendente |
| 2 | Nome muito longo (300 caracteres) | `400` (verificar se retorna `500` caso a coluna seja `VARCHAR(255)`) | ⏳ Pendente |
| 3 | ID não numérico (`/clientes/abc`) | `400` (validar tratamento de erro de tipo no handler global) | ⏳ Pendente |
| 4 | ID negativo ou `0` (`/clientes/0`, `/clientes/-1`) | `404` | ⏳ Pendente |
| 5 | Corpo com JSON malformado | `400` | ⏳ Pendente |
| 6 | Corpo com campo extra (`{"nome":"A","x":1}`) | `201` (campo desconhecido ignorado) | ⏳ Pendente |
| 7 | Acentos e emojis (`"José 😀"`) | `201` (conferir persistência e retorno UTF-8/utf8mb4) | ⏳ Pendente |
| 8 | Nomes duplicados | `201` (sem restrição de unicidade) | ⏳ Pendente |

### 🧭 Plano de evolução de testes automatizados

- **Backend (Java):**
  - **Camada Web (`@WebMvcTest` + `MockMvc`):** automatizar os 12 cenários funcionais cobrindo `ClienteController` e `GlobaleExceptionHandler` sem depender do banco.
  - **Unitários (`JUnit 5` + `Mockito`):** testar `ClienteService` isoladamente com repositório simulado.
  - **Repositório (`@DataJpaTest`):** validar consultas JPA com banco em memória (H2) ou Testcontainers.
  - **Integração (`@SpringBootTest`):** fluxo completo da camada HTTP até o banco.
- **Frontend (Angular):**
  - **Serviços (`Vitest` + `HttpTestingController`):** validar rotas e métodos HTTP do `ClienteService`.
  - **Componentes (`Vitest` + `TestBed`):** cobrir busca, edição, exibição de erros e ações de botões (atualmente apenas `app.spec.ts` implementado).
  - **Ponta a ponta / E2E (`Playwright` ou `Cypress`):** simular o fluxo real do usuário no navegador.
- **Qualidade complementar (evolução futura):**
  - Carga e desempenho (k6, JMeter ou Gatling), segurança (OWASP ZAP), validação de contrato OpenAPI (Schemathesis) e acessibilidade no frontend (Lighthouse / axe).

### 📌 Pontos de atenção e melhorias mapeadas

- **Documentação OpenAPI (`openapi.json`):** os schemas das respostas `400` e `404` atualmente referenciam o modelo `Cliente`; adicionar anotações `@Schema` para refletir o JSON real de erro.
- **Nomenclatura de teste no backend:** renomear `backend/src/test/java/com/armazen/backend/FrontendApplicationTests.java` para `BackendApplicationTests.java`.
- **Segurança:** revisar configuração de CORS e garantir que credenciais reais do banco não sejam versionadas no repositório.

## 📁 Estrutura de pastas

```text
armazem_simples
├── backend/    API Spring Boot (controller, service, repository, dto, model)
├── frontend/   Aplicação Angular + Tailwind CSS
└── docs/       Documentação (PDF, OpenAPI)
```

## 👤 Autor

**Luiz Henrique Fernandes** — [GitHub](https://github.com/luizhenriquefernandes)
