# Spring Demo Product API

A Spring Boot REST API for managing products with MySQL persistence and Bean Validation.

## Requirements

- Java 21 or newer
- Maven
- MySQL

## Database configuration

Create a MySQL database named `items`. The application uses the `root` username and reads its password from the `DB_PASSWORD` environment variable.

In PowerShell, set the password and start the application:

```powershell
$env:DB_PASSWORD = "your-mysql-password"
mvn spring-boot:run
```

The API runs at `http://localhost:8080` by default. Hibernate updates the `items` table schema at startup.

## Product endpoints

All endpoints use the `/products` path.

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/products` | Create a product |
| `GET` | `/products` | List all products |
| `GET` | `/products/{id}` | Get a product |
| `PUT` | `/products/{id}` | Replace a product |
| `PATCH` | `/products/{id}` | Update selected product fields |
| `DELETE` | `/products/{id}` | Delete a product |

A product uses `name`, `qty`, and `price`. Example create request:

```json
{
  "name": "Mouse",
  "qty": 4,
  "price": 19.99
}
```

PUT requires all product fields. PATCH accepts one or more fields, for example:

```json
{
  "qty": 5
}
```

Validation requires a nonblank name, a nonnegative quantity, and a nonnegative price. Product IDs must be positive. Invalid requests return HTTP 400 with validation details.

## Run validation tests

```powershell
mvn -Dtest=ProductControllerValidationTests test
```