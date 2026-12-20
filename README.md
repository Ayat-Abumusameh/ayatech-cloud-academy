# AyaTech Cloud Academy - Training & Appointment System

A cloud web application built with **Spring Boot**, **Thymeleaf**, **MySQL**, and **MongoDB Atlas** to manage training courses, student appointments, automated invoices, and user preferences.

## Live Demo
- **Cloud URL:** https://ayatech-cloud-academy.onrender.com/login
- **GitHub Repository:** https://github.com/Ayat-Abumusameh/ayatech-cloud-academy

## Main Features & Modules (8 Modules)
1. **Dashboard:** Role-based stats cards, live appointment status chart, and recent sessions.
2. **Appointments & Bulk Operations:** Book, edit, delete, search, filter, and apply bulk actions (Confirm, Complete, Cancel, Delete) to multiple sessions at once.
3. **Training Services:** Full CRUD operations for courses with search, category filter, and sorting.
4. **Instructors Directory:** View all certified academy instructors.
5. **Invoices & Billing:** Generate invoices with multiple courses, discounts, and automatic 10% tax calculation.
6. **Users & Roles (Admin):** Create accounts, assign roles (`ADMIN`, `INSTRUCTOR`, `STUDENT`), and enable/disable users.
7. **Activity Logs (Admin - NoSQL):** Searchable audit trail stored in MongoDB Atlas.
8. **Profile & Preferences (NoSQL):** Customize interface theme (`Light`/`Dark`), table page size (`5`/`10`/`20`), and email alerts.

## Technical Highlights
- **Hybrid Database (SQL + NoSQL):**
    - **MySQL:** Stores structured relational tables (`users`, `training_services`, `appointments`, `invoices`).
    - **MongoDB Atlas:** Stores flexible JSON documents (`activity_logs` and `user_preferences`).
- **External Cloud Integrations:**
    - **Open-Meteo API (Inbound):** Fetches live weather data for Khan Yunis / Gaza when booking an appointment.
    - **Brevo Email API (Outbound):** Sends real booking confirmation emails when `BREVO_API_KEY` is configured and notifications are enabled (safely falls back to `DEMO_MODE` if no key is provided).
- **REST APIs, Security & PWA:** Protected with Spring Security and BCrypt hashing, exposes `/services/api` (public JSON) and `/api/stats` (admin JSON), and supports mobile screens and PWA (`manifest.json` & `sw.js`).

## Demo Accounts (Seeded Automatically on First Run)

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `adminAyat@ayatech.com` | `123456` |
| **Instructor** | `instructorSalah@ayatech.com` | `123456` |
| **Student** | `studentHuda@ayatech.com` | `123456` |

## Environment Variables
To keep credentials safe on GitHub, the app reads these environment variables:
- `DB_URL`: MySQL JDBC connection URL
- `DB_USERNAME`: MySQL username
- `DB_PASSWORD`: MySQL password
- `MONGODB_URI`: MongoDB Atlas connection URI
- `BREVO_API_KEY`: Brevo email API key (optional; defaults to `DEMO_MODE`)

## How to Run & Test Locally
1. Make sure MySQL is running on `localhost:3306`.
2. Set your environment variables (`MONGODB_URI` and `BREVO_API_KEY`).
3. Run the automated tests (`JUnit 5` & `MockMvc`):
   ```bash
   ./mvnw test
   ```
4. Run the web application:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Open `http://localhost:8080` in your browser.
