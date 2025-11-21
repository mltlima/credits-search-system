# Sistema de Consulta de Créditos Fiscais

Este projeto é uma solução Full Stack para consulta de créditos fiscais (NFS-e e Créditos), desenvolvida como desafio técnico. A aplicação é totalmente containerizada com Docker, facilitando a execução em qualquer ambiente sem a necessidade de instalar Java ou Node.js localmente.

## 🚀 Tecnologias Utilizadas

### Backend

- **Java 17** com **Spring Boot 3**
- **Spring Data JPA** para persistência de dados
- **PostgreSQL** como banco de dados relacional
- **Lombok** para redução de boilerplate
- **Maven** para gerenciamento de dependências e build

### Frontend

- **Angular 15+** (Standalone Components)
- **Angular Material** para UI/UX responsiva e profissional
- **SCSS** para estilização avançada
- **Nginx** (via Docker) para servir os arquivos estáticos em produção

### Infraestrutura & DevOps

- **Docker** (Multi-stage build para otimização de imagens)
- **Docker Compose** para orquestração dos microsserviços

---

## 📦 Arquitetura do Projeto

O repositório opera no modelo _monorepo_ organizado da seguinte forma:

- `/backend`: API RESTful Spring Boot.
- `/frontend`: Aplicação SPA Angular.
- `/infra`: Scripts SQL de inicialização do Banco de Dados.
- `docker-compose.yml`: Arquivo mestre de orquestração.

---

## 🛠️ Como Executar o Projeto

### Pré-requisitos

- Ter o **Docker** e o **Docker Compose** instalados e rodando na máquina.

### Passo a Passo

1. **Clone este repositório:**

   ```bash
   git clone https://github.com/SEU-USUARIO/credits-search-system.git
   cd credits-search-system
   ```

2. **Suba os containers (Build + Run):**
   Execute o comando abaixo na raiz do projeto. O parâmetro `--build` garante que as imagens do Java e do Angular sejam construídas do zero.

   ```bash
   docker-compose up --build -d
   ```

   _(O primeiro build pode levar alguns minutos, pois fará o download das dependências do Maven e do NPM)._

3. **Verifique os logs (Opcional):**
   Para garantir que todos os serviços subiram corretamente:

   ```bash
   docker-compose logs -f
   ```

   Aguarde até ver mensagens como `Started ApiCreditosApplication` (Backend) e o log do Nginx (Frontend).

4. **Acesse a Aplicação:**
   Abra o seu navegador e acesse:
   👉 **http://localhost:4200**

### Testes automatizados

- **Backend**: `cd backend && ./mvnw clean test`
- **Frontend**: `cd frontend && npm run test:ci`

---

## 🔌 Endpoints da API

A API Backend estará rodando na porta `8080`, acessível apenas internamente pelo Frontend ou via ferramentas como Postman/Insomnia:

- **POST** `/api/creditos/consulta`
  - _Descrição:_ Executa a consulta validada por DTO (ex.: `{ "numeroNfse": "7891011" }`). Permite evoluir as regras de Bean Validation para futuros filtros.
- **GET** `/api/creditos/{numeroNfse}`
  - _Descrição:_ Endpoint legado para consulta direta por NFS-e.
- **GET** `/api/creditos/credito/{numeroCredito}`
  - _Descrição:_ Retorna detalhes de um crédito específico.
- **GET** `/actuator/health`
  - _Descrição:_ Healthcheck básico para load balancers (responde `{"status":"UP"}` quando a API está saudável).
- **GET** `/actuator/health/readiness` e `/actuator/health/liveness`
  - _Descrição:_ Probes dedicadas para orquestradores (Kubernetes/Docker) definirem readiness/liveness individualmente.

---

## 🧪 Massa de Dados para Teste

O banco de dados é provisionado e populado automaticamente na inicialização com os seguintes dados. Utilize-os para testar a busca no Frontend:

| Tipo de Busca   | Valor para Digitar | Resultado Esperado      |
| --------------- | ------------------ | ----------------------- |
| **Por NFS-e**   | `7891011`          | 2 Registros encontrados |
| **Por NFS-e**   | `1122334`          | 1 Registro encontrado   |
| **Por Crédito** | `123456`           | Crédito de R$ 1.500,75  |
| **Por Crédito** | `654321`           | Crédito de R$ 800,50    |

---

## 🐳 Comandos Úteis do Docker

- **Parar a aplicação:**
  ```bash
  docker-compose stop
  ```
- **Parar e remover containers (limpeza):**
  ```bash
  docker-compose down
  ```
- **Verificar status dos containers:**
  ```bash
  docker ps
  ```

---

## 👤 Autor

Desenvolvido por **Miguel Lima Tavares** como parte do Desafio Técnico.
