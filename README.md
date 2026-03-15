# Energy Management System

A comprehensive, full-stack microservices application designed to manage users, smart energy devices, and monitor energy consumption data in real-time. This project demonstrates a robust distributed systems architecture using Java Spring Boot, React, Docker, RabbitMQ, WebSockets, and Traefik.

![LogInPage](LogInPage.png)
![AdminPage](AdminPage.png)
![ClientPage](ClientPage.png)

## System Architecture

![Deployment Diagram](Deployment_diagram.png)

### Frontend (React + Nginx)
- **Containerized SPA**: Served via Nginx within Docker.
- **Role-Based Dashboards**:
    - **Admin**: CRUD operations on users/devices, mapping devices to clients.
    - **Client**: View assigned devices and visualize historical energy consumption charts with a calendar date picker.
- **Real-Time Features**:
    - **Live Notifications**: Displays overconsumption alerts triggered by backend monitoring events.
    - **Customer Support Chat**: An interactive chat interface allowing authenticated users to communicate with the system administrator.

### Backend (Spring Boot Microservices)
The system is composed of loosely coupled microservices communicating via REST and asynchronous message brokers.

1. **Auth Service**: Manages credentials, login/registration, and issues JWT Tokens.
2. **User Management Service**: Handles User CRUD operations and publishes user.created / user.deleted synchronization events.
3. **Device Management Service**: Handles Device CRUD operations. Consumes User events (for validation) and publishes device.created / device.deleted events.
4. **Monitoring Service**:
    - **Consumer**: Listens to RabbitMQ for incoming sensor data.
    - **Aggregation**: Computes hourly energy totals.
    - **Alerting**: Detects overconsumption and pushes alert events to the message broker.
5. **WebSocket & Customer Support Service**:
    - **Persistent Connections**: Ensures real-time communication channels between clients and backend microservices.
    - **Bidirectional Messaging**: Facilitates instant chat between users and administrators.
    - **Rule-Based Support**: Implements a logical rule-based chatbot capable of automatically answering common user queries.
    - **AI-Driven Support**: Integrates with the external Google Gemini API to generate intelligent responses when user messages do not match any predefined rules.
6. **Sensor Simulator**: A standalone application that mimics physical devices, pushing continuous energy consumption data to the RabbitMQ broker.
7. **API Gateway**: The central entry point handling security, API routing, and JWT validation.

## Infrastructure

- **Docker & Docker Swarm**: Orchestrates the entire stack, enabling scalable deployments for the microservices architecture.
- **Traefik**: Reverse Proxy acting as the main entry point (Port 80), dynamically routing traffic to the API Gateway or the React frontend.
- **Message Broker**: RabbitMQ serves as the backbone for inter-service event synchronization and heavy sensor data ingestion.
- **Databases**: Dedicated MySQL instances for each domain (User DB, Device DB, Auth DB, Monitoring DB) to enforce strict microservice boundaries.

## API Documentation

- **Swagger UI**: Accessible at http://localhost/webjars/swagger-ui/index.html when the application is running.

## Setup & Installation

### 1. Clone the Repository
```bash
git clone <your-repo-url>
cd Project-DS
```

### 2. Build the Backend Services

```bash
# Build User Service
cd user-management
docker build -t user-img .

# Build Device Service
cd ../device-management
docker build -t device-img .

# Build Auth Service
cd ../auth-service
docker build -t auth-img .

# Build API Gateway
cd ../api-gateway
docker build -t gateway-img .

# Build Monitoring Service
cd ../monitoring-service
docker build -t monitoring-img .

# Build WebSocket Service
cd ../websocket-service
docker build -t websocket-img .

# Build Sensor Simulator
cd ../sensor-simulator
docker build -t sensor-simulator-img .
```

### 3. Run the Infrastructure

```bash
cd ../deployment-sd
docker-compose up -d
```

### 4. Access the Application

- Once the containers are running:
  - **Web Application:** http://localhost