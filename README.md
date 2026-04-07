# 💎 Lightweight CRM Application

A robust, full-stack Single Page Application (SPA) Customer Relationship Management tool. This CRM allows small sales teams and individuals to manage contacts, track deals through a Kanban pipeline, log activity, and stay on top of automated reminders.

---

## 📸 Application Screenshots

### 1. User Authentication (Registration / Login)
![Sign Up](src/main/resources/static/Screenshot/Signup.png)

### 2. Analytics Dashboard
![Dashboard](src/main/resources/static/Screenshot/Dashboard.png)

### 3. Interactive Kanban Pipeline
![Pipeline Board](src/main/resources/static/Screenshot/Pipeline.png)

### 4. Contact Management
![Contacts View](src/main/resources/static/Screenshot/Contact.png)

---

## 🛠️ Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.x**: RESTful API Architecture.
- **Spring Security & JWT**: Stateless token-based authentication.
- **Spring Data JPA & Hibernate**: ORM Layer.
- **MySQL**: Relational Database Management System.
- **Maven**: Build and dependency management.

### Frontend
- **HTML5 & CSS3**: Custom-built Premium Dark Mode UI with micro-animations and "Glassmorphism" styling.
- **Vanilla JavaScript**: Single Page Application (SPA) architecture utilizing dynamic DOM manipulation. Fetch API for seamless background data loading.

---

## ⚙️ Core Features

* **Secure Authentication**: User Registration and Login flows protected by stateless JSON Web Tokens (JWT).
* **Automated Data Seeding**: Automatic population of dummy data (Contacts, Deals, Activities) and base Pipeline Stages upon boot using `DataSeeder.java`.
* **Dynamic Dashboard**: Auto-calculating aggregate totals and visual Bar Charts tracking pipeline values across current stages.
* **Kanban Drag-and-Drop**: Visually move Deals continuously through customizable sales stages (Lead -> Qualified -> Proposal -> Closed Won).
* **Contact & Deal Management**: Comprehensive REST-powered CRUD functionality for client directories and monetary tracking.
* **Activity & Reminder Tracking**: 
  - Log Calls, Emails, and Meetings directly onto Contacts/Deals.
  - Setup Due-Date Reminders.
* **Scheduled Notifications Engine**: A background Spring Boot `@Scheduled` cron worker (`ReminderScheduler.java`) evaluates all reminders globally every 5 minutes and pushes in-app Notification Alerts for overdue tasks.

---

## 🚀 Setup & Installation Guide

### Prerequisites
* JDK 17 installed
* MySQL Server (running on `localhost:3306`)
* Maven (`mvn`)

### Database Configuration
Ensure MySQL is running and execute the following or let Spring Data JPA auto-create it:
```sql
CREATE DATABASE IF NOT EXISTS crm_db;
```
Configure your credentials in `src/main/resources/application.properties` (specifically `spring.datasource.password`).

### Running the Application

1. **Build and Run the Backend:**
   Navigate to the root directory `PS29/` in your terminal:
   ```bash
   mvn spring-boot:run
   ```
   *The server will boot on `http://localhost:8080`. The schema gets generated dynamically via Hibernate, and the database automatically populates with test records.*

2. **Access the Application:**
   Because Spring Boot is hosting the frontend static files globally, simply open your browser and navigate to:
   ```text
   http://localhost:8080
   ```

### Postman API Testing
To test the API endpoints independently:
1. Open Postman.
2. Select **Import** and upload the included `CRM_Postman_Collection.json` file.
3. Access dozens of pre-configured `/api/` endpoints containing automated variables for token authorization.

---

*This project incorporates modern UI development paradigms tightly integrated with a high-performance Spring backend.*
