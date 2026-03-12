# 🐳 Microsserviços com Docker — Java + Spring Boot

> Projeto educacional inspirado no desafio **"Docker: Utilização prática no cenário de Microsserviços"** da [Digital Innovation One](https://www.dio.me/).
> Repositório de referência: [toshiro-shibakita](https://github.com/digitalinnovationone/docker-activity)

---

## 📋 Índice

- [Descrição](#-descrição)
- [Arquitetura](#-arquitetura)
- [Tecnologias](#-tecnologias)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Pré-requisitos](#-pré-requisitos)
- [Como Executar](#-como-executar)
- [Endpoints e Testes](#-endpoints-e-testes)
- [Comunicação entre Microsserviços](#-comunicação-entre-microsserviços)
- [Comandos Docker Úteis](#-comandos-docker-úteis)
- [Melhorias Futuras](#-melhorias-futuras)

---

## 📖 Descrição

Este projeto demonstra na prática como construir uma aplicação com **arquitetura de microsserviços** utilizando **Docker** e **Docker Compose**.

Cada serviço é uma aplicação **Java + Spring Boot** independente, com seu próprio ciclo de vida, empacotada em um container Docker. Os serviços se comunicam via **HTTP REST** dentro de uma rede Docker privada, e um **Nginx** atua como API Gateway único para o mundo externo.

---

## 🏗️ Arquitetura

```
                        ┌──────────────────────────────────────────────┐
                        │              Docker Network                   │
                        │            (microservices-net)                │
                        │                                              │
  Cliente ──── :80 ───▶ │  ┌─────────────┐                            │
                        │  │    Nginx     │                            │
                        │  │  API Gateway │                            │
                        │  └──────┬───────┘                            │
                        │         │                                    │
                        │   ┌─────┼──────┬──────────────┐             │
                        │   ▼     ▼      ▼              │             │
                        │  :5001 :5002  :5003            │             │
                        │  ┌───┐ ┌───┐ ┌───┐            │             │
                        │  │ U │ │ P │ │ O │            │             │
                        │  │ s │ │ r │ │ r │──▶ users   │             │
                        │  │ e │ │ o │ │ d │──▶ products│             │
                        │  │ r │ │ d │ │ e │            │             │
                        │  │ s │ │ u │ │ r │            │             │
                        │  └───┘ │ c │ │ s │            │             │
                        │        │ t │ └───┘            │             │
                        │        └───┘                  │             │
                        │           │                   │             │
                        │           ▼                   │             │
                        │      :5432                    │             │
                        │  ┌────────────┐               │             │
                        │  │ PostgreSQL │               │             │
                        │  │  Database  │               │             │
                        │  └────────────┘               │             │
                        └──────────────────────────────────────────────┘

Serviços:
  U = api-users     (ms-users)     → Gerencia usuários
  P = api-products  (ms-products)  → Gerencia produtos
  O = api-orders    (ms-orders)    → Gerencia pedidos (chama U e P)
```

### Fluxo de criação de pedido

```
Cliente → POST /api/orders/orders
             │
             ▼
        orders-service
             │
             ├──▶ GET users-service/users/{id}     ✅ valida usuário
             │
             ├──▶ GET products-service/products/{id} ✅ valida produto + preço
             │
             └──▶ Salva pedido no PostgreSQL ✅
```

---

## 🛠️ Tecnologias

| Tecnologia | Versão | Uso |
|---|---|---|
| **Java** | 21 (LTS) | Linguagem principal |
| **Spring Boot** | 3.3.2 | Framework web |
| **Spring Data JPA** | 3.3.2 | Persistência |
| **Spring WebFlux** | 3.3.2 | WebClient (comunicação inter-serviços) |
| **PostgreSQL** | 16 | Banco de dados |
| **Nginx** | 1.26 | API Gateway / Reverse Proxy |
| **Docker** | 27+ | Containerização |
| **Docker Compose** | 2.x | Orquestração local |
| **Maven** | 3.9 | Build tool |
| **Lombok** | latest | Redução de boilerplate |

---

## 📁 Estrutura do Projeto

```
microservices-docker-project/
├── docker-compose.yml                    # Orquestração de todos os serviços
├── README.md
│
├── database/
│   └── init/
│       └── 01_init.sql                  # Script inicial do PostgreSQL
│
└── services/
    ├── nginx/
    │   └── nginx.conf                   # Configuração do API Gateway
    │
    ├── api-users/                       # Microsserviço de Usuários
    │   ├── Dockerfile                   # Build multi-stage Java 21
    │   ├── pom.xml                      # Dependências Maven
    │   └── src/main/
    │       ├── java/com/microservices/users/
    │       │   ├── UsersApplication.java
    │       │   ├── model/User.java
    │       │   ├── repository/UserRepository.java
    │       │   ├── service/UserService.java
    │       │   └── controller/UserController.java
    │       └── resources/
    │           ├── application.yml
    │           └── data.sql             # Dados iniciais
    │
    ├── api-products/                    # Microsserviço de Produtos
    │   ├── Dockerfile
    │   ├── pom.xml
    │   └── src/main/
    │       ├── java/com/microservices/products/
    │       │   ├── ProductsApplication.java
    │       │   ├── model/Product.java
    │       │   ├── repository/ProductRepository.java
    │       │   ├── service/ProductService.java
    │       │   └── controller/ProductController.java
    │       └── resources/
    │           ├── application.yml
    │           └── data.sql
    │
    └── api-orders/                      # Microsserviço de Pedidos
        ├── Dockerfile
        ├── pom.xml
        └── src/main/
            ├── java/com/microservices/orders/
            │   ├── OrdersApplication.java
            │   ├── model/{Order,OrderItem}.java
            │   ├── repository/OrderRepository.java
            │   ├── service/OrderService.java
            │   ├── controller/OrderController.java
            │   └── client/
            │       ├── WebClientConfig.java  # Configuração do WebClient
            │       └── ServiceClient.java    # Chamadas HTTP inter-serviços
            └── resources/
                └── application.yml
```

---

## ✅ Pré-requisitos

```bash
# Verificar instalações necessárias
docker --version        # Docker 24+
docker compose version  # Docker Compose 2.x
git --version
```

---

## 🚀 Como Executar

### 1. Clone o repositório

```bash
git clone https://github.com/seu-usuario/microservices-docker-project.git
cd microservices-docker-project
```

### 2. Suba todo o ambiente com UM único comando

```bash
docker compose up --build
```

> ☕ **Aguarde ~3-5 minutos** na primeira execução — o Maven baixa as dependências e compila os JARs dentro dos containers.

### 3. Verificar se tudo está rodando

```bash
docker compose ps
```

Saída esperada:

```
NAME            STATUS          PORTS
ms-database     healthy         0.0.0.0:5432->5432/tcp
ms-users        healthy         0.0.0.0:5001->5001/tcp
ms-products     healthy         0.0.0.0:5002->5002/tcp
ms-orders       healthy         0.0.0.0:5003->5003/tcp
ms-gateway      running         0.0.0.0:80->80/tcp
```

---

## 🔌 Endpoints e Testes

### Via Nginx Gateway (porta 80) — Recomendado

| Serviço | Rota no Gateway | Porta Direta |
|---|---|---|
| Users | `http://localhost/api/users/` | `:5001` |
| Products | `http://localhost/api/products/` | `:5002` |
| Orders | `http://localhost/api/orders/` | `:5003` |
| Health | `/actuator/health` | por serviço |

---

### 👤 Users Service

```bash
# Listar todos os usuários
curl http://localhost/api/users/users

# Buscar usuário por ID
curl http://localhost/api/users/users/1

# Criar novo usuário
curl -X POST http://localhost/api/users/users \
  -H "Content-Type: application/json" \
  -d '{"name":"João Silva","email":"joao@example.com","role":"CUSTOMER"}'

# Atualizar usuário
curl -X PUT http://localhost/api/users/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"João Atualizado"}'

# Deletar usuário
curl -X DELETE http://localhost/api/users/users/1
```

---

### 📦 Products Service

```bash
# Listar todos os produtos
curl http://localhost/api/products/products

# Filtrar por categoria
curl "http://localhost/api/products/products?category=Eletrônicos"

# Buscar produto por ID
curl http://localhost/api/products/products/1

# Criar produto
curl -X POST http://localhost/api/products/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Webcam HD","price":249.90,"stock":50,"category":"Periféricos","sku":"WEBC-006"}'

# Atualizar estoque (PATCH)
curl -X PATCH http://localhost/api/products/products/1/stock \
  -H "Content-Type: application/json" \
  -d '{"quantity":-5}'
```

---

### 🛒 Orders Service (com comunicação entre serviços)

```bash
# Listar todos os pedidos
curl http://localhost/api/orders/orders

# Criar pedido (valida usuário E produtos em tempo real!)
curl -X POST http://localhost/api/orders/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 2,
    "notes": "Entrega expressa",
    "items": [
      {"productId": 1, "quantity": 1},
      {"productId": 2, "quantity": 2}
    ]
  }'

# Pedidos de um usuário específico
curl http://localhost/api/orders/orders/user/2

# Atualizar status do pedido
curl -X PUT http://localhost/api/orders/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status":"PROCESSING"}'
# Status válidos: PENDING, PROCESSING, SHIPPED, COMPLETED, CANCELLED

# Buscar pedido com detalhes
curl http://localhost/api/orders/orders/1
```

---

### ❤️ Health Checks

```bash
# Health de cada serviço via Spring Actuator
curl http://localhost:5001/actuator/health
curl http://localhost:5002/actuator/health
curl http://localhost:5003/actuator/health
```

---

## 🔗 Comunicação entre Microsserviços

O **api-orders** se comunica com os outros dois serviços via **Spring WebFlux WebClient** (HTTP assíncrono não-bloqueante):

```java
// ServiceClient.java — exemplo simplificado
Map<String, Object> user = usersWebClient.get()
    .uri("/users/{id}", userId)
    .retrieve()
    .bodyToMono(Map.class)
    .block();
```

A resolução de nomes (`users-service`, `products-service`) é feita pelo **DNS interno do Docker** — os containers se encontram pelo nome definido no `docker-compose.yml`.

```yaml
# docker-compose.yml
services:
  users-service:      # ← nome DNS interno na rede Docker
  products-service:   # ← nome DNS interno na rede Docker
  orders-service:
    environment:
      USERS_SERVICE_URL: http://users-service:5001
      PRODUCTS_SERVICE_URL: http://products-service:5002
```

---

## 🐳 Comandos Docker Úteis

```bash
# ── Subir o ambiente ─────────────────────────────────────────────────────────
docker compose up --build          # build + start
docker compose up -d               # em background

# ── Logs ─────────────────────────────────────────────────────────────────────
docker compose logs -f             # todos os serviços
docker compose logs -f orders-service  # serviço específico

# ── Status ───────────────────────────────────────────────────────────────────
docker compose ps
docker stats                       # uso de CPU/memória em tempo real

# ── Acessar container ────────────────────────────────────────────────────────
docker exec -it ms-orders sh
docker exec -it ms-database psql -U postgres -d microservices_db

# ── Parar e limpar ────────────────────────────────────────────────────────────
docker compose down                # para containers
docker compose down -v             # para + remove volumes (dados do banco)
docker compose down --rmi all -v   # limpeza total (imagens + volumes)

# ── Rebuild de um serviço específico ─────────────────────────────────────────
docker compose up --build orders-service

# ── Rede Docker ──────────────────────────────────────────────────────────────
docker network inspect microservices-net
```

---

## 🔮 Melhorias Futuras

### ☸️ Kubernetes

```bash
# Cada serviço vira um Deployment + Service no K8s
kubectl apply -f k8s/users-deployment.yaml
kubectl apply -f k8s/products-deployment.yaml
kubectl apply -f k8s/orders-deployment.yaml
# Nginx → Ingress Controller (nginx-ingress ou Traefik)
```

**Benefícios:** auto-scaling horizontal (HPA), self-healing, rolling updates zero-downtime.

### 🔄 CI/CD (GitHub Actions)

```yaml
# .github/workflows/deploy.yml
on: [push]
jobs:
  build:
    steps:
      - uses: actions/checkout@v4
      - name: Build & Push Docker images
        run: |
          docker build -t ${{ secrets.REGISTRY }}/api-users:${{ github.sha }} services/api-users
          docker push ${{ secrets.REGISTRY }}/api-users:${{ github.sha }}
      - name: Deploy to ECS/EKS
        run: aws ecs update-service --cluster prod --service api-users
```

### ☁️ Deploy na AWS

| Recurso AWS | Uso |
|---|---|
| **ECR** | Registry de imagens Docker |
| **ECS Fargate** | Execução serverless de containers |
| **RDS PostgreSQL** | Banco gerenciado multi-AZ |
| **ALB** | Load Balancer (substitui Nginx) |
| **Route 53** | DNS |
| **Secrets Manager** | Variáveis sensíveis (senhas, tokens) |

### 📊 Monitoramento com Prometheus + Grafana

```yaml
# Adicionar ao docker-compose.yml
  prometheus:
    image: prom/prometheus
    volumes:
      - ./monitoring/prometheus.yml:/etc/prometheus/prometheus.yml
    ports:
      - "9090:9090"

  grafana:
    image: grafana/grafana
    ports:
      - "3000:3000"
```

O Spring Boot Actuator já expõe métricas no formato Prometheus em `/actuator/prometheus`.

### 🔐 Outras Melhorias

- **Spring Security + JWT** — autenticação entre serviços
- **Resilience4j** — circuit breaker, retry, rate limiting
- **OpenTelemetry** — rastreamento distribuído (tracing)
- **Kafka / RabbitMQ** — comunicação assíncrona via eventos
- **Spring Cloud Config** — configuração centralizada
- **API Versioning** — `/api/v1/users`, `/api/v2/users`

---

## 👨‍💻 Autor

Projeto desenvolvido como parte do desafio Docker da **Digital Innovation One**.

[![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat&logo=docker&logoColor=white)](https://docker.com)
[![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://openjdk.org)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=flat&logo=postgresql&logoColor=white)](https://postgresql.org)
