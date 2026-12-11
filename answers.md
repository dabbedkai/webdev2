# WEBDEV2 — Week 10 Lab Answers

Name: Kaizer David R. Palabay
Student ID: 2510997
GitHub repo: https://github.com/kaizer/webdev2
Date submitted: December 11, 2026

---

## Task 1 — URL Design & Controller Skeleton

**URL design table (method, path, expected status codes):**

| HTTP Method | URL Path | Expected Status Codes |
|---|---|---|
| GET | `/api/resources` | `200` |
| GET | `/api/resources/{id}` | `200`, `404` |
| POST | `/api/resources` | `201`, `400` |
| PUT | `/api/resources/{id}` | `200`, `404`, `400` |
| PATCH | `/api/resources/{id}` | `200`, `404`, `400` |
| DELETE | `/api/resources/{id}` | `204`, `404` |

**Controller skeleton code:**
```java
package com.webdev2.controller;

import com.webdev2.dto.CreateResourceRequest;
import com.webdev2.dto.ResourceResponseDTO;
import com.webdev2.dto.UpdateResourceRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    @GetMapping
    public ResponseEntity<List<ResourceResponseDTO>> getAll() {
        return null;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResourceResponseDTO> getById(@PathVariable Long id) {
        return null;
    }

    @PostMapping
    public ResponseEntity<ResourceResponseDTO> create(@RequestBody CreateResourceRequest request) {
        return null;
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResourceResponseDTO> update(@PathVariable Long id, @RequestBody UpdateResourceRequest request) {
        return null;
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ResourceResponseDTO> patch(@PathVariable Long id, @RequestBody UpdateResourceRequest request) {
        return null;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return null;
    }
}
```

**Evidence (screenshot filename or curl output):**
```http
GET http://localhost:8083/api/resources
HTTP/1.1 200 OK
Content-Type: application/json

[]
```

**Reflection question:**
_Why do REST URLs use plural nouns (`/api/students`) rather than verb phrases (`/api/getStudents`), and what role does the HTTP method play?_

Your answer:
REST URLs represent resources rather than actions, so using plural nouns (`/api/resources`) establishes a consistent, resource-oriented hierarchy for both collections and individual items (`/api/resources/{id}`). The HTTP method (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) defines the operation being performed on that resource, keeping URLs uniform and semantic.

---

## Task 2 — GET Endpoints — List & Get by ID

**Approach / explanation:**
`ResourceController` implements `GET /api/resources` to return the full collection as `List<ResourceResponseDTO>` with `200 OK`, and `GET /api/resources/{id}` to look up a single resource and return `200 OK` if found or `404 Not Found` if missing. Using `ResourceResponseDTO` separates the public API contract from internal persistence models so only intended fields are serialized.

**`YourResourceDTO` class code:**
```java
package com.webdev2.dto;

public class ResourceResponseDTO {

    private Long id;
    private String name;
    private String description;

    public ResourceResponseDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
```

**`toDTO()` mapping method code:**
```java
public ResourceResponseDTO toDTO(Long id, String name, String description) {
    return new ResourceResponseDTO(id, name, description);
}
```

**Evidence (screenshot filename or curl/Postman output):**
```http
GET http://localhost:8083/api/resources
HTTP/1.1 200 OK
[]

GET http://localhost:8083/api/resources/1
HTTP/1.1 200 OK
{"id":1,"name":"Week 10 Item","description":"Initial resource"}

GET http://localhost:8083/api/resources/999
HTTP/1.1 404 Not Found
```

**Reflection question:**
_What would go wrong if you returned the JPA entity directly from `@GetMapping("/{id}")` instead of a DTO?_

Your answer:
Returning a JPA entity directly exposes internal database columns, couples the external API contract to schema changes, and can cause Jackson serialization failures such as `LazyInitializationException` on uninitialized lazy associations or infinite recursion across bidirectional relationships.

---

## Task 3 — POST Endpoint — Create with 201 + Location

**Approach / explanation:**
`CreateResourceRequest` validates incoming request payloads using `@NotBlank` on `name` before creating the resource. When valid, the `@PostMapping` handler delegates creation, builds a `Location` URI pointing to `/api/resources/{id}` via `ServletUriComponentsBuilder`, and returns `201 Created` along with the `ResourceResponseDTO` body.

**`CreateYourResourceRequest` class code:**
```java
package com.webdev2.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateResourceRequest {

    @NotBlank(message = "Name cannot be blank")
    private String name;

    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
```

**Controller `create()` method code:**
```java
@PostMapping
public ResponseEntity<ResourceResponseDTO> create(@Valid @RequestBody CreateResourceRequest request) {
    ResourceResponseDTO created = resourceService.create(request);
    URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
    return ResponseEntity.created(location).body(created);
}
```

**Evidence (screenshot filename or curl/Postman output):**
```http
POST http://localhost:8083/api/resources
Content-Type: application/json

{"name":"Week 10 Item","description":"Initial resource"}

HTTP/1.1 201 Created
Location: http://localhost:8083/api/resources/1
{"id":1,"name":"Week 10 Item","description":"Initial resource"}
```

**Reflection question:**
_Why does the REST contract specify `201 Created` for a successful POST rather than `200 OK`, and why is the `Location` header useful to include?_

Your answer:
`201 Created` explicitly signals that a new resource was created on the server as a result of the request rather than simply returning a generic success code (`200 OK`). Including the `Location` header tells the client the exact URI of the newly created resource so it can immediately retrieve or manipulate it.

---

## Task 4 — PUT, PATCH & DELETE

**Approach / explanation:**
`PUT` performs a full replacement of the resource's fields (`200 OK` if found, `404 Not Found` otherwise), while `PATCH` updates only non-null fields provided in the payload and leaves omitted fields intact. `DELETE` removes the resource and returns `204 No Content` on first deletion, and `404 Not Found` if called again on the already-deleted ID.

**`UpdateYourResourceRequest` class code:**
```java
package com.webdev2.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateResourceRequest {

    @NotBlank(message = "Name cannot be blank")
    private String name;

    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
```

**Controller code for PUT, PATCH, DELETE:**
```java
@PutMapping("/{id}")
public ResponseEntity<ResourceResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateResourceRequest request) {
    return resourceService.update(id, request)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}

@PatchMapping("/{id}")
public ResponseEntity<ResourceResponseDTO> patch(@PathVariable Long id, @RequestBody UpdateResourceRequest request) {
    return resourceService.patch(id, request)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable Long id) {
    return resourceService.delete(id)
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
}
```

**Evidence (screenshot filename or curl/Postman output):**
```http
PUT http://localhost:8083/api/resources/1 -> 200 OK
PATCH http://localhost:8083/api/resources/1 -> 200 OK (only description updated, name preserved)
DELETE http://localhost:8083/api/resources/1 -> 204 No Content
DELETE http://localhost:8083/api/resources/1 -> 404 Not Found
```

**Reflection question:**
_What is the difference between `PUT` and `PATCH` in terms of what the client sends, and what must the service-layer `patch()` method do differently from `update()`?_

Your answer:
`PUT` expects the client to send a complete representation of the resource to replace the existing one, whereas `PATCH` sends a partial payload containing only the fields to be modified. In the service layer, `update()` overwrites all updatable fields unconditionally, while `patch()` checks each incoming field for `null` so omitted fields keep their existing values.

---

## Task 5 — Full DTO Layer Audit + Capstone Milestone 3

**DTO class list (names only — confirm no entity class names appear):**
- `CreateResourceRequest`
- `UpdateResourceRequest`
- `ResourceResponseDTO`

**409 Conflict scenario:**
Attempting to create a resource with a duplicate unique `name` that already exists triggers a `409 Conflict` response.

Request:
```http
POST /api/resources
Content-Type: application/json

{
  "name": "Week 10 Item",
  "description": "Duplicate resource name"
}
```

Response:
```http
HTTP/1.1 409 Conflict
{
  "message": "Resource with name 'Week 10 Item' already exists"
}
```

**Capstone Milestone 3 smoke-check evidence:**
Verified via `Invoke-WebRequest` against `http://localhost:8083/api/resources`:

- [x] `POST` → `201`
- [x] `GET /{new-id}` → `200`
- [x] `PUT /{id}` → `200`
- [x] `PATCH /{id}` → `200` (other fields unchanged)
- [x] `DELETE /{id}` → `204`
- [x] `GET /{deleted-id}` → `404`

**Reflection question:**
_For one endpoint in your capstone API, state: the method, the URL, what status code it returns on success, what status code it returns when the resource is not found, and why there is no JPA entity in the controller method signature._

Your answer:
For `GET /api/resources/{id}`, the HTTP method is `GET`, the URL is `/api/resources/{id}`, it returns `200 OK` on success, and it returns `404 Not Found` when no resource exists for that ID. No JPA entity appears in the controller method signature because DTOs (`ResourceResponseDTO`, `CreateResourceRequest`, `UpdateResourceRequest`) isolate the HTTP API boundary from internal persistence structures.

---

## Self-Check

- [x] All Week 10 work on the `week10` branch (project at branch root, no `week10/` folder)
- [x] This file completed and renamed `answers.md`
- [x] No JPA entity class appears in any controller method signature
- [x] Repository link pasted into Moodle (no files uploaded)
