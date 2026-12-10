# Smart Queue API

A simple and clean REST API built to manage customer queues in a small service center.

## Technologies Used
* **Java 21**
* **Spring Boot 3** (Spring Web, Spring Data JPA, Validation)
* **Gradle (Groovy DSL)**
* **H2 Database** (File-based SQL database)
* **Lombok**

## Database
This project uses a file-based **H2 Database** (`./data/smartqueuedb`), so no external database installation is required. When the application starts, the `customers` table is automatically created, and data is persisted locally.
* **H2 Console:** `http://localhost:8080/h2-console`
    * **JDBC URL:** `jdbc:h2:file:./data/smartqueuedb`
    * **Username:** `sa`
    * **Password:** *(leave empty)*

## API Endpoints

| Method | Endpoint | Description | Request Body Example |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/queue` | Adds a new customer to the queue with status `Waiting`. | `{"name": "John Doe"}` |
| `GET` | `/api/queue` | Returns a list of all currently `Waiting` customers in order. | - |
| `GET` | `/api/queue/{id}` | Shows the customer's status and current position in the queue. | - |
| `POST` | `/api/queue/next` | Marks the current `Serving` customer as `Completed` and moves the next `Waiting` customer to `Serving`. | - |
| `DELETE` | `/api/queue/{id}` | Removes a customer from the queue. | - |

## How to Run the Project

1. Clone the repository:
   ```bash
   git clone <your-repository-url>
   cd smart-queue-api
   ```
2. Run the application using the Gradle wrapper:
    * **macOS / Linux:**
      ```bash
      ./gradlew bootRun
      ```
    * **Windows:**
      ```bash
      gradlew.bat bootRun
      ```
3. The API will start at `http://localhost:8080`.

## Concurrency Solution for `/next`
If two operators call `POST /api/queue/next` at the exact same time, a race condition could occur where both requests read the same `Waiting` customer and call them twice.

To prevent this, **Pessimistic Locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)`)** combined with Spring's **`@Transactional`** is used on the repository query (`findFirstByStatusOrderByCreatedAtAscIdAsc`). When the first request selects the next `Waiting` customer, the database locks that row (`SELECT ... FOR UPDATE`). The second concurrent request must wait until the first transaction finishes updating the customer's status to `Serving`, ensuring each customer is called only once.
