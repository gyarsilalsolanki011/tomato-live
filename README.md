# 🍅 Tomato Live – Order Dispatch & Live Tracking Backend

A real-time food delivery backend application built using **Java, Spring Boot, MySQL, and Redis**. The application provides intelligent order dispatching, automatic rider assignment, real-time location tracking, ETA calculation, and secure payment webhook processing.

The system is designed to efficiently manage high-volume food delivery operations while ensuring reliable order assignment, rider capacity management, and concurrent request handling.

[![Visit Tomato Live](https://img.shields.io/badge/Visit-TomatoLive-E23744?style=for-the-badge&logo=tomato&logoColor=white)](https://tomatolive-0kz3.onrender.com)

<br>

<a name="features"></a>
## ✨ Features

- 👤 **User Management** – Manage customers, restaurant owners, riders, and administrators with role-based access control.
- 🔐 **Authentication & Security** – JWT-based authentication, Spring Security, and password encryption.
- 🛒 **Order Management** – Create orders, manage order details, and track order status throughout the delivery lifecycle.
- 🚴 **Smart Rider Assignment** – Automatically assign the nearest available rider based on location and availability.
- 📍 **Real-Time Location Tracking** – Track rider locations and provide live delivery updates using Server-Sent Events (SSE).
- ⚡ **Intelligent Dispatch Engine** – Asynchronous order dispatching with automatic rider selection and offer expiration.
- 🔄 **Order State Machine** – Manage valid order transitions: PLACED → ACCEPTED → READY → PICKED_UP → DELIVERED, including cancellation.
- 📦 **Rider Capacity Management** – Prevent riders from receiving orders beyond their delivery capacity.
- 🗺️ **Geospatial Search** – Use Redis GEO to efficiently identify nearby available riders.
- ⏱️ **ETA Calculation** – Estimate delivery time using rider location and remaining delivery distance.
- 💳 **Payment Webhooks** – Secure payment processing with HMAC-SHA256 signature verification and duplicate event prevention.
- 🔁 **Idempotency** – Prevent duplicate order creation and payment processing.
- 🛡️ **Concurrency Management** – Database transactions and locking to prevent duplicate assignments and rider capacity violations.
- 📄 **API Documentation** – Interactive Swagger/OpenAPI documentation.
- 🐳 **Docker Support** – Containerized application for simplified deployment.

<br>

<a name="system-architecture"></a>
## 🏗️ System Architecture

The application follows a **Modular Monolithic Architecture**, separating business logic into independent modules.

```text
                    CLIENT APPLICATIONS
                            |
                            |
                      SPRING BOOT API
                            |
             +--------------+--------------+
             |              |              |
          Auth API       Order API      Rider API
             |              |              |
             +--------------+--------------+
                            |
                       SERVICE LAYER
                            |
       +--------------------+--------------------+
       |                    |                    |
   AuthService         OrderService         RiderService
                            |
                      DispatchService
                            |
                 +----------+----------+
                 |                     |
                MySQL                Redis
                 |                     |
          Persistent Data       Rider Locations
                                 Geospatial Search
                                 Dispatch Events
                 |
           Transaction Management
                 |
          Concurrent Assignment
                 |
           SSE Live Tracking
```
<br>

<a name="api-endpoints"></a>
## 🔗 API Endpoints

### 🌍 Authentication Collection

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user. |
| POST | `/api/auth/login` | Authenticate and retrieve JWT token. |

### 🛒 Order Collection

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Create a new customer order. |
| GET | `/api/orders/{id}` | Retrieve order details by ID. |
| POST | `/api/orders/{id}/status` | Update order status. |
| GET | `/api/orders/{id}/track` | Subscribe to real-time order tracking using SSE. |

### 🚴 Rider Collection

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/riders/{id}/location` | Update rider's current location. |
| GET | `/api/riders/{id}/offers` | Retrieve available delivery offers. |
| POST | `/api/riders/{id}/offers/{offerId}/accept` | Accept a delivery offer. |

### ⚡ Dispatch Collection

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders/{id}/dispatch` | Trigger order dispatch, if exposed separately. |
| GET | `/api/dispatch/offers/{id}` | Retrieve dispatch offer details, if exposed separately. |

### 💳 Payment Collection

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payments/webhook` | Receive and verify payment provider webhooks. |

**Note:** Dispatch-specific endpoints are optional additions. The primary dispatch workflow can be triggered automatically when an order transitions to READY. Adjust endpoint paths according to the final controller implementation.

<br>

<a name="order-dispatch-workflow"></a>
## 🔄 Order Dispatch Workflow

The dispatch engine is the core component of this application.

When a restaurant marks an order as READY, the backend initiates an asynchronous dispatch process.

### Dispatch Process

```text
       Restaurant Marks Order READY
                    |
                    v
          Publish Dispatch Event
                    |
                    v
             Dispatch Worker
                    |
                    v
          Find Nearby Available Riders
                    |
                    v
           Check Rider Availability
                    |
                    v
            Validate Rider Capacity
                    |
                    v
             Select Nearest Rider
                    |
                    v
             Create Dispatch Offer
                    |
                    v
              Rider Accepts?
                /       \
              YES        NO
               |          |
               v          v
          Assign Order  Expire Offer
               |          |
               v          v
        Update Order    Find Next Rider
               |
               v
        Start Live Tracking
```

### Dispatch Business Rules

- Assign orders only to available riders.
- Select riders based on proximity to the restaurant.
- Never exceed the rider's delivery capacity.
- Prevent multiple riders from accepting the same order.
- Automatically expire unaccepted offers after 30 seconds.
- Try the next eligible rider when an offer is rejected or expires.
- Consider riders offline if they haven't updated their location for 60 seconds.

<br>

<a name="real-time-tracking"></a>
## 📍 Real-Time Tracking

The application uses Redis for efficient rider location management and Server-Sent Events (SSE) for live customer updates.

### Rider Location Update

```http
POST /api/riders/{id}/location
Content-Type: application/json
```

Example request:

```json
{
    "latitude": 23.2599,
    "longitude": 77.4126
}
```

### Tracking Response

```json
{
    "orderId": 101,
    "status": "PICKED_UP",
    "latitude": 23.2599,
    "longitude": 77.4126,
    "etaMinutes": 12
}
```

The tracking endpoint provides real-time updates containing:

- Current rider location.
- Current order status.
- Estimated delivery time.
- Delivery progress.

<br>

<a name="teck-stack"></a>
## 🛠️ Tech Stack

| Category | Technologies                    |
|---|---------------------------------|
| Backend | Java 21, Spring Boot            |
| Security | Spring Security, JWT            |
| Database | MySQL                           |
| ORM | Spring Data JPA, Hibernate      |
| Caching | Redis                           |
| Geospatial Search | Redis GEO                       |
| Background Processing | Spring Events, Async Processing |
| Real-Time Communication | Server-Sent Events (SSE)        |
| API Documentation | Swagger, OpenAPI                |
| Testing | JUnit 5, Mockito                |
| Build Tool | Maven                           |
| Containerization | Docker, Docker Compose          |
| API Testing | Postman                         |

<br>

<a name="installation-setup"></a>
## 📌 Installation & Setup

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/your-username/tomato-live-backend.git

cd tomato-live-backend
```

### 2️⃣ Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE tomato_live_db;
```

Update your `application.properties`:

```properties
spring.application.name=tomato-live-backend

spring.datasource.url=jdbc:postgresql://localhost:5432/tomato_live_db
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### 3️⃣ Configure Redis

Make sure Redis is running locally.

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

### 4️⃣ Configure Environment Variables

Create a `.env` file or configure the following environment variables:

```env
# Database Configuration
DATABASE_URL=jdbc:postgresql://localhost:5432/tomato_live_db
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=your_password

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT Configuration
JWT_SECRET_KEY=your_secure_jwt_secret
JWT_EXPIRATION_TIME=86400000

# Payment Webhook Configuration
PAYMENT_WEBHOOK_SECRET=your_webhook_secret
```

Never commit actual credentials, JWT secrets, or webhook secrets to GitHub.

### 5️⃣ Build & Run the Application

Build the project:

```bash
mvn clean install
```

Run the application:

```bash
mvn spring-boot:run
```

Alternatively:

```bash
java -jar target/tomato-live-backend-0.0.1-SNAPSHOT.jar
```

### 6️⃣ Access the Application

Once the application starts:

- **Backend API:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

---

## 🐳 Running the Application with Docker

You can run the application and its dependencies using Docker Compose.

### Start Containers

```bash
docker compose up -d --build
```

### Check Running Containers

```bash
docker compose ps
```

### View Application Logs

```bash
docker compose logs -f
```

### Stop Containers

```bash
docker compose down
```

### Remove Containers and Volumes

```bash
docker compose down -v
```

**Note:** Configure your database credentials, Redis settings, JWT secret, and payment webhook secret through environment variables before starting the containers.

<br>

<a name="testing"></a>
## 🧪 Testing

The project uses JUnit 5 and Mockito for unit and integration testing.

Run all tests:

```bash
mvn test
```

Run a clean build:

```bash
mvn clean verify
```

### Important Test Scenarios

| Test Case | Expected Result |
|---|---|
| User authentication | Valid JWT token generated. |
| Duplicate order request | No duplicate order created. |
| Invalid order transition | Request rejected. |
| Rider location update | Latest location updated. |
| Offline rider | Rider excluded from dispatch. |
| Rider capacity exceeded | Assignment rejected. |
| Duplicate order assignment | Prevented. |
| Concurrent rider acceptance | Only one valid assignment. |
| Offer expiration | Next eligible rider selected. |
| SSE tracking | Customer receives live updates. |
| Duplicate payment webhook | Event processed only once. |
| Invalid webhook signature | Request rejected. |

### Performance Simulation

The system is designed to support the following evaluation scenario:

- 100 delivery riders.
- 300 delivery orders.
- 2-minute dispatch simulation.
- Zero duplicate order assignments.
- Zero rider capacity violations.

<br>

<a name="deployment"></a>
## 🚀 Deployment

The application can be deployed using platforms such as:

- Render
- Railway
- AWS
- DigitalOcean
- VPS with Docker

Required deployment services:

1. Spring Boot application.
2. PostgreSQL database.
3. Redis instance.

Configure all environment variables and verify that the application is accessible before submitting the project.

<br>

<a name="project-structure"></a>
## 📂 Project Structure

```text
tomato-live-backend/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/tomatolive/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── entity/
│   │   │       ├── dto/
│   │   │       ├── exception/
│   │   │       ├── security/
│   │   │       ├── dispatch/
│   │   │       ├── tracking/
│   │   │       └── util/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│
├── docker/
├── docker-compose.yml
├── Dockerfile
├── pom.xml
├── .env.example
├── .gitignore
└── README.md
```

---

## 🤝 Contributing

Contributions are welcome!

Follow these steps:

1. Fork the repository.
2. Create a new branch (`feature-xyz`).
3. Commit your changes.
4. Push the branch.
5. Open a Pull Request.

---

## 📜 License

This project is open-source under the [MIT License](LICENSE).

---

## 👨‍💻 Developer

**Gyarsilal Solanki**

- [![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/gyarsilalsolanki011)
- [![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?logo=linkedin&logoColor=white)](https://www.linkedin.com/in/gyarsilal-solanki)
- [![Instagram](https://img.shields.io/badge/Instagram-E4405F?logo=instagram&logoColor=white)](https://instagram.com/itz_gsl_tiger)

---

⭐ **If you find this project useful, consider giving it a star!**
