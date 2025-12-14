### Visão geral

Este repositório contém um conjunto de serviços Spring que ilustram uma arquitetura com API Gateway e Service Registry (Eureka):
- `api-gateway`: gateway reativo baseado em Spring Cloud Gateway para roteamento e políticas.
- `authuser`: serviço de usuários/autenticação (exemplos de validação e JPA).
- `course`: serviço de cursos (exemplos de especificações JPA e endpoints de domínio).
- `eureka-server`: Service Registry (dashboard em `http://localhost:8761`).

O projeto foi atualizado para:
- Java 21
- Spring Boot 3.5.8
- Spring Cloud 2025.0.0

Está preparado para uso com Jakarta (migração de `javax.*` para `jakarta.*`) e Service Discovery (Eureka).

### Pré-requisitos
- Java 21 (JDK 21)
- Maven 3.9+
- Servidor Eureka em execução (padrão: `http://localhost:8761`)

### Estrutura do projeto
```
spring-boot-api-gateway/
  ├─ api-gateway/
  │  ├─ src/main/java/.../ApiGatewayApplication.java
  │  └─ src/main/resources/application.yml
  ├─ authuser/
  │  ├─ src/main/java/.../AuthuserApplication.java
  │  └─ src/main/resources/application.yml
  ├─ course/
  │  ├─ src/main/java/.../CourseApplication.java
  │  └─ src/main/resources/application.yml
  ├─ eureka-server/
  ├─ api-gateway.pdf
  └─ api-gateway-service-registry.pdf
```

### Configuração (application.yml)

#### API Gateway (porta 8080) – novo prefixo `spring.cloud.gateway.server.webflux.*`
```yaml
server:
  port: 8080

spring:
  application:
    name: api-gateway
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
            - id: course
              uri: lb://course
              predicates:
                - Path=/course/**

eureka:
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://localhost:8761/eureka
```

#### Authuser (porta 8081) – H2 em desenvolvimento
```yaml
server:
  port: 8081

spring:
  application:
    name: authuser
  datasource:
    url: jdbc:h2:mem:authuserdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
    open-in-view: false

ead:
  api:
    url:
      # URL do serviço Course para ambientes de desenvolvimento.
      # Você pode alternar para o gateway usando: http://localhost:8080/course
      course: http://localhost:8082

eureka:
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://localhost:8761/eureka
```

#### Course (porta 8082) – H2 em desenvolvimento
```yaml
server:
  port: 8082

spring:
  application:
    name: course
  datasource:
    url: jdbc:h2:mem:coursedb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
    open-in-view: false

ead:
  api:
    url:
      # URL do serviço Authuser para ambientes de desenvolvimento.
      # Você pode alternar para o gateway usando: http://localhost:8080/auth
      authuser: http://localhost:8081

eureka:
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://localhost:8761/eureka
```

Caso as documentações (`api-gateway.pdf` e `api-gateway-service-registry.pdf`) definam outras portas/nomes/rotas, ajuste os valores acima para refletir exatamente as especificações.

### Build
```
mvn -q -U -DskipTests clean package
```

### Execução
1) Suba o Service Registry (Eureka Server). Por padrão, o README assume `http://localhost:8761`.

2) Inicie os serviços em terminais separados:
```
cd eureka-server && mvn spring-boot:run
```
```
cd api-gateway && mvn spring-boot:run
```
```
cd authuser && mvn spring-boot:run
```
```
cd course && mvn spring-boot:run
```

### Documentação OpenAPI/Swagger

Foram adicionadas dependências do Springdoc para expor a documentação automática dos endpoints dos serviços `authuser` e `course` (compatível com Spring Boot 3.5.8):

- Dependência usada: `org.springdoc:springdoc-openapi-starter-webmvc-ui` (em cada módulo Web MVC)
- Endpoints padrão em desenvolvimento:
  - Authuser: Swagger UI em `http://localhost:8081/swagger-ui/index.html` (ou `http://localhost:8081/swagger-ui`) e especificação JSON em `http://localhost:8081/v3/api-docs`
  - Course: Swagger UI em `http://localhost:8082/swagger-ui/index.html` (ou `http://localhost:8082/swagger-ui`) e especificação JSON em `http://localhost:8082/v3/api-docs`

Anotações adicionadas aos controllers para melhorar a documentação:

- `@Tag` nos controllers para agrupar endpoints por domínio
- `@Operation` nos principais métodos (listar, obter, criar/atualizar/excluir)

Observações:

- O API Gateway é reativo (WebFlux) e não publica documentação agregada no momento. A documentação está disponível diretamente em cada serviço backend.
- Em ambientes onde as portas diferirem das acima, ajuste as URLs de acordo.

3) Verifique o dashboard do Eureka (http://localhost:8761) e confirme os registros:
- `API-GATEWAY`
- `AUTHUSER`
- `COURSE`

### (Opcional) Subir o Eureka Server via Docker Compose
Na raiz do repositório:
```
docker compose up --build -d
```
Depois acesse `http://localhost:8761` para validar o dashboard do Eureka.
Para parar:
```
docker compose down
```

### Exemplos de uso via Gateway
- Encaminhamento para Authuser (ajuste a rota/path conforme suas controllers):
```
GET http://localhost:8080/auth/users
```
- Encaminhamento para Course:
```
GET http://localhost:8080/course/courses
```

Se o projeto definir outros caminhos nos PDFs, substitua pelos endpoints correspondentes.

### Notas de migração
- Atualização para Spring Boot 3.5.8 e Spring Cloud 2025.0.0.
- Migração para Jakarta: `javax.*` → `jakarta.*` em validação e JPA/Criteria.
- Uso de `@EnableDiscoveryClient` nos três serviços para deixar explícito o client discovery.
- Algumas classes ainda podem requerer pequenos ajustes conforme o seu banco/configuração (por exemplo, `@Transactional` de `org.springframework.transaction.annotation.Transactional` e propriedades de datasource em `authuser`/`course`).
- Substituição do starter do Gateway: `org.springframework.cloud:spring-cloud-starter-gateway` → `org.springframework.cloud:spring-cloud-starter-gateway-server-webflux`.
- Renomeação das propriedades do Gateway: `spring.cloud.gateway.*` → `spring.cloud.gateway.server.webflux.*` (veja o exemplo na seção de configuração).
- Observação: Em ambientes de produção é recomendado configurar o cache do Spring Cloud LoadBalancer com Caffeine (`com.github.ben-manes.caffeine:caffeine`).
- Authuser agora usa H2 por padrão em desenvolvimento, com `ead.api.url.course` definido (pode apontar direto para `http://localhost:8082` ou passar pelo Gateway em `http://localhost:8080/course`).
- Course agora usa H2 por padrão em desenvolvimento, com `ead.api.url.authuser` definido (pode apontar direto para `http://localhost:8081` ou passar pelo Gateway em `http://localhost:8080/auth`).

### Troubleshooting
- Serviço não registra no Eureka:
  - Verifique a URL em `eureka.client.service-url.defaultZone`.
  - Confirme `spring.application.name` e a disponibilidade do Eureka Server.
- Erros de compilação envolvendo `javax.*`:
  - Confirme que todos os imports foram migrados para `jakarta.*`.
- Portas em uso:
  - Ajuste `server.port` no `application.yml` de cada serviço.

### Referências
- `api-gateway.pdf`
- `api-gateway-service-registry.pdf`
