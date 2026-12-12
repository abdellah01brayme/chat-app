# Spring Boot Learning Notes

> A personal recovery note of the Spring Boot and backend concepts we have discussed together.
>
> **How to use this file:** Read one section at a time. Try to explain each idea in your own words before moving on. The goal is to understand the flow, not memorize annotations.

---

## 1. The big picture: what happens in a Spring Boot application?

A typical request travels through the application like this:

```text
Client (React / browser)
        |
        | HTTP request
        v
Controller
        |
        v
Service
        |
        v
Repository
        |
        v
JPA / Hibernate
        |
        v
JDBC + JDBC Driver
        |
        v
Database (PostgreSQL)
```

The response travels back in the opposite direction:

```text
Database -> Repository -> Service -> Controller -> JSON response -> Client
```

### Responsibility of each layer

| Layer | Responsibility |
|---|---|
| Controller | Receives HTTP requests, reads request data, and returns HTTP responses. |
| Service | Holds application/business logic. |
| Repository | Provides database operations. |
| Entity / Model | Represents data that JPA maps to database tables. |
| Database | Stores the persistent data. |

**Core idea:** Keep each layer focused on one responsibility. A controller should not contain all the business logic or manually write database queries for every operation.

---

## 2. Spring Boot, Spring Framework, and the application startup

### Spring Framework

Spring is a Java framework that provides infrastructure for building applications. Important features include dependency injection, object management, web support, and transaction management.

### Spring Boot

Spring Boot builds on the Spring Framework. It makes starting and configuring a Spring application easier through:

- Auto-configuration.
- Starter dependencies.
- An embedded web server such as Tomcat.
- Convenient application configuration.

Spring Boot does not replace Spring. It helps configure and run a Spring application with less manual setup.

### `@SpringBootApplication`

This is the main annotation normally placed on the application class.

It combines three important annotations:

- `@SpringBootConfiguration`: marks the class as a source of Spring configuration.
- `@EnableAutoConfiguration`: asks Spring Boot to configure components based on the dependencies and configuration it detects.
- `@ComponentScan`: searches for Spring components in the package and its subpackages.

Example:

```java
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

### What happens when the application starts?

At a high level:

1. The Java `main` method runs.
2. `SpringApplication.run(...)` starts the Spring Boot application.
3. Spring creates and configures its application context.
4. Spring discovers and creates the beans it needs.
5. Auto-configuration configures infrastructure based on the classpath and settings.
6. For a web application, the embedded server (commonly Tomcat) starts and accepts requests.

---

## 3. IoC, Dependency Injection, beans, and `ApplicationContext`

These concepts explain how Spring manages objects.

### IoC — Inversion of Control

Without Spring, your code may create and connect every object manually:

```java
UserRepository repository = new UserRepository();
UserService service = new UserService(repository);
```

With Spring, the framework takes responsibility for creating and connecting managed objects.

**Analogy:** Instead of building every tool yourself, you ask a workshop to provide the tools and connect them for you.

### Dependency Injection (DI)

Dependency Injection is how an object receives the other objects it depends on.

For example, a service depends on a repository. Spring can inject that repository into the service.

Constructor injection is a good default:

```java
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

### What is a bean?

A **bean** is an object that is created, configured, and managed by the Spring container.

Common annotations that register classes as beans include:

- `@Component`: general-purpose component.
- `@Service`: service-layer component.
- `@Repository`: persistence-layer component.
- `@Controller`: MVC controller.
- `@RestController`: controller whose methods return response data, commonly JSON.
- `@Configuration`: configuration class.

These annotations have different meanings and roles, even though several of them make a class discoverable as a Spring bean.

### `ApplicationContext`

`ApplicationContext` is an interface representing Spring's application container. It provides access to beans and application configuration and manages the application components.

You can retrieve a bean from it:

```java
ApplicationContext context =
    SpringApplication.run(DemoApplication.class, args);

TestService service = context.getBean(TestService.class);
service.print();
```

In normal application code, prefer injecting dependencies instead of repeatedly calling `getBean()`.

### Bean scopes

A scope determines how Spring creates and shares a bean.

- **Singleton** (default): one bean instance per Spring application context.
- **Prototype**: Spring creates a new instance each time that bean is requested from the container.

Important: singleton does not mean one instance for the entire universe or every application. It means one instance within that particular Spring container.

---

## 4. Configuration and environments

Applications need configuration such as database URLs, credentials, ports, and feature settings.

### `application.properties` and `application.yml`

These files hold application configuration.

Example:

```properties
server.port=8081

spring.datasource.url=jdbc:postgresql://localhost:5432/ft_transcendence
spring.datasource.username=ft_user
spring.datasource.password=${DB_PASSWORD}
```

Do not commit real passwords or secret keys to a public repository. Use environment variables or an appropriate secret-management solution.

### What is `Environment`?

Spring's `Environment` is an interface that gives application code access to configuration properties and active profiles.

For example:

```java
@Component
public class AppInfo {
    private final Environment environment;

    public AppInfo(Environment environment) {
        this.environment = environment;
    }

    public void printPort() {
        System.out.println(environment.getProperty("server.port"));
    }
}
```

The important distinction:

- Spring Boot loads and prepares configuration for the application.
- `Environment` gives code an API to read those properties.
- It is not itself the file loader.

### Profiles

A profile lets you use different configurations or beans for different environments.

Typical profiles:

- `dev`: local development.
- `test`: testing.
- `prod`: production.

Example files:

```text
application.properties
application-dev.properties
application-prod.properties
```

Activate a profile with:

```properties
spring.profiles.active=dev
```

Or through an environment variable / command-line configuration.

You can also conditionally register a bean:

```java
@Service
@Profile("dev")
public class FakePaymentService implements PaymentService {
    // Development implementation
}
```

When the `dev` profile is active, Spring can register this implementation. A production implementation can be registered under another profile.

**Why profiles?** They let you reuse the same application code while changing environment-specific configuration or implementations, instead of scattering `if/else` checks throughout the application.

### `@Value` and `@ConfigurationProperties`

- `@Value` injects an individual property.
- `@ConfigurationProperties` binds a group of related properties to a Java class.

For a group of settings, `@ConfigurationProperties` is generally easier to organize and maintain.

---

## 5. Maven and dependencies

Maven is a build and dependency-management tool for Java projects.

The `pom.xml` describes project information, dependencies, plugins, and build configuration.

Example dependency:

```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <scope>provided</scope>
</dependency>
```

### What does dependency scope mean?

A Maven scope controls where a dependency is available.

Common scopes:

| Scope | Main idea |
|---|---|
| `compile` | Available during compilation and normal runtime; default scope. |
| `provided` | Available for compilation and tests, but expected to be provided by the runtime environment. |
| `runtime` | Not needed to compile your source code, but needed when the application runs. |
| `test` | Available only for compiling and running tests. |

For Lombok, `provided` is commonly used because Lombok is needed during compilation to generate code, but its annotations/tooling are not normally needed by the running application.

### Spring Boot starters

A starter is a convenient dependency that brings in a compatible group of libraries for a feature.

For example, the web starter brings in the dependencies commonly needed for a Spring web application. Spring Boot's dependency management helps select compatible versions.

---

## 6. Lombok

Lombok is a Java library. It is **not part of Spring Boot**.

It uses compile-time annotation processing to generate repetitive Java code, such as getters, setters, and constructors.

Common annotations:

| Annotation | What it generates |
|---|---|
| `@Getter` | Getter methods. |
| `@Setter` | Setter methods. |
| `@NoArgsConstructor` | A constructor with no arguments. |
| `@AllArgsConstructor` | A constructor with all fields as arguments. |
| `@RequiredArgsConstructor` | A constructor for required fields, such as `final` fields. |
| `@ToString` | A `toString()` method. |
| `@EqualsAndHashCode` | `equals()` and `hashCode()` methods. |
| `@Data` | A combination including getters, setters, `toString`, `equals`, and `hashCode`, plus a required-arguments constructor. |

Example:

```java
@Getter
@Setter
@NoArgsConstructor
public class User {
    private Long id;
    private String name;
}
```

**Caution:** `@Data` is convenient, but it is not automatically the best choice for every JPA entity. Generated `toString`, `equals`, and `hashCode` methods can cause problems with entity relationships or lazy-loaded fields. Choose the annotations deliberately.

---

## 7. HTTP and the Spring Web request flow

For a REST API, the client sends an HTTP request to the server.

Common HTTP methods:

| Method | Typical meaning |
|---|---|
| `GET` | Read data. |
| `POST` | Create data or trigger an operation. |
| `PUT` | Replace/update a resource. |
| `PATCH` | Partially update a resource. |
| `DELETE` | Delete a resource. |

A controller maps HTTP requests to Java methods.

Example:

```java
@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping("/{id}")
    public UserDto getUser(@PathVariable Long id) {
        // Delegate to a service
        return null;
    }
}
```

Useful annotations:

- `@RestController`: declares a REST controller.
- `@RequestMapping`: defines a base or method-level route.
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`: map HTTP methods.
- `@PathVariable`: reads a value from the URL path.
- `@RequestParam`: reads a query parameter.
- `@RequestBody`: reads the request body and converts it to a Java object.
- `@RequestPart`: reads a part of a multipart request, useful for files and form data.

### Tomcat and `DispatcherServlet`

For a typical Spring MVC application:

1. The request reaches the embedded Tomcat server.
2. Tomcat passes it to Spring MVC's `DispatcherServlet`.
3. `DispatcherServlet` finds the matching controller method.
4. Spring invokes the method and processes its result.
5. For an object response, Spring commonly uses an HTTP message converter (such as Jackson) to serialize it to JSON.
6. The response is sent back through Tomcat.

The `DispatcherServlet` is the front controller for Spring MVC. It coordinates request handling; it is not the business-logic layer.

---

## 8. JPA, Hibernate, Spring Data JPA, JDBC, and PostgreSQL

This was one of the main topics we studied. Keep the responsibilities separate.

### The relationship

```text
Your application
      |
      v
Spring Data JPA
(repository abstraction and implementation support)
      |
      v
JPA (Jakarta Persistence specification)
      |
      v
Hibernate (one JPA implementation / ORM)
      |
      v
JDBC API + PostgreSQL JDBC Driver
      |
      v
PostgreSQL
```

This is a conceptual view of the responsibilities. Spring Data JPA builds on JPA; Hibernate commonly provides the JPA implementation; Hibernate uses JDBC to communicate with the database.

### ORM — Object-Relational Mapping

Your application works with Java objects. A relational database stores rows and columns.

ORM maps between these two worlds:

```text
Java object <------ mapping ------> Database row
Java class  <------ mapping ------> Database table
Java field  <------ mapping ------> Database column
```

### JPA (Jakarta Persistence)

JPA is a **specification/API**. It defines rules and interfaces for mapping Java objects to relational databases and managing persistence.

JPA itself is not the ORM engine that executes SQL.

### Hibernate

Hibernate is an ORM framework and a common implementation of the JPA specification.

It performs the ORM work: it manages entity persistence and translates persistence operations into SQL when needed.

Hibernate is not a Java compiler. `javac` compiles Java source code.

### Spring Data JPA

Spring Data JPA makes the repository layer easier to write. It provides repository abstractions and creates implementations/proxies for repository interfaces.

### JDBC and the JDBC driver

- **JDBC** is a Java API for database communication.
- A **JDBC driver** is the database-specific implementation that allows Java applications to communicate using that database's protocol.
- PostgreSQL uses the PostgreSQL JDBC driver.

JDBC is not the database and is not the same thing as JPA.

---

## 9. JPA entity mapping

An entity is a Java class whose instances are managed by JPA.

Example:

```java
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;
}
```

### Annotations we discussed

| Annotation | Meaning |
|---|---|
| `@Entity` | Marks the class as a JPA entity. |
| `@Table(name = "users")` | Specifies the database table name. |
| `@Id` | Marks the primary-key field. |
| `@GeneratedValue` | Configures how the primary key is generated. |
| `@Column` | Configures a mapped column. |
| `@OneToOne` | Defines a one-to-one relationship. |
| `@OneToMany` | Defines a one-to-many relationship. |
| `@ManyToOne` | Defines a many-to-one relationship. |
| `@ManyToMany` | Defines a many-to-many relationship. |

### `@GeneratedValue(strategy = GenerationType.IDENTITY)`

This strategy uses a database identity/auto-increment style column to generate the identifier.

The database generates the ID when the row is inserted. The application should not normally assign that ID itself.

### Why use `Long` instead of `long` for an entity ID?

- `long` is a primitive and always has a numeric value.
- `Long` is an object wrapper and can be `null`.
- Before a new entity is persisted, its generated ID can be `null`.

### `@Column(nullable = false)` vs `unique = true`

- `nullable = false` means the column must not contain SQL `NULL`.
- `unique = true` adds a uniqueness constraint so duplicate values are rejected.

For an email, you often want both:

```java
@Column(nullable = false, unique = true)
private String email;
```

Application validation is useful, but the database constraint is still important because it protects the data even if two requests arrive at nearly the same time.

### Relationships

Think about the data model before choosing a relationship.

For example, if one user can create many posts and each post belongs to one user:

- User → `@OneToMany`
- Post → `@ManyToOne`

The foreign key is normally stored on the many-side (`Post`) in this example.

---

## 10. EntityManager, persistence context, entity states, and transactions

These are core JPA concepts that connect Java objects to database operations.

### Persistence context

A persistence context is the set of entity instances that JPA is currently managing.

It also tracks changes to managed entities. This is why changing a managed entity inside a transaction can result in an SQL `UPDATE` without explicitly calling an update method.

### EntityManager

`EntityManager` is a JPA interface used to interact with the persistence context and perform persistence operations.

Common operations include:

- `persist(entity)`: make a new entity managed.
- `find(Entity.class, id)`: find an entity by primary key.
- `remove(entity)`: mark a managed entity for removal.
- `merge(entity)`: copy state into a managed entity and return the managed instance.

Spring Data JPA repositories usually let you perform common operations without directly using `EntityManager` every day.

### Entity lifecycle states

| State | Meaning |
|---|---|
| New / transient | The object is not managed by a persistence context. |
| Managed / persistent | The persistence context tracks the entity. |
| Detached | The entity was once managed, but is no longer attached to that persistence context. |
| Removed | The managed entity is marked for deletion. |

### Transaction

A transaction is a group of database operations treated as one logical unit.

The important ACID ideas:

- **Atomicity:** all operations succeed together or the transaction is rolled back.
- **Consistency:** constraints and rules remain satisfied.
- **Isolation:** concurrent transactions are separated according to the isolation level.
- **Durability:** committed changes persist.

In Spring, `@Transactional` is commonly used on service methods to define a transaction boundary.

```java
@Service
public class UserService {

    @Transactional
    public void updateUser() {
        // Perform related database operations here
    }
}
```

The transaction normally commits if the method completes successfully and rolls back under the configured rollback rules when an applicable exception occurs.

---

## 11. Spring Data JPA repositories and CRUD

CRUD means:

- **Create**
- **Read**
- **Update**
- **Delete**

A repository is the component through which application code performs persistence operations.

### Why is a repository an interface?

Example:

```java
public interface UserRepository extends JpaRepository<User, Long> {
}
```

An interface defines the operations your application can use without requiring you to write the implementation class.

Spring Data JPA detects the repository interface and creates a Spring-managed implementation/proxy at runtime.

The injected object is not an instance of your interface created with `new`. It is a Spring-managed object that implements the interface and provides repository behavior.

### Why do we extend `JpaRepository<User, Long>`?

The generic parameters mean:

- `User`: the entity type managed by this repository.
- `Long`: the type of the entity's primary key.

`JpaRepository` gives you common persistence methods, including CRUD and additional JPA-related operations.

### Common methods

| Method | Purpose |
|---|---|
| `save(entity)` | Saves a new entity or updates an existing entity according to its state/identifier handling. |
| `findById(id)` | Finds by primary key; returns an `Optional`. |
| `findAll()` | Retrieves all entities. |
| `existsById(id)` | Checks whether an entity exists. |
| `count()` | Counts entities. |
| `deleteById(id)` | Deletes by primary key. |
| `delete(entity)` | Deletes the given entity. |

### What does `<S extends T>` mean?

You saw generic methods similar to:

```java
<S extends T> S save(S entity);
```

Read it in pieces:

- `T` is the repository's main entity type.
- `S` is another type chosen when the method is called.
- `S extends T` means `S` must be `T` or a subtype of `T`.
- The method accepts an `S` and returns that same `S` type.

This makes the method flexible while keeping the type safe.

### `CrudRepository`, `ListCrudRepository`, and `JpaRepository`

- `CrudRepository` provides basic CRUD operations.
- `ListCrudRepository` is similar but returns `List` for methods that return multiple entities.
- `JpaRepository` adds JPA-specific repository capabilities on top of the CRUD repository functionality.

---

## 12. PostgreSQL and database setup

We used PostgreSQL for the backend database.

Example connection configuration:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ft_transcendence
spring.datasource.username=ft_user
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### Connection URL

```text
jdbc:postgresql://localhost:5432/ft_transcendence
```

Breakdown:

- `jdbc`: the JDBC connection scheme.
- `postgresql`: the database type/driver scheme.
- `localhost`: database host.
- `5432`: PostgreSQL's common default port.
- `ft_transcendence`: database name.

### PostgreSQL commands we discussed

Inside `psql`:

```sql
\l                 -- list databases
\c ft_transcendence -- connect to a database
\dt                -- list tables
\d users           -- describe the users table
\q                 -- quit psql
```

`SHOW TABLES` is not the usual PostgreSQL command. PostgreSQL's `psql` uses meta-commands such as `\dt` and `\d`.

A common confusion we corrected: `psql -U ft_user` may try to connect to a database named `ft_user` by default. To choose a database explicitly:

```bash
psql -U ft_user -d ft_transcendence
```

### `spring.jpa.hibernate.ddl-auto`

This property controls how Hibernate handles the database schema.

Common values:

- `none`: do not manage the schema.
- `validate`: check whether the schema matches the mappings.
- `update`: attempt to update the schema.
- `create`: create the schema when the application starts.
- `create-drop`: create it at startup and drop it at shutdown.

For a learning project, `update` can be convenient. For production, use a deliberate database migration strategy rather than relying on automatic schema updates.

### PostgreSQL reserved word issue

We encountered an error because Hibernate tried to create a table named `user`:

```text
ERROR: syntax error at or near "user"
```

`user` has a special meaning in PostgreSQL, so using it as an unquoted table name causes a problem.

A simple solution is to choose a non-reserved table name:

```java
@Entity
@Table(name = "users")
public class User {
    // fields
}
```

The Java class can still be named `User`; the database table is named `users`.

---

## 13. Spring Security concepts we discussed

This section records the security topics we explored. Treat it as a conceptual review checklist; not every detail here has been implemented or fully mastered yet.

### Authentication vs authorization

- **Authentication:** Who are you? For example, checking a user's email and password.
- **Authorization:** What are you allowed to do? For example, checking whether the user has the `SELLER` role before allowing a seller-only action.

### Security filter chain

Spring Security processes incoming requests through a chain of filters before the controller is called.

The filters can handle tasks such as authentication, authorization, and security-context management.

### SecurityContext

The `SecurityContext` holds the security information for the current request, including the authenticated principal.

### JWT

A JSON Web Token can carry claims about an authenticated user.

A common flow:

```text
Client sends email + password
          |
          v
Backend verifies credentials
          |
          v
Backend creates and signs JWT
          |
          v
Client stores token
          |
          v
Client sends token in Authorization header
          |
          v
JWT filter validates token
          |
          v
Spring Security establishes authentication
          |
          v
Request can reach an authorized endpoint
```

A common header format is:

```http
Authorization: Bearer <token>
```

A signed JWT is not automatically encrypted. Do not put passwords or other secrets in its payload.

### Stateless authentication

With stateless JWT authentication, the server does not need to keep a traditional HTTP session for each authenticated user. The client sends the token with each request, and the backend validates it.

### CORS and CSRF

- **CORS** controls which browser origins are allowed to make cross-origin requests to your backend.
- **CSRF** is a type of attack that abuses a browser's automatic inclusion of credentials, often cookies.

CORS and CSRF solve different problems. Disabling CSRF is sometimes appropriate for a stateless API that uses bearer tokens in authorization headers, but the correct choice depends on how credentials are stored and sent.

### `OPTIONS`

Browsers may send an HTTP `OPTIONS` preflight request before certain cross-origin requests. The server must handle the preflight correctly for CORS to work.

---

## 14. Project practice: `ft_transcendence`

Our project context:

- Team project with five members.
- Application idea: users can offer animals for adoption or sale, browse other users' offers, and chat.
- Your assigned backend work: user-related functionality, registration/login, user post operations/interactions, and forgot-password functionality.
- Another teammate owns the post-service structure and DTOs; another teammate owns chat.

### Your current backend setup

- Spring Boot application using Maven.
- PostgreSQL database: `ft_transcendence`.
- Database user: `ft_user`.
- User entity being built with JPA.
- You created and worked on the `UsersBack` Git branch.

### Git commands we discussed

```bash
git switch -c UsersBack
git add .
git commit -m "Add user entity"
git push --set-upstream origin UsersBack
```

To merge your branch into `main` after your work is ready:

```bash
git switch main
git pull origin main
git merge UsersBack
git push origin main
```

Before merging, make sure your work is committed and handle any merge conflicts carefully. Follow your team's branch and review rules.

---

## 15. Concepts to revisit and practice

Use this checklist to track your understanding.

### Spring fundamentals

- [ ] Explain Spring Framework vs Spring Boot.
- [ ] Explain what happens when `SpringApplication.run()` executes.
- [ ] Explain IoC and Dependency Injection in your own words.
- [ ] Explain what a Spring bean is.
- [ ] Explain the role of `ApplicationContext`.
- [ ] Compare singleton and prototype scopes.
- [ ] Explain `Environment`, profiles, and configuration properties.

### Web layer

- [ ] Explain the request flow through Tomcat, `DispatcherServlet`, and a controller.
- [ ] Know when to use `@PathVariable`, `@RequestParam`, `@RequestBody`, and `@RequestPart`.
- [ ] Explain the responsibilities of Controller, Service, and Repository.
- [ ] Understand HTTP methods and status codes.

### Persistence

- [ ] Explain ORM with a Java-object/database-row example.
- [ ] Explain the difference between JPA, Hibernate, Spring Data JPA, JDBC, and a JDBC driver.
- [ ] Create an entity with an ID and column constraints.
- [ ] Model a one-to-many / many-to-one relationship.
- [ ] Explain the persistence context and `EntityManager`.
- [ ] Explain the four entity lifecycle states.
- [ ] Explain transactions and ACID.
- [ ] Explain why repository interfaces work at runtime.
- [ ] Explain `<S extends T>` without looking at the notes.
- [ ] Perform CRUD operations through a repository.

### Database and tooling

- [ ] Connect Spring Boot to PostgreSQL.
- [ ] Use `psql` to connect to a database and inspect tables.
- [ ] Explain `ddl-auto` and why production schema changes need care.
- [ ] Explain Maven dependency scopes.
- [ ] Explain what Lombok generates and when to avoid `@Data`.

### Security

- [ ] Explain authentication vs authorization.
- [ ] Explain the Spring Security filter chain.
- [ ] Explain how a JWT is created, sent, and validated.
- [ ] Explain stateless authentication.
- [ ] Explain CORS vs CSRF.

---

## 16. Recommended order for continuing

Do not try to study everything at once. Follow this order:

1. **Spring core:** IoC → beans → Dependency Injection → `ApplicationContext`.
2. **Configuration:** properties → `Environment` → profiles → `@ConfigurationProperties`.
3. **Web:** Tomcat → `DispatcherServlet` → Controller → Service → JSON response.
4. **JPA foundation:** ORM → JPA → Hibernate → JDBC → PostgreSQL.
5. **Entity mapping:** `@Entity` → IDs → columns → relationships.
6. **Persistence behavior:** persistence context → entity states → `EntityManager` → transactions.
7. **Spring Data JPA:** repository interfaces → generics → CRUD → query methods.
8. **Security:** filter chain → authentication → JWT → authorization → CORS/CSRF.
9. **Project implementation:** build one small feature end-to-end, from HTTP request to PostgreSQL and back.

### The most important learning rule

For every new annotation or interface, ask:

1. **Who provides it?** Java, Spring, Spring Boot, JPA, Hibernate, or Lombok?
2. **What problem does it solve?**
3. **When does it run?** Compile time, application startup, request time, or database operation time?
4. **What happens behind the scenes?**

If you can answer those four questions, you are learning how the framework works instead of just memorizing annotations.
