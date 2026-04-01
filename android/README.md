# Faculty Leave Management System (Production Starter)

This workspace now contains:

- `backend/`: Node.js + Express + MongoDB + JWT APIs with role ACL, validation, and leave workflow.
- `android/`: Kotlin + Jetpack Compose + MVVM + Hilt + Retrofit + DataStore mobile app.

## Backend run

1. Create `.env` in `backend/`:
   - `PORT=8080`
   - `MONGO_URI=<your mongo uri>`
   - `JWT_SECRET=<strong secret>`
2. Install and run:
   - `npm install`
   - `npm run dev`

## API Base

- Local: `http://localhost:8080`
- Deployed target for Android config: `https://facultyms-be-3.onrender.com`

## Standardized APIs

- `POST /api/auth/login`
- `POST /api/auth/signup`
- `POST /api/auth/forgot-password`
- `POST /api/auth/reset-password`
- `POST /api/leaves/apply`
- `GET /api/leaves/my`
- `GET /api/leaves/all`
- `PUT /api/leaves/:id/hod-approve`
- `PUT /api/leaves/:id/hod-reject`
- `PUT /api/leaves/:id/dean-approve`
- `PUT /api/leaves/:id/dean-reject`
- `GET/POST/PUT/DELETE /api/admin/faculty`
- `GET/POST/PUT/DELETE /api/admin/department`
- `GET/POST/PUT/DELETE /api/admin/leave-types`
