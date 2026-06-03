# PayFlow Project

PayFlow is a small Spring Boot payment demo API. It lets you create users, look up users by ID or UPI ID, and save transaction records.

## How To Run

From the project root:

```powershell
mvn spring-boot:run
```

The API starts at:

```text
http://localhost:8080
```

The H2 database console is available at:

```text
http://localhost:8080/h2-console
```

Use these H2 settings:

```text
JDBC URL: jdbc:h2:mem:testdb;NON_KEYWORDS=USER,TRANSACTION
User: SA
Password: leave empty
```

Useful database queries:

```sql
SELECT * FROM INFORMATION_SCHEMA.USERS;
SELECT * FROM INFORMATION_SCHEMA.TRANSACTIONS;
```

## Entity And Database Task Notes

This project is set up so Spring Data JPA and Hibernate create the tables automatically from the entity classes. There is no `schema.sql` or `data.sql` file.

On first startup, open the console output and copy the Hibernate `create table` statements for `USER` and `TRANSACTION` into your write-up. Because no seed data is inserted automatically, both tables will be empty until you add records through the API.

## API Endpoints

Create a user:

```text
POST /users
```

Get all users:

```text
GET /users
```

Get a user by ID:

```text
GET /users/{id}
```

Get a user by UPI ID:

```text
GET /users/upi/{upiId}
```

Get users whose balance is above a given amount:

```text
GET /users/balance-above/{amount}
```

Send money:

```text
POST /transactions
```

Example transfer request:

```json
{
  "senderUpiId": "riya@payflow",
  "receiverUpiId": "aarav@payflow",
  "amount": 500
}
```

## Curl Test Output

The following curl test was run from the terminal against a running PayFlow app. The app was started on a random test port, `56748`; if you run normally with `mvn spring-boot:run`, use `8080` instead.

Register the first user:

```powershell
curl -X POST http://localhost:56748/users -H 'Content-Type: application/json' -d '{"name":"Riya Sen","upiId":"riya@payflow","balance":9000}'
```

Output:

```json
{"id":1,"name":"Riya Sen","upiId":"riya@payflow","balance":9000.0}
```

Register the second user:

```powershell
curl -X POST http://localhost:56748/users -H 'Content-Type: application/json' -d '{"name":"Aarav Sharma","upiId":"aarav@payflow","balance":15000}'
```

Output:

```json
{"id":2,"name":"Aarav Sharma","upiId":"aarav@payflow","balance":15000.0}
```

Get all users:

```powershell
curl http://localhost:56748/users
```

Output:

```json
[{"id":1,"name":"Riya Sen","upiId":"riya@payflow","balance":9000.0},{"id":2,"name":"Aarav Sharma","upiId":"aarav@payflow","balance":15000.0}]
```

Get user by ID:

```powershell
curl http://localhost:56748/users/1
```

Output:

```json
{"id":1,"name":"Riya Sen","upiId":"riya@payflow","balance":9000.0}
```

Send money by saving a transaction record:

```powershell
curl -X POST http://localhost:56748/transactions -H 'Content-Type: application/json' -d '{"senderUpiId":"riya@payflow","receiverUpiId":"aarav@payflow","amount":500}'
```

Output:

```json
{"id":1,"senderUpiId":"riya@payflow","receiverUpiId":"aarav@payflow","amount":500.0}
```

Get user by UPI ID:

```powershell
curl http://localhost:56748/users/upi/riya%40payflow
```

Output:

```json
{"id":1,"name":"Riya Sen","upiId":"riya@payflow","balance":9000.0}
```

Get users with balance above `10000` using the JPQL `@Query` method:

```powershell
curl http://localhost:56748/users/balance-above/10000
```

Output:

```json
[{"id":2,"name":"Aarav Sharma","upiId":"aarav@payflow","balance":15000.0}]
```

After registering the two users and sending the transaction, open the H2 console and run:

```sql
SELECT * FROM INFORMATION_SCHEMA.USERS;
SELECT * FROM INFORMATION_SCHEMA.TRANSACTIONS;
```

Expected table contents:

```text
USER
ID | BALANCE | NAME         | UPI_ID
1  | 9000.0  | Riya Sen     | riya@payflow
2  | 15000.0 | Aarav Sharma | aarav@payflow

TRANSACTION
ID | AMOUNT | RECEIVER_UPI_ID | SENDER_UPI_ID
1  | 500.0  | aarav@payflow   | riya@payflow
```

## `@RequestBody` Demonstration

Normal `POST /users` uses `@RequestBody`:

```java
public User createUser(@Valid @RequestBody User user)
```

Curl command:

```powershell
curl -X POST http://localhost:56748/users -H 'Content-Type: application/json' -d '{"name":"Riya Sen","upiId":"riya@payflow","balance":9000}'
```

Controller println output:

```text
POST /users with @RequestBody: User{id=null, name='Riya Sen', upiId='riya@payflow', balance=9000.0}
```

The project also includes a demo endpoint that intentionally omits `@RequestBody`:

```java
public User createUserWithoutRequestBody(User user)
```

Curl command:

```powershell
curl -X POST http://localhost:56748/users/without-request-body -H 'Content-Type: application/json' -d '{"name":"No Body Demo","upiId":"nobody@payflow","balance":100}'
```

Output:

```json
{"id":null,"name":null,"upiId":null,"balance":null}
```

Controller println output:

```text
POST /users/without-request-body without @RequestBody: User{id=null, name='null', upiId='null', balance=null}
```

Without `@RequestBody`, Spring MVC does not deserialize the JSON request body into the `User` object. Instead, it treats the `User` parameter like a model object and tries to bind values from request parameters or form fields. Because the curl request sends JSON in the body and no request parameters, Spring creates a `User` object but leaves its fields as `null`. With `@RequestBody`, Spring uses Jackson to read the JSON body and map `name`, `upiId`, and `balance` into the Java object.

## Project Layers

### Controller Layer

Controllers receive HTTP requests and return HTTP responses.

In this project:

- `UserController` handles `/users` endpoints.
- `TransactionController` handles `/transactions` endpoints.
- Controllers use `@Valid` to trigger validation on request bodies.
- Controllers delegate business work to services instead of directly using repositories.

### Service Layer

Services contain the business rules.

In this project:

- `UserService` creates users, fetches users, checks duplicate UPI IDs, and throws clear exceptions when users are missing.
- `UserService` also calls the custom repository methods for UPI lookup and balance filtering.
- `TransactionService.sendMoney()` currently saves only the transaction record. Balance deduction is not part of the current task.

### Repository Layer

Repositories provide database access through Spring Data JPA.

In this project:

- `UserRepository` extends `JpaRepository<User, Long>`.
- `TransactionRepository` extends `JpaRepository<Transaction, Long>`.
- `UserRepository.findByUpiId(...)` lets the app look up users by UPI ID without writing SQL manually.
- `UserRepository.findUsersWithBalanceAbove(...)` uses a JPQL `@Query` to find users above a minimum balance.

### Derived Query Method: `findByUpiId`

`UserRepository` contains this method:

```java
Optional<User> findByUpiId(String upiId);
```

Spring Data JPA generates a query for this method automatically. The Hibernate SQL is:

```sql
select
    u1_0.id,
    u1_0.balance,
    u1_0.name,
    u1_0.upi_id
from
    user u1_0 
where
    u1_0.upi_id=?
```

JPA derives this from the method name:

- `findBy` tells Spring Data JPA to create a `SELECT` query.
- `UpiId` matches the `upiId` field in the `User` entity.
- The `upiId` Java field is mapped to the `upi_id` database column using `@Column(name = "upi_id")`.

The `?` placeholder means the actual method argument is bound later as a query parameter. For example, when the app calls:

```java
findByUpiId("aarav@payflow")
```

Hibernate sends the SQL with `?` and safely binds `"aarav@payflow"` as the value for that placeholder. This avoids manually joining user input into SQL.

### JPQL `@Query` Method: Balance Above

`UserRepository` also contains this JPQL query:

```java
@Query("SELECT u FROM User u WHERE u.balance > :amount")
List<User> findUsersWithBalanceAbove(@Param("amount") Double amount);
```

This is JPQL, not native SQL. It uses the Java entity name `User` and Java field name `balance`, not the database table and column names directly. Hibernate translates it into SQL similar to:

```sql
select
    u1_0.id,
    u1_0.balance,
    u1_0.name,
    u1_0.upi_id
from
    user u1_0
where
    u1_0.balance>?
```

### Query Approaches Compared

Derived method names are the simplest approach. A method like `findByUpiId(String upiId)` lets Spring Data JPA build the query from the method name. This is best for short, obvious conditions.

JPQL with `@Query` is useful when the query is more specific or when the method name would become too long. JPQL still works with entity names and Java field names, so it remains portable across databases.

Native SQL uses the exact SQL syntax of the database, for example H2, MySQL, or PostgreSQL. It is the least preferred for normal application queries because it couples the code to one database's table names, column names, and SQL dialect. Native SQL is harder to refactor when entity fields change and less portable if the project later changes databases.

### Entity Layer

Entities map Java objects to database tables.

In this project:

- `User` maps to the `USER` table.
- `Transaction` maps to the `TRANSACTION` table.
- Validation annotations such as `@NotBlank`, `@NotNull`, `@DecimalMin`, and `@Pattern` protect incoming data.
- JPA annotations such as `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, and `@Column` define how objects are stored in H2.

### Exception Layer

The exception package centralizes API error responses.

In this project:

- `GlobalExceptionHandler` catches validation errors, missing resources, duplicate users, invalid transactions, and unexpected errors.
- API errors are returned as structured JSON through `ApiError`.

## Spring Boot Features In This Project

### Embedded Server

Spring Boot includes an embedded Tomcat server through `spring-boot-starter-web`.

In this project, that means:

- You do not deploy a WAR file to an external Tomcat installation.
- Running `mvn spring-boot:run` starts the web server automatically.
- The controllers become available immediately at `http://localhost:8080`.

### Auto-Configuration
****
Spring Boot detects dependencies and settings, then configures common infrastructure automatically.

In this project, auto-configuration sets up:

- Spring MVC for the REST controllers.
- Embedded Tomcat for HTTP requests.
- Spring Data JPA because `spring-boot-starter-data-jpa` is present.
- H2 database support because the H2 dependency is present.
- Bean validation because `spring-boot-starter-validation` is present.
- JSON request and response handling through Jackson.
- Repository implementations for `UserRepository` and `TransactionRepository`.

The database connection is configured in:

```text
src/main/resources/application.properties
```

Spring Boot reads those properties and wires the H2 datasource automatically.

### Production-Ready Defaults

Spring Boot provides sensible defaults so a project can run with minimal configuration.

In this PayFlow project, those defaults appear as:

- A working web server without manual servlet configuration.
- JSON serialization and deserialization without custom object mappers.
- Automatic validation integration for `@Valid` request bodies.
- Automatic JPA repository creation.
- Automatic table creation/update through Hibernate using `spring.jpa.hibernate.ddl-auto=update`.
- Simple startup configuration through `application.properties`.

This project does not currently include Spring Boot Actuator, so advanced production endpoints such as health checks and metrics are not enabled yet. The current production-ready behavior is mostly Spring Boot's default application setup, dependency wiring, validation integration, and embedded runtime.
