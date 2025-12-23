# Pagination, Sorting & Filtering in Spring Boot

## 1. Overview

When an API returns a large amount of data, returning all records at once is inefficient.

For example, an employee table may contain:

```text
10,000 employees
```

Instead of returning all 10,000 employees, the API can return:

```text
Page 0 → 20 employees
Page 1 → 20 employees
Page 2 → 20 employees
...
```

We can also control:

* **Pagination** → Which subset of records should be returned?
* **Sorting** → In what order should records be returned?
* **Filtering** → Which records should be returned?

These operations should generally be performed at the **database/backend level**, rather than retrieving all data and processing it in the frontend.

---

# 2. What is Pagination?

Pagination is the process of dividing a large result set into smaller chunks called **pages**.

For example:

```text
Total employees = 1000
Page size = 20

Page 0 → employees 1-20
Page 1 → employees 21-40
Page 2 → employees 41-60
...
```

A typical API request can look like:

```http
GET /api/employees?page=0&size=20
```

Where:

```text
page = 0       → first page
size = 20      → 20 records per page
```

> Spring Data uses **zero-based page indexing** by default.

So:

```text
page=0 → first page
page=1 → second page
page=2 → third page
```

---

# 3. Why Do We Need Pagination?

Without pagination:

```text
Client
   ↓
Request all employees
   ↓
Database returns 100,000 rows
   ↓
Backend processes everything
   ↓
Response becomes very large
```

This can cause:

* High memory consumption
* Increased database load
* Large network responses
* Slow API response times
* Slow frontend rendering
* Poor scalability

With pagination:

```text
Client
   ↓
GET /employees?page=0&size=20
   ↓
Database returns only required rows
   ↓
Backend returns 20 employees
```

This is much more scalable.

---

# 4. Why Should Pagination Be Done on the Backend?

Pagination should normally happen on the backend/database rather than the frontend.

### Bad approach

```text
Database
   ↓
Return 100,000 employees
   ↓
Backend
   ↓
Frontend
   ↓
Frontend displays only 20
```

The application has already transferred and processed unnecessary data.

### Better approach

```text
Frontend
   ↓
GET /employees?page=0&size=20
   ↓
Backend
   ↓
Database
   ↓
Return only 20 records
   ↓
Frontend
```

The database performs the pagination using SQL mechanisms such as:

```sql
LIMIT
OFFSET
```

The exact SQL depends on the database and JPA provider.

### Main advantages

* Less data transferred over the network
* Less memory usage
* Less database/application processing
* Faster API responses
* Better scalability
* Better user experience

---

# 5. What is Sorting?

Sorting means arranging the returned records according to a particular field.

For example:

```text
Sort employees by name:

Amit
John
Kurban
Rahul
```

Or:

```text
Sort employees by salary descending:

100000
90000
80000
70000
```

A request can look like:

```http
GET /api/employees?sort=name,asc
```

or:

```http
GET /api/employees?sort=salary,desc
```

---

# 6. Ascending vs Descending

```text
asc  → ascending
desc → descending
```

Example:

```http
GET /employees?sort=name,asc
```

Result:

```text
Amit
John
Kurban
Rahul
```

Example:

```http
GET /employees?sort=salary,desc
```

Result:

```text
100000
90000
80000
70000
```

---

# 7. Multiple Sorting Fields

Spring Data also supports sorting by multiple fields.

Example:

```http
GET /employees?sort=department,asc&sort=name,asc
```

This means:

```text
1. Sort by department
2. If department is the same, sort by name
```

---

# 8. What is Filtering?

Filtering means returning only records that satisfy certain conditions.

For example:

```text
Get employees whose department is IT.
```

Request:

```http
GET /employees?department=IT
```

Another example:

```http
GET /employees?name=John
```

Filtering is different from sorting:

```text
Filtering → Which records should I get?

Sorting   → In what order should I get them?

Pagination → Which portion of those records should I get?
```

---

# 9. Why Should Filtering Be Done on the Backend?

The same principle applies to filtering.

### Bad approach

```text
Database
   ↓
Return 100,000 employees
   ↓
Frontend
   ↓
Filter to IT employees
```

### Better approach

```text
Frontend
   ↓
GET /employees?department=IT
   ↓
Backend
   ↓
Database
   ↓
SELECT only matching records
```

The database is optimized for filtering large datasets.

Therefore:

> Filtering, sorting, and pagination should generally be pushed down to the database/backend rather than performed on the complete dataset in the frontend.

---

# 10. Spring Data Pagination

Spring Data provides built-in support for pagination through the:

```java
Pageable
```

interface.

Example repository:

```java
public interface EmployeeRepository
        extends JpaRepository<Employee, Long> {
}
```

Because `JpaRepository` extends Spring Data repository interfaces, pagination support is already available.

---

# 11. Pageable

`Pageable` represents pagination information.

It can contain:

```text
Page number
Page size
Sorting information
```

Example:

```java
Pageable pageable = PageRequest.of(0, 20);
```

This means:

```text
page = 0
size = 20
```

It can also contain sorting:

```java
Pageable pageable =
        PageRequest.of(
                0,
                20,
                Sort.by("name").ascending()
        );
```

Now we have:

```text
Page       → 0
Size       → 20
Sort       → name ASC
```

---

# 12. PageRequest

`PageRequest` is a concrete implementation of `Pageable`.

Common usage:

```java
PageRequest.of(page, size)
```

Example:

```java
Pageable pageable = PageRequest.of(0, 10);
```

With sorting:

```java
Pageable pageable =
        PageRequest.of(
                0,
                10,
                Sort.by("name").ascending()
        );
```

Multiple sort fields:

```java
Pageable pageable =
        PageRequest.of(
                0,
                10,
                Sort.by(
                        Sort.Order.asc("department"),
                        Sort.Order.asc("name")
                )
        );
```

---

# 13. Page<T>

When pagination is used, the repository can return a:

```java
Page<T>
```

Example:

```java
Page<Employee> employees =
        employeeRepository.findAll(pageable);
```

`Page` contains both the requested data and useful pagination metadata.

Important methods include:

```java
employees.getContent();
employees.getTotalElements();
employees.getTotalPages();
employees.getNumber();
employees.getSize();
employees.hasNext();
employees.hasPrevious();
```

Example:

```text
getContent()
    → Employees on the current page

getTotalElements()
    → Total matching records

getTotalPages()
    → Total number of pages

getNumber()
    → Current page number

getSize()
    → Page size

hasNext()
    → Whether another page exists

hasPrevious()
    → Whether a previous page exists
```

---

# 14. Page vs List

A normal repository call might return:

```java
List<Employee>
```

This gives us the records only.

With:

```java
Page<Employee>
```

we also get pagination metadata.

Example:

```java
Page<Employee> page =
        employeeRepository.findAll(pageable);
```

Then:

```java
page.getContent();
```

returns the actual employees.

While:

```java
page.getTotalElements();
page.getTotalPages();
page.hasNext();
```

provide pagination information.

---

# 15. Page vs Slice

Spring Data also provides:

```java
Slice<T>
```

A `Page` provides total-count information:

```text
Total elements
Total pages
Current page
Next page
Previous page
```

A `Slice` mainly focuses on whether another slice/page exists.

### Page

```java
Page<Employee>
```

Useful when the frontend needs:

```text
Total records
Total pages
```

### Slice

```java
Slice<Employee>
```

Useful when we only need:

```text
Current records
Is there a next page?
```

`Page` may require an additional count query to determine the total number of records.

Therefore, `Slice` can be useful when total-count information is unnecessary.

---

# 16. Basic Controller Implementation

Spring MVC can automatically create a `Pageable` object from request parameters.

Example:

```java
@GetMapping
public Page<Employee> getEmployees(Pageable pageable) {
    return employeeRepository.findAll(pageable);
}
```

Request:

```http
GET /employees?page=0&size=10
```

Spring automatically creates approximately:

```java
Pageable
    page = 0
    size = 10
```

---

# 17. Pagination + Sorting

The same endpoint can support both.

```java
@GetMapping
public Page<Employee> getEmployees(Pageable pageable) {
    return employeeRepository.findAll(pageable);
}
```

Request:

```http
GET /employees?page=0&size=10&sort=name,asc
```

Spring creates a `Pageable` containing:

```text
page = 0
size = 10
sort = name ASC
```

The repository then uses that information when querying the database.

---

# 18. @PageableDefault

`@PageableDefault` allows us to define default pagination settings.

Example:

```java
@GetMapping
public Page<Employee> getEmployees(
        @PageableDefault(size = 10, page = 0)
        Pageable pageable) {

    return employeeRepository.findAll(pageable);
}
```

If the client does not provide pagination parameters:

```http
GET /employees
```

Spring uses:

```text
page = 0
size = 10
```

---

# 19. @PageableDefault with Sorting

We can also define default sorting.

```java
@GetMapping
public Page<Employee> getEmployees(
        @PageableDefault(
                size = 10,
                sort = "name",
                direction = Sort.Direction.ASC
        )
        Pageable pageable) {

    return employeeRepository.findAll(pageable);
}
```

Default behavior:

```text
Page size → 10
Sort      → name ASC
```

The client can still override these defaults through request parameters, subject to any restrictions we apply.

---

# 20. @SortDefault

`@SortDefault` can be used when we want to configure default sorting separately.

Example:

```java
@GetMapping
public Page<Employee> getEmployees(
        @PageableDefault(size = 10)
        @SortDefault(
                sort = "name",
                direction = Sort.Direction.ASC
        )
        Pageable pageable) {

    return employeeRepository.findAll(pageable);
}
```

This makes the intent clearer:

```text
@PageableDefault → pagination defaults

@SortDefault     → sorting defaults
```

---

# 21. Limiting Sortable Fields

A common security/design concern is allowing clients to sort by arbitrary entity fields.

For example:

```http
GET /employees?sort=password,asc
```

We generally should not blindly expose every entity property as a sortable field.

A better approach is to define an allowed set of fields.

For example:

```text
name
salary
createdAt
department
```

and reject unsupported sort fields.

This is especially important when building public APIs.

---

# 22. Filtering with Repository Methods

Simple filtering can be implemented using Spring Data query methods.

Example:

```java
List<Employee> findByDepartment(String department);
```

Or:

```java
Page<Employee> findByDepartment(
        String department,
        Pageable pageable
);
```

Now we can combine filtering and pagination.

Example:

```http
GET /employees?department=IT&page=0&size=10
```

The database returns only:

```text
IT employees
```

for the requested page.

---

# 23. Filtering + Sorting + Pagination Together

A real API often needs all three.

Example:

```http
GET /employees
    ?department=IT
    &page=0
    &size=10
    &sort=name,asc
```

Conceptually:

```text
Filtering
    ↓
Find IT employees

Sorting
    ↓
Sort by name ASC

Pagination
    ↓
Return page 0 with 10 records
```

The database should perform these operations rather than returning the entire dataset to the frontend.

---

# 24. Dynamic Filtering

Simple repository methods work well for a small number of filters.

Example:

```java
findByName(...)
findByDepartment(...)
findBySalaryGreaterThan(...)
```

But imagine an API supporting:

```text
name
department
minimum salary
maximum salary
joining date
status
```

with any combination of these filters.

Creating repository methods for every combination quickly becomes impractical.

For example:

```java
findByNameAndDepartment(...)
findByNameAndSalary(...)
findByNameAndDepartmentAndSalary(...)
findByDepartmentAndSalary(...)
...
```

This is where **dynamic queries** become useful.

---

# 25. JpaSpecificationExecutor

For complex dynamic filtering, Spring Data JPA provides:

```java
JpaSpecificationExecutor<T>
```

Example:

```java
public interface EmployeeRepository
        extends JpaRepository<Employee, Long>,
                JpaSpecificationExecutor<Employee> {
}
```

We can then build dynamic `Specification<Employee>` objects.

Example concept:

```java
Specification<Employee> specification =
        Specification.where(null);

if (department != null) {
    specification = specification.and(
            EmployeeSpecifications.hasDepartment(department)
    );
}

if (minSalary != null) {
    specification = specification.and(
            EmployeeSpecifications.salaryGreaterThan(minSalary)
    );
}
```

Then:

```java
Page<Employee> employees =
        employeeRepository.findAll(
                specification,
                pageable
        );
```

This allows:

```text
Dynamic filtering
        +
Sorting
        +
Pagination
```

---

# 26. Important Spring Data Classes and Interfaces

| Class / Interface             | Purpose                                               |
| ----------------------------- | ----------------------------------------------------- |
| `Pageable`                    | Represents pagination + sorting information           |
| `PageRequest`                 | Creates a `Pageable` object                           |
| `Page<T>`                     | Contains current page data + pagination metadata      |
| `Slice<T>`                    | Contains current slice + next/previous information    |
| `Sort`                        | Represents sorting information                        |
| `Sort.Order`                  | Represents sorting for an individual field            |
| `Specification<T>`            | Represents dynamic filtering criteria                 |
| `JpaSpecificationExecutor<T>` | Executes Specification-based queries                  |
| `JpaRepository<T, ID>`        | Repository abstraction with CRUD + pagination support |

---

# 27. Important Annotations

| Annotation         | Purpose                                                       |
| ------------------ | ------------------------------------------------------------- |
| `@PageableDefault` | Defines default pagination/sorting values                     |
| `@SortDefault`     | Defines default sorting                                       |
| `@GetMapping`      | Maps GET requests to controller methods                       |
| `@RequestParam`    | Reads query parameters                                        |
| `@RequestBody`     | Reads request body; commonly used for complex filter requests |
| `@Valid`           | Triggers validation when validating filter/request DTOs       |
| `@Min` / `@Max`    | Useful for validating pagination values such as page size     |
| `@Positive`        | Useful for validating positive numeric filter values          |

---

# 28. Validating Pagination Parameters

We should not blindly trust values supplied by clients.

For example:

```http
GET /employees?page=-100&size=100000
```

Potential problems:

```text
Negative page number
Extremely large page size
```

A reasonable API should impose limits.

For example:

```text
Default size = 20
Maximum size = 100
```

The exact limits depend on the application.

The goal is to prevent clients from accidentally or intentionally requesting extremely large datasets.

---

# 29. Pageable Parameter Naming

Spring Data commonly expects:

```text
page
size
sort
```

Examples:

```http
?page=0
```

```http
?size=20
```

```http
?sort=name,asc
```

Combined:

```http
?page=0&size=20&sort=name,asc
```

---

# 30. Example End-to-End Flow

### Request

```http
GET /api/employees
    ?department=IT
    &page=0
    &size=10
    &sort=name,asc
```

### Controller

```java
@GetMapping
public Page<Employee> getEmployees(
        @RequestParam(required = false) String department,
        Pageable pageable) {

    return employeeService.getEmployees(
            department,
            pageable
    );
}
```

### Service

```java
public Page<Employee> getEmployees(
        String department,
        Pageable pageable) {

    if (department != null) {
        return employeeRepository
                .findByDepartment(department, pageable);
    }

    return employeeRepository.findAll(pageable);
}
```

### Repository

```java
Page<Employee> findByDepartment(
        String department,
        Pageable pageable
);
```

### Result

The database performs the filtering, sorting and pagination.

The API returns only the required records along with pagination metadata.

---

# 31. Typical API Response

A `Page<Employee>` response can contain information similar to:

```json
{
  "content": [
    {
      "empId": 1,
      "name": "Amit",
      "department": "IT"
    },
    {
      "empId": 2,
      "name": "John",
      "department": "IT"
    }
  ],
  "totalElements": 42,
  "totalPages": 5,
  "size": 10,
  "number": 0,
  "first": true,
  "last": false
}
```

The exact JSON structure can vary depending on the Spring Boot/Spring Data version and how the API response is modeled.

---

# 32. Pagination, Sorting and Filtering — Interview Definition

A simple way to explain them in an interview:

> **Pagination** divides a large result set into smaller pages so that the application does not have to retrieve and transfer all records at once.
>
> **Sorting** controls the order in which records are returned.
>
> **Filtering** restricts the result set based on specific conditions.
>
> In a Spring Boot application using Spring Data JPA, these operations can be performed at the repository/database level using abstractions such as `Pageable`, `Page`, `Sort`, and `Specification`.

---

# 33. Why Database-Level Processing?

A useful interview answer:

```text
Database
    ↓
Filtering
    ↓
Sorting
    ↓
Pagination
    ↓
Small result set
    ↓
Backend
    ↓
Frontend
```

Instead of:

```text
Database
    ↓
All records
    ↓
Backend
    ↓
Frontend
    ↓
Filtering + Sorting + Pagination
```

Database-level processing is preferable because databases are designed and optimized for querying large datasets.

Benefits include:

* Reduced memory consumption
* Reduced network traffic
* Reduced application processing
* Better response times
* Better scalability

---

# 34. Important Interview Questions

## Q1. What is `Pageable`?

`Pageable` is a Spring Data abstraction representing pagination information such as:

```text
page number
page size
sort information
```

---

## Q2. What is `PageRequest`?

`PageRequest` is an implementation of `Pageable` used to create pagination requests programmatically.

```java
PageRequest.of(0, 20);
```

---

## Q3. What is the difference between `Page` and `Pageable`?

```text
Pageable → tells the repository what page to fetch.

Page     → contains the result of that request.
```

For example:

```java
Pageable pageable = PageRequest.of(0, 20);

Page<Employee> employees =
        repository.findAll(pageable);
```

---

## Q4. What is the difference between `Page` and `List`?

```text
List
    → Contains records

Page
    → Contains records + pagination metadata
```

---

## Q5. What is the difference between `Page` and `Slice`?

```text
Page
    → Includes total-count information

Slice
    → Mainly tells whether another slice exists
```

Use `Page` when total pages/total elements are required.

Use `Slice` when they are not required.

---

## Q6. Can sorting and pagination be used together?

Yes.

```http
GET /employees?page=0&size=20&sort=name,asc
```

Spring creates a `Pageable` containing both pagination and sorting information.

---

## Q7. Can filtering and pagination be used together?

Yes.

```java
Page<Employee> findByDepartment(
        String department,
        Pageable pageable
);
```

This allows the database to filter the employees and return only the requested page.

---

## Q8. What happens if the requested page does not exist?

For a normal `Page` query, Spring Data returns an empty page rather than returning unrelated records.

Example:

```text
Total pages = 5
Requested page = 10
```

The result will contain no content.

---

## Q9. Why should we avoid `findAll()` followed by Java-side pagination?

Example:

```java
List<Employee> employees = repository.findAll();
```

and then:

```java
employees.subList(...);
```

This retrieves all records from the database before pagination.

For large datasets this causes unnecessary:

```text
Database work
Memory usage
Network transfer
Application processing
```

Database-level pagination is preferable.

---

## Q10. What is zero-based pagination?

Spring Data uses:

```text
page=0 → first page
page=1 → second page
page=2 → third page
```

This is an important interview detail.

---

# 35. Common Mistakes

### Mistake 1 — Returning all records

```java
List<Employee> findAll();
```

for a large dataset.

Prefer:

```java
Page<Employee> findAll(Pageable pageable);
```

when pagination is appropriate.

---

### Mistake 2 — Filtering in the frontend

Avoid:

```text
Fetch everything
→ Send everything to frontend
→ Filter in JavaScript
```

Prefer:

```text
Frontend filter
→ Backend API
→ Database query
→ Only matching records
```

---

### Mistake 3 — Allowing unlimited page size

Avoid allowing:

```http
?size=1000000
```

Use a reasonable maximum.

---

### Mistake 4 — Creating too many repository methods

For a small number of filters:

```java
findByDepartment(...)
```

is fine.

For many optional/dynamic filters, consider:

```text
Specification
+
JpaSpecificationExecutor
```

---

### Mistake 5 — Forgetting stable sorting

When paginating, deterministic sorting is important.

For example, if many records have the same value for:

```text
department = IT
```

sorting only by department may not provide a fully deterministic order.

A secondary field such as:

```text
empId
```

can be used as a tie-breaker.

Example:

```text
department ASC
empId ASC
```

This can make pagination more stable when records are changing.

---

# 36. Mental Model

Remember the three concepts like this:

```text
FILTER
"What records do I want?"

        ↓

SORT
"In what order do I want them?"

        ↓

PAGINATE
"Which portion of the ordered result do I want?"
```

In a Spring Boot + Spring Data JPA application:

```text
HTTP Request
      ↓
Controller
      ↓
Pageable + Filter Parameters
      ↓
Service
      ↓
Repository
      ↓
JPA / Hibernate
      ↓
Database
      ↓
Filtered + Sorted + Paginated Result
      ↓
Page<T>
      ↓
Controller
      ↓
JSON Response
```

---

# 37. Quick Revision Cheat Sheet

```text
Pagination
    → Divide large result set into pages

Sorting
    → Control result order

Filtering
    → Restrict result set

Pageable
    → Pagination + sorting request

PageRequest
    → Creates Pageable

Page<T>
    → Data + pagination metadata

Slice<T>
    → Data + whether next slice exists

Sort
    → Sorting configuration

@PageableDefault
    → Default pagination settings

@SortDefault
    → Default sorting settings

Specification<T>
    → Dynamic filtering criteria

JpaSpecificationExecutor
    → Executes Specification queries
```

Typical request:

```http
GET /employees?page=0&size=20&sort=name,asc&department=IT
```

Typical controller:

```java
@GetMapping
public Page<Employee> getEmployees(
        @RequestParam(required = false) String department,
        Pageable pageable) {

    return employeeService.getEmployees(
            department,
            pageable
    );
}
```

Typical repository:

```java
Page<Employee> findByDepartment(
        String department,
        Pageable pageable
);
```

---

# 38. One-Line Interview Summary

> **Spring Data JPA provides `Pageable`, `Page`, `Slice`, and `Sort` to implement efficient pagination and sorting, while filtering can be implemented using derived query methods or dynamic `Specification`s. These operations should generally be executed at the database level to minimize data transfer, memory usage, and application-side processing.