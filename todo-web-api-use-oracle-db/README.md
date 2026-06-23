# Todo Web API with PostgreSQL Database

This application is developed using Spring Boot REST APIs to manage Todo items with a PostgreSQL database integrated through JPA. It leverages PostgreSQL SQL features and data types, for instance, varchar. The app connects to Azure Database for PostgreSQL.

The app uses:
- CRUD operations for Todo items
- Spring Data JPA with PostgreSQL database
- Custom SQL queries using PostgreSQL features
- PostgreSQL data types and functions
- RESTful API endpoints

## Prerequisites

- Java 17 or higher
- Maven 3.8 or higher
- Docker (for running a PostgreSQL database container)
- Postman or any API testing tool (optional)

## Technology Stack

- Spring Boot 3.2.4
- Spring Data JPA
- Azure Database for PostgreSQL
- Project Lombok
- Maven

## Getting Started

### 1. Setting up PostgreSQL Database with Docker

Run the following command to start a PostgreSQL container:

```bash
docker run -d --name postgres \
  -p 5432:5432 \
  -e POSTGRES_PASSWORD=postgres \
  postgres:latest
```

You can check if the database is ready by running:

```bash
docker logs postgres | grep "database system is ready to accept connections"
```

When you see the "database system is ready to accept connections" message, the database is initialized and ready.

### 2. Clone the repository

```bash
git clone <repository-url>
cd todo-web-api-use-oracle-db
```

### 3. Build and run the application

Once the PostgreSQL database is ready, you can build and run the application:

```bash
mvn clean spring-boot:run
```

The application will automatically:
1. Connect to the PostgreSQL database
2. Create the necessary tables using the schema.sql file (via Spring Boot's automatic schema initialization)
3. Insert sample data using the data.sql file (via Spring Boot's automatic data initialization)
4. Start the web server on port 8080

### 4. Access Sample Requests

### Get All Todos

```bash
curl -X GET http://localhost:8080/api/todos
```

### Create a Todo Item

```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn GitHub Copilot App Modernzation for Java",
    "description": "Get started today https://aka.ms/AM4Jgetstarted",
    "priority": 1,
    "dueDate": "2025-6-18T23:59:59"
  }'
```

## API Endpoints

| Method | URL                                | Description                                    |
|--------|----------------------------------- |------------------------------------------------|
| GET    | /api/todos                         | Get all todo items                             |
| GET    | /api/todos/{id}                    | Get a specific todo item by ID                 |
| POST   | /api/todos                         | Create a new todo item                         |
| PUT    | /api/todos/{id}                    | Update a todo item                             |
| DELETE | /api/todos/{id}                    | Delete a todo item                             |
| GET    | /api/todos/completed?completed=true| Get completed or incomplete todos              |
| GET    | /api/todos/high-priority?minPriority=5 | Get todos with priority >= minPriority    |
| GET    | /api/todos/search?keyword=project  | Search todos by keyword                        |
| GET    | /api/todos/top-priority            | Get top priority tasks                         |
| GET    | /api/todos/overdue                 | Get overdue tasks                              |
| PUT    | /api/todos/update-priority         | Update priority for tasks before cutoff date   |
| GET    | /api/todos/pg-search?term=demo     | Search using PostgreSQL string functions       |
| GET    | /api/todos/pg-demo                 | Demonstrate PostgreSQL query features          |
| POST   | /api/todos/run-pg-operations       | Run PostgreSQL database operations             |

## PostgreSQL Features

This sample uses several PostgreSQL features:

1. PostgreSQL data types (varchar)
2. PostgreSQL date functions (NOW, CURRENT_TIMESTAMP)
3. PostgreSQL string functions (SUBSTR, STRPOS)
4. PostgreSQL SQL syntax (LIMIT)
5. PL/pgSQL DO blocks for complex operations

## Migrate form Oracle DB to PostgreSQL

## Migration Prerequisites

- [Visual Studio Code](https://code.visualstudio.com/download)
- [VS Code extension: GitHub Copilot app modernization for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.migrate-java-to-azure)

## Migration Steps

1. Open current sample in Visual Studio Code.
1. Click `GitHub Copilot app modernization for Java`.
   > ![click-extension](./images/click-extension.png)
1. Find `Oracle to PostgreSQL`.
1. Click `Run formula`.
   > ![click-run-formula](./images/click-run-formula.png)
1. GitHub Copilot makes a plan for migrating this sample.
   > ![list-the-steps](./images/list-the-steps.png)
1. Click `Confirm` or `Continue` in the GitHub Copilot chat window if necessary, until the whole migration process finishes.
1. If everything goes well, it will finish migration work and give a summary file.
1. Click `keep` to save the changes.
   > ![click-keep-to-save-changes](./images/click-keep-to-save-changes.png)
