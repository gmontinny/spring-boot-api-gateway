# Arquitetura de Microserviços com Spring Cloud Gateway e Service Discovery

## Introdução

Este artigo apresenta uma implementação completa de uma arquitetura de microserviços utilizando **Spring Boot 3.2.0**, **Spring Cloud Gateway** e **Eureka Service Registry**. O projeto demonstra as melhores práticas para construção de sistemas distribuídos escaláveis e resilientes.

## Visão Geral da Arquitetura

A arquitetura é composta por quatro componentes principais:

- **API Gateway**: Ponto de entrada único para todas as requisições
- **Eureka Server**: Service Registry para descoberta de serviços
- **Authuser Service**: Microserviço de autenticação e gerenciamento de usuários
- **Course Service**: Microserviço de gerenciamento de cursos

### Diagrama da Arquitetura

```
Cliente → API Gateway (8080) → Eureka Server (8761)
                ↓
        ┌───────────────┬───────────────┐
        ↓               ↓               ↓
   Authuser (8081)  Course (8082)  Outros Serviços
```

## Componentes do Sistema

### 1. API Gateway (Spring Cloud Gateway)

O API Gateway atua como o ponto de entrada único para todos os clientes, fornecendo:

- **Roteamento inteligente**: Direciona requisições para os serviços apropriados
- **Load balancing**: Distribui carga entre instâncias de serviços
- **Filtros**: Aplicação de políticas transversais (autenticação, logging, rate limiting)

#### Configuração Principal

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          discovery:
            locator:
              enabled: true
              lower-case-service-id: true
          routes:
            - id: authuser
              uri: lb://authuser
              predicates:
                - Path=/auth/**
              filters:
                - StripPrefix=1
            - id: course
              uri: lb://course
              predicates:
                - Path=/course/**
              filters:
                - StripPrefix=1
```

**Características técnicas:**
- **Reativo**: Baseado em WebFlux para alta performance
- **Service Discovery**: Integração automática com Eureka
- **Load Balancer**: Utiliza `lb://` para balanceamento de carga
- **Path Rewriting**: Remove prefixos desnecessários com `StripPrefix`

### 2. Eureka Server (Service Registry)

O Eureka Server fornece capacidades de Service Discovery:

- **Registro automático**: Serviços se registram automaticamente
- **Health checking**: Monitora a saúde dos serviços
- **Dashboard**: Interface web para visualização dos serviços

#### Benefícios do Service Discovery

1. **Desacoplamento**: Serviços não precisam conhecer endereços fixos
2. **Escalabilidade**: Novas instâncias são descobertas automaticamente
3. **Resiliência**: Instâncias com falha são removidas automaticamente
4. **Load balancing**: Distribuição automática de carga

### 3. Authuser Service

Microserviço responsável pelo gerenciamento de usuários e autenticação:

#### Funcionalidades Principais

- **Gestão de usuários**: CRUD completo de usuários
- **Autenticação**: Registro e login de usuários
- **Perfis**: Suporte a diferentes tipos de usuário (STUDENT, INSTRUCTOR, ADMIN)
- **Associação a cursos**: Relacionamento many-to-many com cursos

#### Endpoints Principais

```
GET    /users              - Listar usuários (com paginação e filtros)
GET    /users/{id}         - Obter usuário específico
POST   /auth/signup        - Registrar novo usuário
PUT    /users/{id}         - Atualizar perfil do usuário
PUT    /users/{id}/password - Alterar senha
DELETE /users/{id}         - Excluir usuário
POST   /users/{id}/courses/subscription - Associar usuário a curso
```

#### Tecnologias Utilizadas

- **Spring Data JPA**: Persistência de dados
- **H2 Database**: Banco em memória para desenvolvimento
- **Bean Validation**: Validação de dados
- **Specification Pattern**: Consultas dinâmicas
- **HATEOAS**: Links relacionais nas respostas

### 4. Course Service

Microserviço dedicado ao gerenciamento de cursos:

#### Funcionalidades Principais

- **Gestão de cursos**: CRUD de cursos
- **Módulos e lições**: Estrutura hierárquica de conteúdo
- **Níveis de dificuldade**: BEGINNER, INTERMEDIARY, ADVANCED
- **Status de curso**: INPROGRESS, CONCLUDED

#### Estrutura Hierárquica

```
Course
├── Module 1
│   ├── Lesson 1.1
│   └── Lesson 1.2
└── Module 2
    ├── Lesson 2.1
    └── Lesson 2.2
```

## Configuração e Deployment

### Pré-requisitos

- **Java 21**: JDK mais recente com suporte LTS
- **Maven 3.9+**: Gerenciamento de dependências
- **Docker** (opcional): Para containerização

### Configuração do Ambiente

#### 1. Configuração de Banco de Dados

**Desenvolvimento (H2):**
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:authuserdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
      path: /h2-console
```

**Produção (PostgreSQL):**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/authuser_db
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
```

#### 2. Configuração do Eureka Client

```yaml
eureka:
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://localhost:8761/eureka
```

### Processo de Build e Execução

#### Build do Projeto

```bash
# Build completo
mvn clean package -DskipTests

# Build individual por serviço
cd eureka-server && mvn spring-boot:run &
cd api-gateway && mvn spring-boot:run &
cd authuser && mvn spring-boot:run &
cd course && mvn spring-boot:run &
```

#### Ordem de Inicialização

1. **Eureka Server** (porta 8761)
2. **API Gateway** (porta 8080)
3. **Authuser Service** (porta 8081)
4. **Course Service** (porta 8082)

## Exemplos de Uso da API

#### Registro de Usuário

```bash
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "joao.silva",
    "email": "joao@example.com",
    "password": "123456",
    "fullName": "João Silva",
    "phoneNumber": "+5511999999999",
    "cpf": "12345678901"
  }'
```

#### Listagem de Cursos

```bash
curl -X GET "http://localhost:8080/course/courses?page=0&size=10" \
  -H "Accept: application/json"
```

## Padrões e Boas Práticas Implementadas

### 1. Microservices Patterns

- **API Gateway Pattern**: Ponto de entrada único
- **Service Registry Pattern**: Descoberta automática de serviços
- **Database per Service**: Cada serviço tem seu próprio banco
- **Saga Pattern**: Transações distribuídas (preparado para implementação)

### 2. Spring Boot Best Practices

- **Configuration Properties**: Externalização de configurações
- **Profiles**: Ambientes diferenciados (dev, prod)
- **Actuator**: Monitoramento e métricas
- **Validation**: Validação declarativa com Bean Validation

### 3. Segurança

- **Input Validation**: Validação rigorosa de entrada
- **CORS Configuration**: Configuração adequada de CORS
- **Environment Variables**: Credenciais via variáveis de ambiente

### 4. Observabilidade

- **Structured Logging**: Logs estruturados com Log4j2
- **Health Checks**: Endpoints de saúde para cada serviço
- **Metrics**: Métricas expostas via Actuator

## Monitoramento e Observabilidade

### Health Checks

Cada serviço expõe endpoints de saúde:

```
GET /actuator/health
GET /actuator/info
GET /actuator/metrics
```

### Logging Strategy

- **Centralized Logging**: Logs estruturados para agregação
- **Correlation IDs**: Rastreamento de requisições entre serviços
- **Log Levels**: Configuração por ambiente

### Eureka Dashboard

O dashboard do Eureka (`http://localhost:8761`) fornece:

- Status de todos os serviços registrados
- Informações de saúde em tempo real
- Métricas de registro/desregistro

## Escalabilidade e Performance

### Horizontal Scaling

```bash
# Múltiplas instâncias do mesmo serviço
java -jar authuser.jar --server.port=8081 &
java -jar authuser.jar --server.port=8091 &
java -jar authuser.jar --server.port=8101 &
```

### Load Balancing

O Spring Cloud Gateway automaticamente distribui carga entre instâncias:

```yaml
spring:
  cloud:
    loadbalancer:
      ribbon:
        enabled: false
      cache:
        enabled: true
        ttl: 35s
```

### Caching Strategy

- **Application Level**: Cache de consultas frequentes
- **Database Level**: Otimização de queries
- **Gateway Level**: Cache de respostas estáticas

## Deployment e DevOps

### Docker Configuration

```dockerfile
FROM openjdk:21-jre-slim
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Docker Compose

```yaml
version: '3.8'
services:
  eureka-server:
    build: ./eureka-server
    ports:
      - "8761:8761"
  
  api-gateway:
    build: ./api-gateway
    ports:
      - "8080:8080"
    depends_on:
      - eureka-server
  
  authuser:
    build: ./authuser
    ports:
      - "8081:8081"
    depends_on:
      - eureka-server
```

### CI/CD Pipeline

```yaml
# .github/workflows/ci.yml
name: CI/CD Pipeline
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '21'
      - run: mvn test
  
  build:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - run: mvn package
      - run: docker build -t myapp .
```

## Troubleshooting

### Problemas Comuns

#### 1. Serviço não registra no Eureka

**Sintomas**: Serviço inicia mas não aparece no dashboard

**Soluções**:
- Verificar conectividade com Eureka Server
- Confirmar configuração `eureka.client.service-url.defaultZone`
- Verificar se `spring.application.name` está definido

#### 2. Gateway não roteia requisições

**Sintomas**: 404 Not Found ao acessar via gateway

**Soluções**:
- Verificar configuração de rotas no `application.yml`
- Confirmar se serviços estão registrados no Eureka
- Validar predicates e filtros das rotas

#### 3. Problemas de conectividade entre serviços

**Sintomas**: Timeouts ou connection refused

**Soluções**:
- Verificar firewall e portas
- Confirmar service discovery
- Validar configuração de load balancer

### Logs de Debug

```yaml
logging:
  level:
    org.springframework.cloud.gateway: DEBUG
    com.netflix.eureka: DEBUG
    com.ead: DEBUG
```

## Evolução e Roadmap

### Próximas Implementações

1. **Autenticação JWT**: Implementação de segurança robusta
2. **Circuit Breaker**: Padrão de resiliência com Resilience4j
3. **Distributed Tracing**: Rastreamento com Sleuth/Zipkin
4. **Event Sourcing**: Arquitetura orientada a eventos
5. **CQRS**: Separação de comandos e consultas

### Melhorias de Performance

1. **Redis Cache**: Cache distribuído
2. **Database Optimization**: Índices e otimização de queries
3. **Connection Pooling**: Otimização de conexões de banco
4. **Async Processing**: Processamento assíncrono com RabbitMQ

## Conclusão

Este projeto demonstra uma implementação robusta e escalável de microserviços utilizando o ecossistema Spring. A arquitetura apresentada fornece:

- **Escalabilidade**: Capacidade de crescer horizontalmente
- **Resiliência**: Tolerância a falhas e recuperação automática
- **Manutenibilidade**: Código organizado e bem documentado
- **Observabilidade**: Monitoramento e debugging eficientes

A combinação de Spring Cloud Gateway, Eureka Service Registry e microserviços bem estruturados cria uma base sólida para sistemas distribuídos modernos, preparada para os desafios de produção e crescimento futuro.

### Recursos Adicionais

- [Spring Cloud Gateway Documentation](https://spring.io/projects/spring-cloud-gateway)
- [Netflix Eureka](https://github.com/Netflix/eureka)
- [Spring Boot Best Practices](https://spring.io/guides)
- [Microservices Patterns](https://microservices.io/patterns/)