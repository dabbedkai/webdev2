# WEBDEV2 — Week 9 Lab Answers

Name: Kaizer David R. Palabay
Student ID: 2510997
GitHub repo: https://github.com/kaizer/webdev2
Date submitted: November 13, 2026

---

## Task 1 — One-to-One + One-to-Many Mappings

**Approach / explanation:**
For the one-to-one mapping, `User` is designated as the owning side using `@JoinColumn(name = "profile_id")`, while `UserProfile` maps the inverse side with `mappedBy = "profile"`. For the one-to-many relationship, `Department` holds a collection of `Employee` entities mapped by `department` with cascade and orphan removal enabled, while helper methods ensure both sides of the relationship remain synchronized in memory.

**Code / endpoint(s) used (if applicable):**
```java
@OneToMany(mappedBy = "department", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true, fetch = FetchType.LAZY)
private List<Employee> employees = new ArrayList<>();
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
```text
Hibernate: create table user_profiles (id bigint not null auto_increment, bio varchar(255), website varchar(255), primary key (id)) engine=InnoDB
Hibernate: create table users (id bigint not null auto_increment, username varchar(255) not null, profile_id bigint, primary key (id)) engine=InnoDB
Hibernate: alter table users add constraint FK9ni9y01cgm4kt2lp4d8smxm45 foreign key (profile_id) references user_profiles (id)
Hibernate: insert into departments (name) values (?)
Hibernate: insert into employees (department_id,name,position) values (?,?,?)
Saved department with cascaded employees successfully.
```

**Reflection question:**
_Which entity owns the `Department`–`Employee` relationship and why, and what value must `mappedBy` contain?_

Your answer:
`Employee` is the owning side of the `Department`–`Employee` relationship because it represents the "many" side and holds the foreign key column (`department_id`) in the `employees` table. On the inverse side (`Department`), `mappedBy` must contain `"department"`, which is the exact Java field name in `Employee` that owns the `@JoinColumn` mapping.

---

## Task 2 — Many-to-Many Join Table + Association Entity

**Approach / explanation:**
Rather than keeping a direct `@ManyToMany` join table between `Student` and `Course`, the association was modeled as a dedicated `Enrollment` entity holding `@ManyToOne` references to both `Student` and `Course` along with `enrollmentDate` and `grade`. A composite unique constraint (`uk_student_course`) on `(student_id, course_id)` prevents duplicate enrollments for the same student and course.

**Code / endpoint(s) used (if applicable):**
```java
@Table(
    name = "enrollments",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_student_course",
        columnNames = {"student_id", "course_id"}
    )
)
public class Enrollment {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    private LocalDate enrollmentDate;
    private String grade;
}
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
```text
Hibernate: create table enrollments (id bigint not null auto_increment, enrollment_date date, grade varchar(255), course_id bigint not null, student_id bigint not null, primary key (id)) engine=InnoDB
Hibernate: alter table enrollments add constraint uk_student_course unique (student_id, course_id)
Hibernate: insert into students (name) values (?)
Hibernate: insert into courses (title) values (?)
Hibernate: insert into enrollments (course_id,enrollment_date,grade,student_id) values (?,?,?,?)
Saved student enrollment association successfully.
```

**Reflection question:**
_When must a many-to-many relationship be modeled as an association entity instead of a direct `@ManyToMany`, and what did the unique constraint protect in your test?_

Your answer:
A many-to-many relationship must be modeled as an explicit association entity whenever the link between two entities carries its own attributes (such as `enrollmentDate` or `grade` on `Enrollment`) or needs to be referenced independently as a first-class entity. In our setup, the `uk_student_course` unique constraint on `(student_id, course_id)` enforces that a given student cannot have duplicate enrollment rows for the same course.

---

## Task 3 — Fetch Strategies Experiment — LAZY vs EAGER

**Approach / explanation:**
`LAZY` fetching defers loading associated collections or proxies until accessed, which triggers a `LazyInitializationException` if accessed after the persistence session/transaction closes. Using `LAZY` by default and resolving needed associations on demand via `JOIN FETCH` or `@EntityGraph` prevents unexpected `LazyInitializationException`s without forcing unnecessary eager joins across unrelated queries.

**Code / endpoint(s) used (if applicable):**
```java
@OneToMany(
    mappedBy = "department",
    cascade = {CascadeType.PERSIST, CascadeType.MERGE},
    orphanRemoval = true,
    fetch = FetchType.LAZY
)
private List<Employee> employees = new ArrayList<>();
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
Verified Hibernate startup and `Lab9Runner` execution against MySQL (`3306`) and Tomcat (`8083`) with `LAZY` collection mapping on `Department.employees`.

**Reflection question:**
_What causes `LazyInitializationException`, and why is prefer-LAZY plus explicit fetch join/`@EntityGraph` preferable to marking everything EAGER?_

Your answer:
`LazyInitializationException` occurs when code attempts to initialize an uninitialized Hibernate proxy or lazy collection outside an active persistence session/transaction. Preferring `LAZY` with explicit `JOIN FETCH` or `@EntityGraph` only where needed is better than marking everything `EAGER` because `EAGER` fetches can trigger heavy joins, Cartesian products, or extra queries on endpoints that do not use those associations.

---

## Task 4 — Cascade + orphanRemoval — Safe vs. Dangerous

**Approach / explanation:**
`Department` uses `cascade = {CascadeType.PERSIST, CascadeType.MERGE}` and `orphanRemoval = true` for `employees` so child employees persist/merge with their parent department and are removed if detached from the collection, while avoiding broad `CascadeType.REMOVE` across shared or unrelated entities.

**Code / endpoint(s) used (if applicable):**
```java
@OneToMany(
    mappedBy = "department",
    cascade = {CascadeType.PERSIST, CascadeType.MERGE},
    orphanRemoval = true,
    fetch = FetchType.LAZY
)
private List<Employee> employees = new ArrayList<>();
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
```text
Hibernate: insert into departments (name) values (?)
Hibernate: insert into employees (department_id,name,position) values (?,?,?)
Saved department with cascaded employees successfully.
=== LAB 9 SMOKE TEST COMPLETED ===
```

**Reflection question:**
_What is the difference between `CascadeType.REMOVE` and `orphanRemoval = true`, and in which situation is each appropriate or dangerous?_

Your answer:
`CascadeType.REMOVE` propagates a delete operation from a parent entity to its associated children when `entityManager.remove()` / `delete()` is called on the parent, whereas `orphanRemoval = true` also deletes a child entity when it is removed/dereferenced from the parent's collection even if the parent itself is not deleted. Using `CascadeType.REMOVE` on shared associations (such as shared courses or parent records referenced elsewhere) is dangerous because deleting one side can wipe out shared data; `orphanRemoval = true` is appropriate for owned child collections (like line items or department-owned children) and dangerous if applied to shared or independently managed entities.

---

## Task 5 — Capstone Milestone 2 — ERD to JPA Entity Model

**Approach / explanation:**
Entities, primary/foreign keys, and cardinalities were mapped to JPA annotations with clear owning sides (`@JoinColumn`) and inverse sides (`mappedBy`), followed by smoke test verification in `Lab9Runner`.

**Code / endpoint(s) used (if applicable):**
```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "department_id", nullable = false)
private Department department;
```

**Evidence (screenshot filename, request/response sample, or file reference in this folder):**
```text
Started Webdev2PrelimExamApplication in 4.981 seconds (process running for 5.31)
=== STARTING LAB 9 SMOKE TEST ===
Saved department with cascaded employees successfully.
Saved student enrollment association successfully.
=== LAB 9 SMOKE TEST COMPLETED ===
```

**Reflection question:**
_For one relationship in your capstone model, state the cardinality, the owning side, where the FK/join table lives, and why you chose that fetch and cascade setting._

Your answer:
For the `Department`–`Employee` relationship, the cardinality is One-to-Many (`Department` to `Employee`). `Employee` is the owning side because it holds the foreign key column `department_id` in the `employees` table. `FetchType.LAZY` is used to avoid loading all employees whenever a `Department` is fetched, and targeted cascades (`PERSIST`, `MERGE`) with `orphanRemoval = true` keep owned employee records consistent with their department.

---

## Self-Check

- [x] All Week 9 work on the `week9` branch (project at branch root, no `week9/` folder)
- [x] This file completed and renamed `answers.md`
- [x] Repository link pasted into Moodle (no files uploaded)
