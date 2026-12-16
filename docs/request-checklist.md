# Request checklist (Postman / curl)

Base URL: `http://localhost:8080`

Assumes skills `1=Java`, `2=Spring Boot`, `3=React`, `4=PostgreSQL` exist.

## Developer

1. `POST /api/v1/developers` — create developer with skills `[1,2]` → `201`
2. `POST /api/v1/developers` with same email → `409`
3. `GET /api/v1/developers` → `200`, list
4. `GET /api/v1/developers/{id}` → `200`
5. `GET /api/v1/developers/999` → `404`
6. `GET /api/v1/developers/search?skill=Java` → `200`, match
7. `GET /api/v1/developers/search?skill=Cobol` → `200`, `[]`
8. `PUT /api/v1/developers/{id}` — full body with `skillIds: [2,3]` → `200`
9. `PATCH /api/v1/developers/{id}` — `{"name": "New Name"}` → `200`, other fields unchanged
10. `PATCH /api/v1/developers/{id}` — another developer's email → `409`
11. `PUT /api/v1/developers/{id}` — `skillIds: [99]` → `404`

## Project

1. `POST /api/v1/projects` — ownerId of existing developer, techStackIds `[1,2]` → `201`
2. `POST /api/v1/projects` — unknown ownerId `999` → `404`
3. `GET /api/v1/projects` → `200`, list
4. `GET /api/v1/projects/{id}` → `200`
5. `GET /api/v1/projects/999` → `404`
6. `GET /api/v1/projects/search?skill=Java` → `200`, match
7. `GET /api/v1/projects/search?skill=Cobol` → `200`, `[]`
8. `GET /api/v1/projects/developers/{developerId}` → `200`, projects owned or joined
9. `GET /api/v1/projects/developers/999` → `404`
10. `PUT /api/v1/projects/{id}` — full body → `200`
11. `PATCH /api/v1/projects/{id}` — `{"projectTitle": "New Title"}` → `200`, other fields unchanged
12. `PATCH /api/v1/projects/{id}` — unknown ownerId → `404`

## Persistence check

Restart the app, then `GET /api/v1/developers/{id}` and `GET /api/v1/projects/{id}`
and confirm the saved values are still there.
