# Energy Management System

A comprehensive, full-stack Microservices Application designed to manage users, smart energy devices, and monitor energy consumption data in real-time. This project demonstrates a robust Distributed Systems architecture using Java Spring Boot, React, Docker, RabbitMQ, and Traefik.

## System Architecture

### Frontend (React + Nginx)
- **Containerized SPA**: Served via Nginx within Docker.
- **Role-Based Dashboards**:
  - **Admin**: CRUD operations on users/devices, mapping devices to clients.
  - **Client**: View assigned devices and visualize **historical energy consumption charts** with a calendar date picker.
- **Visualization**: Uses `recharts` to render hourly energy consumption graphs.

### Backend (Spring Boot Microservices)
The system is composed of loose-coupled microservices communicating via REST and RabbitMQ.

1.  **Auth Service**: Manages credentials, login/registration, and issues JWT Tokens.
2.  **User Management Service**: Handles User CRUD. Publishes `user.created` / `user.deleted` synchronization events.
3.  **Device Management Service**: Handles Device CRUD. Consumes User events (for validation) and publishes `device.created` / `device.deleted` events.
4.  **Monitoring Service**:
    - **Consumer**: Listens to RabbitMQ for sensor data.
    - **Aggregation**: Computes hourly energy totals.
    - **Synchronization**: Listens for Device events to maintain a local registry of valid devices.
5.  **API Gateway**: The central entry point (port 8083) handling security, routing, and JWT validation.

## Infrastructure

- **Docker Compose**: Orchestrates the entire stack (4 Databases, 5 Java Services, Nginx, Traefik).
- **Traefik**: Reverse Proxy acting as the entry point (Port 80), routing traffic to the API Gateway or the Frontend.
- **Databases**: Dedicated MySQL instances for each service (User DB, Device DB, Auth DB, Monitoring DB) to ensure loose coupling.

## API Documentation

- **Swagger**: http://localhost/webjars/swagger-ui/index.html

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
```

### 3. Run the Infrastructure

```bash
cd ../deployment-sd
docker-compose up -d
```

### 4. Access the Application

- Once the containers are running:
  - **Web Application:** http://localhost