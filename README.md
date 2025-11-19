# Energy Management System

A comprehensive, full-stack Microservices Application designed to manage users, smart energy devices, and their consumption data. This project demonstrates a robust Distributed Systems architecture using Java Spring Boot, React, Docker, and Traefik.

## Frontend (React)

- **Single Page Application (SPA)**: Built with React.js
- **Role-Based Dashboards**:
    - **Admin**: Can manage all users and devices, and assign devices to clients
    - **Client**: Can only view their own assigned devices
- **Secure API Calls**: Uses Axios interceptors to attach JWT tokens automatically

## Backend (Spring Boot Microservices)

- **Auth Service**: Manages credentials, performs login/registration, and issues JWT Tokens
- **User Management Service**: Handles User CRUD operations
- **Device Management Service**: Handles Device CRUD operations
- **API Gateway**: The central entry point that handles:
    - **Security**: Validates JWTs before passing requests to internal services
    - **Orchestration**: Handles complex logic like Cascade Deletion (e.g., deleting a user automatically deletes their assigned devices)
    - **Documentation Aggregation**: Collects Swagger definitions from all services

## Infrastructure

- **Docker Compose**: Orchestrates the entire stack (3 Databases, 4 Java Services, Nginx, Traefik)
- **Traefik**: Acts as the Reverse Proxy, routing localhost traffic to the Gateway (API) or Nginx (Frontend)
- **MySQL**: Dedicated database instances for each service to ensure loose coupling

## API Documentation

**Swagger**: http://localhost/webjars/swagger-ui/index.html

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
```

### 3. Run the Infrastructure

```bash
cd ../deployment-sd
docker-compose up -d
```

### 4. Run the Frontend (Local Dev)

```bash
cd frontend
npm install
npm start