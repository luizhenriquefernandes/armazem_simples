# 📦 Armazém Simples
Sistema de cadastro de clientes com **API REST** (Spring Boot + MariaDB) e interface web (Angular + Tailwind CSS).
## 🛠️ Tecnologias
|
 Camada 
|
 Tecnologias 
|
|
---
|
---
|
|
 Backend 
|
 Java 21, Spring Boot 4.2, Spring Data JPA, Bean Validation 
|
|
 Banco de dados 
|
 MariaDB 
|
|
 Documentação da API 
|
 Swagger UI (springdoc-openapi 3.x) 
|
|
 Frontend 
|
 Angular 22, TypeScript, Tailwind CSS v4 
|
## ✅ Pré-requisitos
- JDK 21
- Maven (ou o `mvnw` do projeto)
- Node.js e npm
- MariaDB com o banco `armazem` criado
## 🚀 Como executar
### Backend (porta 8080)
Configure o banco em `backend/src/main/resources/application.properties` (URL, usuário e senha) e rode:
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
Acesse http://localhost:4200
## 📚 Documentação da API
- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **Contrato OpenAPI:** [docs/openapi.json](docs/openapi.json)
|
 Método 
|
 Rota 
|
 Descrição 
|
 Sucesso 
|
 Erros 
|
|
---
|
---
|
---
|
---
|
---
|
|
 POST 
|
`/clientes`
|
 Cadastra um cliente 
|
 201 
|
 400 
|
|
 GET 
|
`/clientes`
|
 Lista todos os clientes 
|
 200 
|
 – 
|
|
 GET 
|
`/clientes/{id}`
|
 Busca um cliente pelo id 
|
 200 
|
 404 
|
|
 PUT 
|
`/clientes/{id}`
|
 Atualiza um cliente 
|
 200 
|
 400, 404 
|
|
 DELETE 
|
`/clientes/{id}`
|
 Remove um cliente 
|
 204 
|
 404 
|
### Modelo de dados
|
 Campo 
|
 Tipo 
|
 Observação 
|
|
---
|
---
|
---
|
|
`id_cliente`
|
 número (long) 
|
 Gerado pelo banco 
|
|
`nome`
|
 texto 
|
 Obrigatório, não pode ficar em branco 
|
### POST /clientes — cadastrar
```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome": "Ana Costa"}'
```
Resposta **201 Created**:
```json
{ "id_cliente": 6, "nome": "Ana Costa" }
```
### GET /clientes — listar
```bash
curl http://localhost:8080/clientes
```
Resposta **200 OK**:
```json
[
  { "id_cliente": 1, "nome": "João Fernando" },
  { "id_cliente": 6, "nome": "Ana Costa Oliveira" }
]
```
### GET /clientes/{id} — buscar por id
```bash
curl http://localhost:8080/clientes/6
```
Resposta **200 OK**:
```json
{ "id_cliente": 6, "nome": "Ana Costa Oliveira" }
```
### PUT /clientes/{id} — atualizar
```bash
curl -X PUT http://localhost:8080/clientes/6 \
  -H "Content-Type: application/json" \
  -d '{"nome": "Ana Costa Oliveira"}'
```
Resposta **200 OK**:
```json
{ "id_cliente": 6, "nome": "Ana Costa Oliveira" }
```
### DELETE /clientes/{id} — excluir
```bash
curl -X DELETE http://localhost:8080/clientes/6
```
Resposta **204 No Content** (sem corpo).
### ⚠️ Erros
**400 Bad Request** — nome em branco:
```json
{
  "timestamp": "2026-12-02T15:40:00",
  "status": 400,
  "erros": { "nome": "O nome do cliente é obrigatório" }
}
```
**404 Not Found** — id inexistente:
```json
{
  "timestamp": "2026-12-02T15:40:00",
  "status": 404,
  "mensagem": "Cliente com ID 6 não encontrado!"
}
```
## 📁 Estrutura de pastas
```
armazem_simples
├── backend/    API Spring Boot (controller, service, repository, dto, model)
├── frontend/   Aplicação Angular + Tailwind
└── docs/       Documentação (PDF, OpenAPI)
```
## 👤 Autor
**Luiz Henrique Fernandes** — [GitHub](https://github.com/luizhenriquefernandes)
