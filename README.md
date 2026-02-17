# JSON Group By and Sort By Operators

A Spring Boot REST API application that manages JSON dataset records with dynamic group-by and sort-by query capabilities.

## Tech Stack

- **Java 17+**
- **Spring Boot 3.4.3**
- **Spring Data JPA** with Hibernate
- **PostgreSQL** (production) / **H2** (tests)
- **JUnit 5** + **Mockito** for testing
- **Gradle 8.14** build tool

## Prerequisites

- Java 17 or higher
- PostgreSQL running on `localhost:5432`
- A database named `json_groupby_db`

### Database Setup

```bash
# Connect to PostgreSQL and create the database
psql -U postgres
CREATE DATABASE json_groupby_db;
\q
```

## How to Run

```bash
# Clone the repository
git clone https://github.com/Muskan244/JSON-GroupBy-SortBy.git
cd json-groupby-sortby

# Build the project
./gradlew build

# Run the application
./gradlew bootRun
```

The application starts at `http://localhost:8080`.

### Configuration

Update `src/main/resources/application.properties` if your PostgreSQL credentials differ:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/json_groupby_db
spring.datasource.username=postgres
spring.datasource.password=postgres
```

## API Documentation

### 1. Insert Record

Insert a JSON record into a named dataset.

**Endpoint:** `POST /api/dataset/{datasetName}/record`

**Request Body:** Any valid JSON object.

```bash
curl -X POST http://localhost:8080/api/dataset/employee_dataset/record \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "name": "muskan",
    "age": 20,
    "department": "Engineering"
  }'
```

**Response (201 Created):**
```json
{
  "message": "Record added successfully",
  "dataset": "employee_dataset",
  "recordId": 1
}
```

### 2. Query Dataset with Group-By

Group records by any field in the JSON data.

**Endpoint:** `GET /api/dataset/{datasetName}/query?groupBy={fieldName}`

```bash
curl "http://localhost:8080/api/dataset/employee_dataset/query?groupBy=department"
```

**Response (200 OK):**
```json
{
  "groupedRecords": {
    "Engineering": [
      { "id": 1, "name": "muskan", "age": 20, "department": "Engineering" },
      { "id": 2, "name": "aditi", "age": 25, "department": "Engineering" }
    ],
    "Marketing": [
      { "id": 3, "name": "priya", "age": 28, "department": "Marketing" }
    ]
  }
}
```

### 3. Query Dataset with Sort-By

Sort records by any field, with ascending or descending order.

**Endpoint:** `GET /api/dataset/{datasetName}/query?sortBy={fieldName}&order={asc|desc}`

```bash
curl "http://localhost:8080/api/dataset/employee_dataset/query?sortBy=age&order=asc"
```

**Response (200 OK):**
```json
{
  "sortedRecords": [
    { "id": 2, "name": "muskan", "age": 20, "department": "Engineering" },
    { "id": 3, "name": "aditi", "age": 25, "department": "Marketing" },
    { "id": 1, "name": "priya", "age": 28, "department": "Engineering" }
  ]
}
```

### 4. Query Dataset (No Parameters)

Returns all records in the dataset.

```bash
curl "http://localhost:8080/api/dataset/employee_dataset/query"
```

**Response (200 OK):**
```json
{
  "records": [
    { "id": 1, "name": "muskan", "age": 20, "department": "Engineering" },
    ...
  ]
}
```

## Error Handling

| Status Code | Scenario |
|---|---|
| `400 Bad Request` | Empty request body, invalid JSON, non-existent field in groupBy/sortBy |
| `404 Not Found` | Dataset does not exist or has no records |
| `500 Internal Server Error` | Unexpected server errors |

**Error Response Format:**
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Field 'salary' does not exist in any record of this dataset",
  "timestamp": "2026-02-17T01:00:00"
}
```

## Running Tests

```bash
# Run all tests
./gradlew test

# View test report
open build/reports/tests/test/index.html
```

### Test Coverage

- **DatasetServiceTest** (Unit Tests with Mockito)
  - Insert record: valid record, empty body, null body, record without id
  - Group-by: by department, non-existent field
  - Sort-by: ascending, descending, by string field, non-existent field
  - Edge cases: non-existent dataset, no query params

- **DatasetControllerTest** (Integration Tests with MockMvc)
  - POST endpoint: 201 success, 400 invalid JSON, 400 empty body
  - GET endpoint: grouped records, sorted records, 404 dataset not found, 400 invalid field
