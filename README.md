## 🍅 Tomato Live – Order Dispatch & Live Tracking Backend

A real-time food delivery backend application built using **Java, Spring Boot, MySQL, and Redis**. The application provides intelligent order dispatching, automatic rider assignment, real-time location tracking, ETA calculation, and secure payment webhook processing.

The system is designed to efficiently manage high-volume food delivery operations while ensuring reliable order assignment, rider capacity management, and concurrent request handling.

[![Visit Tomato Live](https://img.shields.io/badge/Visit-TomatoLive-E23744?style=for-the-badge&logo=tomato&logoColor=white)](https://tomato-live-app-sxfw.onrender.com/swagger-ui/index.html)
&emsp;&emsp;[![Portfolio](https://img.shields.io/badge/Visit%20My-Portfolio-blue?style=for-the-badge&logo=google-chrome)](https://gyarsilalsolanki.onrender.com/home)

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

<a name="api-doc"></a>
## 🔗 API Documentation

### 🔐 Authentication APIs

Base Path: `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate and generate JWT |

### 👤 User APIs

Base Path: `/api/users`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users/me` | Retrieve authenticated user |
| GET | `/api/users/{userId}` | Retrieve user details |
| PUT | `/api/users/me` | Update user profile |
| DELETE | `/api/users/me` | Delete user account |

### 🛒 Order APIs

Base Path: `/api/orders`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Create a new order |
| GET | `/api/orders` | Retrieve customer orders |
| GET | `/api/orders/{orderId}` | Retrieve order details |
| PATCH | `/api/orders/{orderId}/status` | Update order status |
| POST | `/api/orders/{orderId}/cancel` | Cancel an order |

### 🚴 Rider APIs

Base Path: `/api/riders`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/riders/register` | Register a rider |
| GET | `/api/riders/{riderId}` | Retrieve rider details |
| PATCH | `/api/riders/{riderId}/availability` | Update rider availability |
| GET | `/api/riders/{riderId}/orders` | Retrieve assigned orders |
| PUT | `/api/riders/{riderId}/location` | Update rider location |
| GET | `/api/riders/{riderId}/location` | Retrieve rider location |

### ⚡ Dispatch Offer APIs

Base Path: `/api/dispatch/offers`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dispatch/offers/{offerId}` | Retrieve offer details |
| GET | `/api/dispatch/offers/rider/{riderId}` | Retrieve pending rider offers |
| POST | `/api/dispatch/offers/{offerId}/accept` | Accept delivery offer |
| POST | `/api/dispatch/offers/{offerId}/reject` | Reject delivery offer |

### 📡 Real-Time Tracking APIs

Base Path: `/api/tracking`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tracking/orders/{orderId}` | Retrieve current tracking information |
| GET | `/api/tracking/orders/{orderId}/stream` | Subscribe to live tracking updates using SSE |

### 💳 Payment Webhook APIs

Base Path: `/api/payments`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payments/webhook` | Process and verify payment provider webhooks |

### 📄 API Documentation Interface

Interactive API documentation is available through Swagger UI.

- Swagger UI: [`/swagger-ui/index.html'](https://tomato-live-app-sxfw.onrender.com/swagger-ui/index.html)
- OpenAPI Specification: [`/v3/api-docs'](https://tomato-live-app-sxfw.onrender.com/v3/api-docs)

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
<a name="project-structure"></a>
## 📂 Project Structure

```text
tomato-live/
│
├── .github/
├── .idea/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/gyarsilalsolanki011/tomato_live/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── exception/
│   │   │       ├── jwt/
│   │   │       ├── mapper/
│   │   │       ├── model/
│   │   │       │   ├── dto/
│   │   │       │   ├── entity/
│   │   │       │   └── enums/
│   │   │       ├── repository/
│   │   │       ├── scheduler/
│   │   │       ├── service/
│   │   │       │   └── impl/
│   │   │       ├── utils/
│   │   │       └── TomatoLiveApplication.java
│   │   └── resources/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── .env
├── .gitignore
└── README.md
```

<a name="installation-setup"></a>
## 📌 Installation & Setup

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/gyarsilalsolanki011/tomato-live.git

cd tomato-live-backend
```

### 2️⃣ Configure MySQL

Create the application database:

```sql
CREATE DATABASE tomato_live;
```
Make sure your MySQL server is running.

### 3️⃣ Configure Redis

Make sure Redis is running locally or configure a hosted Redis instance.
For local Redis:

```text
redis://localhost:6379
```
For hosted Redis, use the connection URL provided by your Redis hosting provider.

### 4️⃣ Configure Environment Variables

Create a `.env` file or configure the following environment variables:

```env
# Application Profile
SPRING_PROFILES_ACTIVE=prod

# Database Configuration (MySQL)
DATABASE_URL=jdbc:mysql://localhost:3306/tomato_live
DATABASE_USERNAME=root
DATABASE_PASSWORD=your_database_password

# Redis Configuration
REDIS_URL=redis://localhost:6379

# JWT Configuration
JWT_SECRET_KEY=your_secure_jwt_secret_key
JWT_EXPIRATION_TIME=86400000

# Render Keep-Alive Configuration
RENDER_SERVICE_URL=https://your-service.onrender.com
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
java -jar target/tomato-live-app.jar
```

### 6️⃣ Access the Application

Once the application starts:

- **Backend API:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`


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
2. MySQL database.
3. Redis instance.

Configure all environment variables and verify that the application is accessible before submitting the project.

<br>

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
