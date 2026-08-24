# Spring Boot Microservices System

A complete microservices architecture built with Spring Boot and Spring Cloud, demonstrating centralized configuration, service discovery, API gateway, resilience, and rate limiting.

The system consists of five independent services:

- **Config Server** – externalized configuration
- **Eureka Server** – service registration and discovery
- **User Service** – user domain REST API
- **Order Service** – order domain REST API with circuit breaker
- **API Gateway** – single entry point, routing, and rate limiting

---

## Table of Contents

* [Project Overview](#project-overview)
* [Features](#features)
* [Technology Stack](#technology-stack)
* [System Architecture](#system-architecture)
* [Request Flow](#request-flow)
* [Project Structure](#project-structure)
* [Services Description](#services-description)
* [Centralized Configuration](#centralized-configuration)
* [Service Discovery](#service-discovery)
* [Resilience and Fault Tolerance](#resilience-and-fault-tolerance)
* [Rate Limiting](#rate-limiting)
* [How to Run](#how-to-run)
* [Testing](#testing)
* [API Endpoints](#api-endpoints)
* [Key Concepts Demonstrated](#key-concepts-demonstrated)
* [Future Improvements](#future-improvements)
* [Author](#author)
* [Repository](#repository)
* [License](#license)
* [Screenshot](#screenshot)

---

# Project Overview

This project is a microservices system built to demonstrate modern Spring Cloud patterns. It uses a native configuration server, Netflix Eureka for service discovery, Spring Cloud Gateway for routing, and Resilience4j for circuit breaking. Each service is a separate Maven module that communicates over HTTP.

The system simulates a simple user and order domain, where the Order Service calls the User Service via WebClient to fetch user details for an order. The API Gateway provides a single entry point for all external requests.

---

# Features

## Centralized Configuration

* All services fetch configuration from the Config Server at startup
* Config Server uses native profile and reads from local `config-repo`
* No external config repository required
* Environment-specific properties are easy to maintain

## Service Discovery

* Eureka Server acts as the registry
* All services register using IP address to avoid DNS resolution issues
* Services discover each other by application name (e.g., USER-SERVICE)

## API Gateway

* Single entry point on port 8080
* Routes `/api/users/**` to User Service
* Routes `/api/orders/**` to Order Service
* Load-balanced routing using Eureka

## Resilience

* Order Service uses Resilience4j Circuit Breaker
* Fallback response when User Service is unavailable
* Circuit breaker prevents cascading failures

## Rate Limiting (Optional)

* API Gateway includes Redis-backed rate limiting
* Currently disabled in configuration
* Can be enabled by starting Redis and uncommenting settings

---

# Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Programming language |
| Spring Boot 3.2.5 | Application framework |
| Spring Cloud 2023.0.1 | Microservices infrastructure |
| Spring Cloud Config Server | Centralized configuration |
| Netflix Eureka | Service discovery |
| Spring Cloud Gateway | API Gateway |
| Resilience4j | Circuit Breaker / fault tolerance |
| Redis | Rate limiting backend (optional) |
| WebClient | Inter-service communication |
| Maven | Build and dependency management |

---

# System Architecture

    Client
      |
      v
    API Gateway (8080)
      |
      +------------+------------+
      |                         |
      v                         v
    User Service (8081)   Order Service (8082)
      ^                         |
      |                         |
      +--------- WebClient -----+
      |
      v
    Eureka Server (8761)  <--- service discovery
      ^
      |
    Config Server (8888)  <--- external config

---

# Request Flow

    Client
      |
      v
    API Gateway (8080)
      |
      | /api/orders/456/user
      v
    Order Service (8082)
      |
      | WebClient -> http://USER-SERVICE/api/users/456
      v
    User Service (8081)
      |
      v
    Response
      |
      v
    API Gateway
      |
      v
    Client

---

# Project Structure

    spring-boot-microservices/
    │
    ├── config-repo/
    │   ├── user-service.yml
    │   ├── order-service.yml
    │   └── api-gateway.yml
    │
    ├── config-server/
    │   ├── pom.xml
    │   └── src/main/java/com/portfolio/config/ConfigServerApplication.java
    │   └── src/main/resources/application.yml
    │
    ├── eureka-server/
    │   ├── pom.xml
    │   └── src/main/java/com/portfolio/eureka/EurekaServerApplication.java
    │   └── src/main/resources/application.yml
    │
    ├── user-service/
    │   ├── pom.xml
    │   └── src/main/java/com/portfolio/user/UserServiceApplication.java
    │   └── src/main/java/com/portfolio/user/controller/UserController.java
    │   └── src/main/resources/bootstrap.yml
    │
    ├── order-service/
    │   ├── pom.xml
    │   └── src/main/java/com/portfolio/order/OrderServiceApplication.java
    │   └── src/main/java/com/portfolio/order/controller/OrderController.java
    │   └── src/main/java/com/portfolio/order/service/OrderService.java
    │   └── src/main/resources/bootstrap.yml
    │
    ├── api-gateway/
    │   ├── pom.xml
    │   └── src/main/java/com/portfolio/gateway/ApiGatewayApplication.java
    │   └── src/main/resources/bootstrap.yml
    │
    ├── pom.xml
    └── README.md

---

# Services Description

## 1. Config Server (config-server)

* Runs on port 8888
* Uses native profile
* Reads YAML configs from `../config-repo`
* Provides configuration to all other services at startup

## 2. Eureka Server (eureka-server)

* Runs on port 8761
* Acts as service registry
* Other services register and discover each other using application names

## 3. User Service (user-service)

* Runs on port 8081
* Exposes `GET /api/users/{id}` returning user details
* Registers with Eureka as USER-SERVICE

## 4. Order Service (order-service)

* Runs on port 8082
* Exposes `GET /api/orders/{userId}/user` returning user details by calling User Service
* Uses WebClient with @LoadBalanced
* Implements Resilience4j Circuit Breaker

## 5. API Gateway (api-gateway)

* Runs on port 8080
* Routes requests using Spring Cloud Gateway
* Optional Redis rate limiting

---

# Centralized Configuration

Each service loads configuration from Config Server using `bootstrap.yml`.

Example (`user-service/bootstrap.yml`):

    spring:
      application:
        name: user-service
      cloud:
        config:
          uri: http://localhost:8888

The Config Server reads from `config-repo` and returns the appropriate YAML based on service name.

---

# Service Discovery

All services register with Eureka using IP address instead of hostname to avoid DNS resolution issues.

Example (`config-repo/user-service.yml`):

    eureka:
      instance:
        prefer-ip-address: true
        ip-address: 127.0.0.1
      client:
        service-url:
          defaultZone: http://localhost:8761/eureka/

---

# Resilience and Fault Tolerance

Order Service uses Resilience4j Circuit Breaker.

When User Service is unavailable:

    FALLBACK: User unavailable for ID 456

When User Service is up:

    User details for ID: 456 (from User Service)

The circuit breaker prevents cascading failures and provides a fallback response.

---

# Rate Limiting (currently disabled)

The API Gateway includes a `RequestRateLimiter` filter using Redis. To enable it:

1. Start Redis on localhost:6379
2. Uncomment the `default-filters` block in `config-repo/api-gateway.yml`
3. Restart API Gateway

Example configuration (commented out):

    default-filters:
      - name: RequestRateLimiter
        args:
          redis-rate-limiter.replenishRate: 10
          redis-rate-limiter.burstCapacity: 20

---

# How to Run

## Prerequisites

* Java 17
* Maven 3.9+
* Redis (optional, for rate limiting)

## Build the project

From root folder:

    mvn clean compile

## Start services in order

### 1. Config Server

    cd config-server
    mvn spring-boot:run

### 2. Eureka Server

    cd eureka-server
    mvn spring-boot:run

### 3. User Service

    cd user-service
    mvn spring-boot:run

### 4. Order Service

    cd order-service
    mvn spring-boot:run

### 5. API Gateway

    cd api-gateway
    mvn spring-boot:run

---

# Testing

## Test normal flow

    curl http://localhost:8080/api/users/123
    curl http://localhost:8080/api/orders/456/user

Expected output:

    User details for ID: 123 (from User Service)
    User details for ID: 456 (from User Service)

## Test Circuit Breaker

1. Stop User Service (Ctrl+C)
2. Call:

    curl http://localhost:8082/api/orders/456/user

3. Expected fallback:

    FALLBACK: User unavailable for ID 456

4. Restart User Service
5. Call again -> normal response

---

# API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/{id}` | Get user details (User Service) |
| GET | `/api/users/health` | Health check (User Service) |
| GET | `/api/orders/{userId}/user` | Get user details for order (Order Service) |
| GET | `/api/orders/health` | Health check (Order Service) |
| GET | `/api/users/{id}` through gateway | Gateway → User Service |
| GET | `/api/orders/{userId}/user` through gateway | Gateway → Order Service |

---

# Key Concepts Demonstrated

* Centralized Configuration
* Service Discovery
* API Gateway
* Circuit Breaker
* Inter-service Communication
* Externalized Rate Limiting (optional)
* Maven Multi-Module Project

---

# Future Improvements

* Add real database persistence (PostgreSQL/MySQL)
* Add Spring Data JPA and repositories
* Implement DTOs and proper error handling
* Add Dockerfiles and Docker Compose
* Add centralized logging and monitoring
* Add security with OAuth2/JWT
* Re-enable and configure Redis rate limiting
* Add unit and integration tests
* Add CI/CD pipeline with GitHub Actions

---

# Author

Luvuyo Mbewu

Software Developer

GitHub: [luvuyombewu-dev](https://github.com/luvuyombewu-dev)

---

# Repository

https://github.com/luvuyombewu-dev/spring-boot-microservices

---

# License

This project is created for educational and portfolio purposes.

---

# Screenshot


<img width="1343" height="564" alt="spring Eureka" src="https://github.com/user-attachments/assets/e17d4598-55fb-41f5-9a9a-28f502aa0f07" />


<img width="1332" height="357" alt="spring Eureka 1" src="https://github.com/user-attachments/assets/7910a3ee-8fa1-47af-9c07-725646440d84" />

<img width="1332" height="100" alt="localhost8080_api_users_123" src="https://github.com/user-attachments/assets/74e26064-c7b0-4bed-b5ae-66b58752b556" />

<img width="1332" height="100" alt="localhost8080_api_orders_456_user" src="https://github.com/user-attachments/assets/bdea370e-9a7a-4311-9147-3da004fad185" />


<img width="1332" height="100" alt="FALLBACK" src="https://github.com/user-attachments/assets/2a4a0bbd-49f5-4212-bf6e-257da54733bd" />
