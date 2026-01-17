# Audit Trail Starter

A lightweight Spring Boot starter/library that provides a simple, annotation-driven audit trail mechanism. Annotate your service methods with `@Auditable`, and the library will capture method inputs/outputs, status (ATTEMPTED/SUCCESS/FAILED), and any additional context extracted via SpEL expressions. It then persists the resulting audit entity via a repository abstraction (JPA or MongoDB).

This project is intended to be added as a dependency to your Spring Boot application rather than run on its own, though it includes a minimal Spring Boot main class for local testing.


## Features
- `@Auditable` annotation to mark methods for auditing.
- AOP aspect intercepts method calls and logs ATTEMPTED, SUCCESS, and FAILED events.
- Plug-in persistence via Spring Data:
  - JPA: extend `AuditTrailJpaRepository<T, ID>`.
  - MongoDB: extend `AuditTrailMongoRepository<T, ID>`.
- `AuditTrailEntityFactory<T>` functional interface to map execution context into your domain audit entity.
- Auto-configuration that registers the aspect and service when a compatible `AuditTrailRepository` and factory bean are available.


## Requirements
- Java 17+
- Maven 3.9+ (wrapper provided: `./mvnw` / `mvnw.cmd`)
- Spring Boot 3.5.x (project uses 3.5.6 BOM)
- One of:
  - Spring Data JPA (optional dependency is declared in this starter)
  - Spring Data MongoDB (optional dependency is declared in this starter)

Note: Because the JPA and Mongo starters are declared as `optional`, your application should add the appropriate starter and driver dependencies it needs.


## Stack
- Language: Java
- Frameworks/Libraries: Spring Boot, Spring AOP, Spring Data (JPA and/or MongoDB), Lombok
- Package manager/build tool: Apache Maven


## How it works
- Annotate a method with `@Auditable(action = "...", expressions = {"key = #spel"})`.
- The `AuditTrailAspect` intercepts the call:
  - Before call: logs ATTEMPTED
  - After returning: logs SUCCESS
  - After throwing: logs FAILED
- The aspect builds a SpEL evaluation context using method parameter names, the return value (`#result`), and the error (`#error`), then evaluates your `expressions` to collect extra context.
- It asks the `AuditTrailEntityFactory<T>` bean to construct your audit entity instance and passes it to the `AuditTrailService` which saves it via your `AuditTrailRepository`.


## Usage
1. Add dependency on this starter (example Maven coordinates below are placeholders until published):

   TODO: Publish coordinates when available. For now, build and install locally.

   ```xml
   <!-- After running `mvn install` on this project locally -->
   <dependency>
     <groupId>com.enumverse</groupId>
     <artifactId>audit-trail-starter</artifactId>
     <version>0.0.1-SNAPSHOT</version>
   </dependency>
   ```

2. Provide an audit entity class in your app (JPA- or Mongo-annotated) and a repository:
   - For JPA:
     ```java
     public interface MyAuditRepository extends AuditTrailJpaRepository<MyAudit, Long> {}
     ```
   - For Mongo:
     ```java
     public interface MyAuditRepository extends AuditTrailMongoRepository<MyAudit, String> {}
     ```

3. Provide a bean of `AuditTrailEntityFactory<T>` that constructs your audit entity from the aspect context:
   ```java
   @Bean
   public AuditTrailEntityFactory<MyAudit> auditEntityFactory() {
       return (returnValue, methodArgs, methodSignature, extractedValues, status, action) ->
           new MyAudit(/* map fields using the provided data */);
   }
   ```

4. Annotate methods you want to audit:
   ```java
   @Auditable(
       action = "USER_LOGIN",
       expressions = {
           "username = #loginRequest.username",
           "ip = #loginRequest.ip"
       }
   )
   public UserDto login(LoginRequest loginRequest) { /*...*/ }
   ```

5. Ensure the appropriate Spring Data starter and database driver are on your app's classpath and configured (JPA or Mongo).

6. **Important**: Enable repository scanning in your application configuration:
   - For JPA:
     ```java
     @Configuration
     @EnableJpaRepositories(basePackages = "your.application.package.repositories")
     public class YourJpaConfig {
     }
     ```
   - For MongoDB:
     ```java
     @Configuration
     @EnableMongoRepositories(basePackages = "your.application.package.repositories")
     public class YourMongoConfig {
     }
     ```

The starter's auto-configuration (`AuditTrailConfig`) registers:
- `AuditTrailService<T, ID>` — saves audit entities via your repository
- `AuditTrailAspect<T, ID>` — applies the AOP advice to `@Auditable` methods

Beans are only created when a compatible `AuditTrailRepository<T, ID>` and `AuditTrailEntityFactory<T>` are present (`@ConditionalOnBean` ensures proper dependency management).



## Setup and Run (for this repository)
This is a Spring Boot starter library, not a standalone application.

- Build:
  - `./mvnw clean package`
- Install to local Maven repo (for consumer projects to use):
  - `./mvnw clean install`

To use this starter, add it as a dependency to your Spring Boot application and follow the usage instructions above.



## Scripts and Commands
- Maven wrapper:
  - `./mvnw clean package`
  - `./mvnw spring-boot:run`
  - `./mvnw test`
- Packaging plugin: Spring Boot Maven Plugin is configured and produces an executable jar with classifier `exec`.


## Configuration and Environment Variables
Configure your database in the consuming application as usual for Spring Boot.

Examples:
- JPA (PostgreSQL):
  - Environment variables or `application.properties`:
    - `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/mydb`
    - `SPRING_DATASOURCE_USERNAME=...`
    - `SPRING_DATASOURCE_PASSWORD=...`
    - `SPRING_JPA_HIBERNATE_DDL_AUTO=update` (example)
- MongoDB:
  - `SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/mydb`

Starter-specific properties: none defined in this repo. The annotation and factory drive behavior.


## Entry Points and Auto-configuration
This is a Spring Boot starter library with no entry point class.

- Auto-configuration imports:
  - `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` contains:
    - `com.enumverse.audittrailstarter.infrastructure.adapter.config.AuditTrailConfig`
    - `com.enumverse.audittrailstarter.infrastructure.adapter.config.AuditTrailJpaConfig`
    - `com.enumverse.audittrailstarter.infrastructure.adapter.config.AuditTrailMongoConfig`



## Project Structure
- `src/main/java/com/enumverse/audittrailstarter` — base package
  - `application/annotation/Auditable.java` — method-level annotation
  - `application/port/input/AuditTrailEntityFactory.java` — factory interface to build audit entities
  - `domain/service/AuditTrailService.java` — service to persist audit entities
  - `domain/service/aspect/AuditTrailAspect.java` — AOP aspect implementing audit logic
  - `infrastructure/adapter/config/` — configuration classes
    - `AuditTrailConfig.java` — defines `AuditTrailService` and `AuditTrailAspect` beans
    - `AuditTrailJpaConfig.java` — conditional config for JPA (activated when JPA is on classpath)
    - `AuditTrailMongoConfig.java` — conditional config for MongoDB (activated when MongoDB is on classpath)
  - `infrastructure/adapter/output/persistence/repository/` — repository abstractions
    - `AuditTrailRepository.java` — common base
    - `AuditTrailJpaRepository.java` — JPA specialization
    - `AuditTrailMongoRepository.java` — Mongo specialization
- `src/main/resources` — resources
  - `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` — registers auto-config
- `HELP.md` — general Spring Boot/Maven notes


## Tests
No tests are present in this repository. TODO: Add unit tests for `AuditTrailAspect` and integration tests for JPA and Mongo persistence paths.


## Known Limitations / TODOs
- Publishing: TODO add instructions and coordinates once the artifact is published to a Maven repository (GitHub Packages/Maven Central).
- Sample usage: TODO add example audit entity classes for both JPA and Mongo to the README or as a sample module.
- Configuration properties: No custom properties exist; consider adding toggles for enabling/disabling auditing or customizing default behavior.
- Error handling: The aspect passes thrown exceptions via `#error` variable; consider documenting common expression patterns and safe navigation.



## License
No explicit license file is provided in this repository. TODO: Add a LICENSE file and update `pom.xml` license metadata accordingly.
