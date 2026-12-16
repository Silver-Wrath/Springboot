# DevConnect API — Spring Boot Lab 01 (Group A)

Completed Developer and Project modules for the DevConnect API.

- Group: **A**
- Starter repository: https://github.com/ayushsharmasst/DevConnect-2
- Main package: `com.devconnect.DevConnect`

## What was done

**Developer module**

- `GET /api/v1/developers` — list all developers
- `GET /api/v1/developers/{id}` — get one developer
- `GET /api/v1/developers/search?skill=Java` — developers who have a skill (case-insensitive)
- `POST /api/v1/developers` — create a developer
- `PUT /api/v1/developers/{id}` — full update
- `PATCH /api/v1/developers/{id}` — partial update

**Project module**

- `GET /api/v1/projects` — list all projects
- `GET /api/v1/projects/{id}` — get one project
- `GET /api/v1/projects/search?skill=Java` — projects whose tech stack has a skill (case-insensitive)
- `GET /api/v1/projects/developers/{id}` — projects for a developer (owned or member)
- `POST /api/v1/projects` — create a project
- `PUT /api/v1/projects/{id}` — full update
- `PATCH /api/v1/projects/{id}` — partial update

All controller endpoints use request/response DTOs, not entities. Mapping happens
in the service layer (the `from(...)` methods on the response DTOs). Repositories
work on entities only.

## DTO contracts

### Developer

`CreateDeveloperRequestDTO` (POST)
| Field | Type | Notes |
|---|---|---|
| name | string | required, 2–100 chars |
| email | string | required, unique |
| phoneNumber | string | required, unique, E.164 like `+919876543210` |
| bio | string | required, max 2000 |
| githubUrl | string | optional, must be a URL |
| linkedInUrl | string | optional, must be a URL |
| yearsOfExperience | number | required, 0–60 |
| skillIds | number[] | optional, IDs of existing skills |

`UpdateDeveloperRequestDTO` (PUT): same fields as create. `skillIds` replaces the
skill list; if it is omitted the skills are cleared.

`PatchDeveloperRequestDTO` (PATCH): same fields, all optional. **Omitted or
`null` fields stay unchanged.** `skillIds`, when present, replaces the list.

`DeveloperResponseDTO`
| Field | Type | Notes |
|---|---|---|
| id | number | |
| name, email, phoneNumber, bio | string | |
| githubUrl, linkedinUrl | string | may be null |
| yearsOfExperience | number | |
| skills | string[] | skill names, sorted |
| activeProjectCount | number | distinct projects owned or joined |
| createdAt, updatedAt | timestamp | server-managed |

### Project

`CreateProjectRequestDTO` (POST)
| Field | Type | Notes |
|---|---|---|
| projectTitle | string | required, max 150 |
| description | string | required, max 2000 |
| ownerId | number | required, ID of an existing developer |
| githubUrl | string | optional, must be a URL |
| techStackIds | number[] | optional, IDs of existing skills |

`UpdateProjectRequestDTO` (PUT): same fields as create. `techStackIds` replaces
the tech stack; if it is omitted the tech stack is cleared.

`PatchProjectRequestDTO` (PATCH): same fields, all optional. **Omitted or `null`
fields stay unchanged.** `techStackIds`, when present, replaces the list.

`ProjectResponseDTO`
| Field | Type | Notes |
|---|---|---|
| projectId | number | |
| projectTitle, description | string | |
| ownerId | number | |
| ownerName | string | ID/name summary instead of nested entity |
| techStack | string[] | skill names, sorted |
| githubUrl | string | may be null |
| memberCount | number | |
| createdAt | timestamp | server-managed |

## Status codes

- `200` on successful GET, PUT and PATCH
- `201` on successful POST
- `404` when a developer, project or skill ID does not exist
- `409` when a developer is created or updated with an email or phone number
  that another developer already uses
- `400` when request validation fails
- Empty search results and empty lists return `200` with `[]`

## Setup

1. Install Java 17+ and PostgreSQL. Create a database and user:

   ```sql
   CREATE USER devconnect_a WITH PASSWORD 'your_password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```

2. Set these environment variables (no credentials are stored in the repo):

   | Variable | Default |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://localhost:5432/devconnecta` |
   | `DB_USERNAME` | `devconnect_a` |
   | `DB_PASSWORD` | empty |

3. Start the app:

   ```bash
   ./mvnw spring-boot:run
   ```

4. Optional: add a few skills so you can test `skillIds` and `techStackIds`.
   There is no Skill module in this lab, so insert them with SQL, for example:

   ```sql
   INSERT INTO skills (name, category) VALUES
     ('Java', 'Backend'),
     ('Spring Boot', 'Backend'),
     ('React', 'Frontend'),
     ('PostgreSQL', 'Database');
   ```

   Table `skills` is created by Hibernate on first start (`ddl-auto=update`).
   See `docs/seed_skills.sql` for the same sample data.

## Checks performed

Tested with curl against PostgreSQL 17 (fresh database, app restarted in
between):

- Created two developers, listed them, fetched one by ID (`201`, `200`).
- Duplicate email on create returned `409`.
- `GET /developers/search?skill=java` returned the matching developer;
  `skill=Cobol` returned `200` with `[]`.
- Unknown developer ID returned `404` for GET and PUT.
- PUT replaced all fields and the skill list; PATCH with only `name` changed
  only `name` and left bio, phone, skills and years of experience unchanged.
- PATCH/PUT with another developer's email or phone returned `409`.
- Unknown skill ID in `skillIds` returned `404`.
- Created a project for an existing owner (`201`), listed it, fetched it,
  searched by skill (match and non-match), and fetched projects by developer ID.
- `GET /projects/developers/{id}` returned the project for the owner and also
  for a developer added as a project member (checked with a `project_members`
  row), with no duplicates.
- PUT replaced project fields; PATCH with only `projectTitle` left description,
  owner and tech stack unchanged.
- Unknown project ID or owner ID returned `404`.
- Restarted the app and confirmed the saved data was still in the database.
- Response JSON contains only DTO fields; no nested entity graphs or cycles.

The same requests are in `docs/DevConnect.postman_collection.json`
(also available as a plain checklist in `docs/request-checklist.md`).

## Not done / notes

- Bean validation, global exception handling, authentication and pagination
  were not required for this lab. Missing resources return the default Spring
  error JSON with `404`, and duplicates return default error JSON with `409`.
- There is no Skill create endpoint in the starter, so skills must be seeded
  with SQL as shown above.
- PATCH does not support clearing a nullable field (like `githubUrl`) to null;
  sending `null` or omitting the field keeps the current value.
