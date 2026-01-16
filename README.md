# Tyme Notification Service

A high-performance notification orchestrator built with **Java 21**, **Spring Boot 3**, and **PostgreSQL**. This service leverages **Virtual Threads** (Project Loom) and the **Strategy Design Pattern** to provide a scalable, non-blocking delivery system.

---

## Prerequisites
* **Java 21**
* **Maven 3.9+**
* **Docker Desktop** (Running, for Testcontainers)

---


## Business Rules
* **Support multiple notification channels**: Including Email and SMS.
* **Preference-based selection**: Selects the appropriate channel based on user preferences (e.g., if a user enables Email, the system uses Email).
* **3rd Party Integration Assumption**: Email and SMS providers will be available via 3rd party providers, so actual delivery code for those channels is not required.
* **Concurrency**: Uses **Java 21 Virtual Threads** to handle multiple notification requests efficiently without blocking.
* **Validation**: Ensures users have the necessary contact info (Email/Phone) for their chosen channel; otherwise, it triggers a `NotificationException`.
---

## Technical Architecture

The service uses a Strategy Map to resolve providers at runtime and executes the I/O-heavy "send" operation within a lightweight Virtual Thread.


---

## How to Run

### 1. Start PostgreSQL
Run the provisioning script to start the Docker container:
```
chmod +x setup-db.sh
./setup-db.sh
```

### 2. Run the Application
```
mvn spring-boot:run
```


### 2. Test the API
```
curl -X POST http://localhost:8080/api/v1/notifications/send \
     -H "Content-Type: application/json" \
     -d '{
           "userId": "550e8400-e29b-41d4-a716-446655440000",
           "message": "Hello from Tyme Notification Service!"
         }'
```

---
## Running Tests

```
mvn test
```

## API Response Codes

| Status | Code | Description |
| :--- | :--- | :--- |
| **202 Accepted** | `SUCCESS` | Request validated and handed off to a Virtual Thread for delivery. |
| **400 Bad Request** | `BAD_REQUEST` | Validation failed (missing fields) or user lacks contact info (e.g., missing Email). |
| **404 Not Found** | `NOT_FOUND` | The provided `userId` does not exist in the PostgreSQL database. |
| **500 Internal Error** | `INTERNAL_SERVER_ERROR` | Unexpected server failure or database connectivity issues. |
