# Hospital Management System (HMS)

A full-stack Hospital Management System built to learn backend engineering in depth — real relationships, real business rules, authentication, and a working frontend, not just CRUD.

## What this project does

HMS lets a hospital manage four core things:

- **Patients** — personal info and medical history
- **Doctors** — profiles, specializations, and availability
- **Appointments** — booking, rescheduling, and cancelling, with automatic conflict prevention so a doctor can never be double-booked
- **Billing** — invoices generated only from completed appointments, with payment tracking

Access is role-based — **Admin**, **Doctor**, and **Patient** roles each see and can do different things, enforced by JWT authentication on the backend.

## Tech Stack

**Backend**
- Java 21, Spring Boot 3
- Spring Data JPA (Hibernate) + H2 (in-memory database)
- Spring Security + JWT for authentication
- Maven

**Frontend**
- React + TypeScript (Vite)
- React Router
- Axios
- Plain CSS (no UI framework)

## Project Structure

HMS/
├── HMS/ → Spring Boot backend
└── hms-frontend/ → React + TypeScript frontend

## Prerequisites

Before running this project, make sure you have installed:

- **Java 21** or later ([Adoptium/Temurin](https://adoptium.net/))
- **Maven** (or just use the included `mvnw` wrapper — no separate install needed)
- **Node.js 18+** and **npm** ([nodejs.org](https://nodejs.org/))
- An IDE — IntelliJ IDEA (backend) and VS Code (frontend) are recommended

## How to Run This Project

You need **two terminals open at the same time** — one for the backend, one for the frontend.

### 1. Run the Backend

```bash
cd HMS
./mvnw spring-boot:run
```

The backend will start on **http://localhost:8080**

To confirm it's running, open **http://localhost:8080/h2-console** in your browser — you should see the H2 database login screen (JDBC URL: `jdbc:h2:mem:hmsdb`, username: `sa`, no password).

### 2. Run the Frontend

In a **new** terminal:

```bash
cd hms-frontend
npm install
npm run dev
```

The frontend will start on **http://localhost:5173**

Open that URL in your browser — you should see the login page.

## First-Time Setup — Creating Your First User

The database starts empty, so you need to register an account before logging in.

Since there's no public registration screen yet, use Postman (or any API tool) to call:

POST http://localhost:8080/auth/register
Content-Type: application/json

{
"username": "admin1",
"password": "yourPassword123",
"role": "ADMIN"
}


Once this succeeds, log in through the actual app at `http://localhost:5173/login` using that same username and password.

## Roles and What They Can Do

| Role | Can do |
|---|---|
| **ADMIN** | Everything — manage patients, doctors, appointments, and billing |
| **DOCTOR** | View patients/doctors, manage appointments and billing |
| **PATIENT** | View patients/doctors, book/view appointments |

## API Overview

| Module | Base path |
|---|---|
| Auth | `/auth/register`, `/auth/login` |
| Patients | `/patient` |
| Doctors | `/doctor` |
| Appointments | `/appointment` |
| Billing | `/bill` |

Every protected endpoint requires a header:

Authorization: Bearer <your JWT token>

(the token is returned from `/auth/login`)

## Notable Features

- Doctors can never be double-booked — appointments within 30 minutes of an existing one are automatically rejected
- Bills can only be created from **completed** appointments, and the amount is calculated automatically from the doctor's consultation fee (never sent by the client)
- Booking or rescheduling an appointment triggers an automatic notification (currently logged to the console)
- All errors return a consistent, readable JSON format with clear messages

## Project Status

Built in phases, following a structured roadmap:

- [x] Patient, Doctor, Appointment, and Billing modules
- [x] Automated notifications
- [x] Global error handling
- [x] JWT authentication and role-based access
- [x] React + TypeScript frontend
- [ ] Automated tests
- [ ] API documentation (Swagger)
- [ ] Deployment