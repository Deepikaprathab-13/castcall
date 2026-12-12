# 🎬 CastCall — Casting Call & Audition Portal

A full-stack web app where **directors post casting calls** and **actors build a profile and apply for auditions**.
Each application gets an automatic **skill match score** and an **age-range check**, so directors see the best-fit actors first.

> Built with Spring Boot + React. Role-based security (Director / Actor) with JWT.

## ✨ Features

**Actors**
- Register / login as an Actor, create a profile (age, location, languages, skills, bio, showreel link)
- Browse and search open casting calls
- Apply with a note, see instantly how well you match (skills %, age fit)
- Track audition status: Submitted → Shortlisted → Audition Scheduled → Selected / Rejected

**Directors**
- Post casting calls (role, language, age range, required skills, deadline)
- See all submissions **ranked by match score**
- Update each actor's status, close a call
- Can only manage their **own** calls (object-level access control)

## 🧠 How matching works
Required skills of the call are compared with the actor's skills + languages (whole-word, case-insensitive).
`matchScore = matched / required × 100`. It is simple keyword matching, not machine learning — easy to explain and predictable.

## 🛠 Tech stack
| Layer | Tech |
|---|---|
| Backend | Java 17, Spring Boot 3.3, Spring Security, JWT, JPA/Hibernate, BCrypt |
| Database | H2 (default, zero setup) · MySQL (profile `mysql`) |
| Frontend | React 19, Vite, React Router |
| API docs | Swagger UI (springdoc) |
| Testing | JUnit 5, MockMvc integration tests |
| DevOps | Docker Compose, nginx, GitHub Actions CI |

## 🚀 Run locally

**Backend** (port 8080)
```bash
cd backend
mvn spring-boot:run
```
**Frontend** (port 5173) — open a second terminal
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173

**Or everything with Docker:** `docker compose up --build` → http://localhost:3000

## 🔑 Demo accounts
| Role | Email | Password |
|---|---|---|
| Director | director@castcall.dev | Director@123 |
| Actor | actor@castcall.dev | Actor@123 |

## 📚 API (Swagger: http://localhost:8080/swagger-ui/index.html)
| Method | Endpoint | Who |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | Public |
| GET | `/api/calls`, `/api/calls/{id}` | Logged in |
| POST | `/api/calls` | Director |
| GET | `/api/calls/mine` | Director |
| PATCH | `/api/calls/{id}/close` | Director (owner) |
| GET | `/api/calls/{id}/auditions` | Director (owner) |
| POST | `/api/calls/{id}/audition` | Actor |
| GET | `/api/auditions/me` | Actor |
| PATCH | `/api/auditions/{id}/status` | Director (owner) |
| GET / PUT | `/api/profile/me` | Actor |

## ✅ Tests
```bash
cd backend && mvn verify
```
Covers the matching logic and the full actor → director flow, including role checks and "a director cannot touch another director's call".

## 📸 Screenshots
![Casting calls](docs/calls.png)

![Apply result](docs/apply.png)

![Director dashboard](docs/director.png)

