# projectgate-server

Reference GraphQL server for the [`projectgate`](../projectgate) front-end.
Built with **Spring Boot 4 / Java 26**, **Spring for GraphQL**, and **Spring Data
JPA** on **PostgreSQL**.

The GraphQL API is served at **`http://localhost:8080/projects`**.

## Prerequisites

- Java 26
- A reachable PostgreSQL instance
- Maven is **not** required globally — use the bundled wrapper (`./mvnw`)

## 1. Database

Create a database/user (defaults the app expects):

```sql
CREATE DATABASE projectgate;
CREATE USER projectgate WITH PASSWORD 'projectgate';
GRANT ALL PRIVILEGES ON DATABASE projectgate TO projectgate;
```

The `projects` table is created automatically on startup from
[`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql)
(idempotent `CREATE TABLE IF NOT EXISTS`). You can also run it by hand:

```bash
psql -h localhost -U projectgate -d projectgate -f src/main/resources/db/schema.sql
```

Optional demo rows: [`src/main/resources/db/seed.sql`](src/main/resources/db/seed.sql).

## 2. Configure the connection (optional)

Connection details are configurable via environment variables, with local
defaults baked into `application.properties`:

| Variable            | Default                                            |
|---------------------|----------------------------------------------------|
| `POSTGRES_URL`      | `jdbc:postgresql://localhost:5432/projectgate`     |
| `POSTGRES_USER`     | `projectgate`                                       |
| `POSTGRES_PASSWORD` | `projectgate`                                       |

## 3. Run

```bash
# macOS/Linux
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

Then:

- GraphQL endpoint: `http://localhost:8080/projects`
- GraphiQL playground (dev): `http://localhost:8080/graphiql`

Build a runnable jar instead:

```bash
./mvnw clean package
java -jar target/projectgate-server-0.0.1-SNAPSHOT.jar
```

## CORS

The Vite dev-server origin (`http://localhost:5173`) is allowed for `/projects`.
The policy lives in
[`WebConfig`](src/main/java/com/projectgate/server/config/WebConfig.java)
and is configurable via the `app.cors.allowed-origin` property.

## GraphQL schema

See [`src/main/resources/graphql/schema.graphqls`](src/main/resources/graphql/schema.graphqls).
It matches the operations the front-end's data layer
(`projectgate/src/crud-dashboard/data/projects.ts`) sends:

- `projects(pagination, sort, filter): ProjectsPage!`
- `project(id): Project`
- `createProject(input): Project!`
- `updateProject(id, input): Project!`
- `deleteProject(id): Boolean`

Pagination, sorting, and filtering are applied server-side (Spring Data
`Pageable` / `Sort` / `Specification`); the `filter` operators mirror the MUI
DataGrid (`contains`, `equals`, `startsWith`, `endsWith`, `>`, `<`).
