# Buggy Employee Management System (Spring Boot)

A small Employee/Department management REST API deliberately seeded with **30 bugs**
spanning the topics a 5-year-experienced Java/Spring developer is expected to know:
dependency injection, bean scopes & concurrency, transactions, JPA/Hibernate, REST API
design, exception handling, Spring Security, caching, and core Java pitfalls.

Every bug is marked in the source with a comment like:
```java
// BUG (#12): SQL Injection...
```
so you can search for `BUG (#` across the codebase to jump between them, or work purely
from `Spring_Buggy_App_Bug_List.xlsx` (the companion tracker) without peeking at the code.

## Stack
- Java 17, Spring Boot 3.2.5
- Spring Web, Spring Data JPA, Spring Security, Bean Validation, Actuator
- H2 in-memory database, Lombok

## Structure
```
src/main/java/com/example/buggyapp/
  config/       SecurityConfig, AppConfig, NotificationService (DI + security bugs)
  entity/       Employee, Department (JPA mapping bugs)
  repository/   EmployeeRepository, DepartmentRepository, EmployeeSearchDao (SQL injection)
  service/      EmployeeService(Impl), DepartmentServiceImpl, ReportCacheService
  controller/   EmployeeController, DepartmentController
  exception/    GlobalExceptionHandler, ResourceNotFoundException
  dto/          EmployeeDTO
src/main/resources/application.properties   (config/security bugs)
```

## How to use this for interview practice
1. Give the candidate the zipped project (or just the source, hiding the Excel tracker).
2. Ask them to do a code review / bug hunt for a fixed time box (e.g. 45-60 minutes),
   or pick specific categories (e.g. "find every Spring Security issue").
3. Use `Spring_Buggy_App_Bug_List.xlsx` as the answer key / scoring rubric — it has one
   row per bug with file, category, severity, description, and the expected fix.

## Note on building
This project targets Maven Central for its dependencies (`spring-boot-starter-*`, H2,
Lombok, etc.). To build/run it yourself:
```
mvn clean spring-boot:run
```
in an environment with normal internet access to Maven Central.
