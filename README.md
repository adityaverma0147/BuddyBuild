# BuddyBuild: Skill-Based Collaboration Finder

## Repository

https://github.com/adityaverma0147/BuddyBuild

---

## Overview

BuddyBuild is a decoupled full-stack web application designed to streamline academic team formation. Built for university ecosystems, the platform reduces the time required to find project partners by matching students based on technical skills, project requirements, and verified peer feedback.

The application architecture separates the frontend client from the backend REST API, enabling modular development, isolated testing, and maintainable system design.

---

## Technology Stack

### Frontend

* HTML5
* CSS3
* Vanilla JavaScript
* Fetch API

### Backend

* Java
* Spring Boot
* Spring Web
* Spring Mail (JavaMailSender)

### Data Persistence

* MySQL
* Hibernate
* Spring Data JPA

### Security

* Spring Security
* Custom Email OTP Authentication

### Build Tool

* Maven

---

## Core Features

### 1. Email OTP Authentication

To maintain a trusted user ecosystem, BuddyBuild uses passwordless Email OTP authentication.

#### Workflow

1. User enters an email address.
2. Backend generates a secure 6-digit OTP.
3. OTP is stored in the database with a 5-minute expiration time.
4. OTP is sent via SMTP email service.
5. User submits the OTP for verification.
6. Authentication is completed after successful validation.

---

### 2. Skill-Based Partner Discovery

The platform helps students discover teammates based on matching technical skills.

#### Workflow

1. Users create profiles and add skill tags.
2. Project creators specify required technologies and skills.
3. The backend searches user and skill records.
4. Matching candidates are returned based on skill overlap.
5. Results are ordered by peer ratings.

Example skills:

* Spring Boot
* React
* Java
* Python
* Figma
* Machine Learning

---

### 3. State-Managed Team Formation

The team formation process is managed using predefined states.

#### Team States

* PENDING
* ACCEPTED
* REJECTED
* FINALIZED

#### Logic

When a project team reaches the `FINALIZED` state:

* Team membership becomes locked.
* Further applications are prevented.
* Users are officially bound to the project.

---

### 4. Gated Peer Review System

To ensure fairness and authenticity, reviews can only be submitted by users who have actually worked together.

#### Validation Process

Before storing a review:

1. The reviewer submits a review request.
2. The service layer verifies that both users participated in the same project.
3. The project must be marked as completed.
4. Only verified collaborators can submit reviews.

If validation fails, the API returns:

```http
403 Forbidden
```

---

## System Architecture

The backend follows a layered architecture.

### Controller Layer

Responsibilities:

* HTTP request handling
* Response generation
* Input validation
* Endpoint routing

### Service Layer

Responsibilities:

* OTP generation and verification
* Team formation logic
* Partner discovery logic
* Review validation rules
* Business workflows

### Repository Layer

Responsibilities:

* Database operations
* Custom JPQL queries
* Entity persistence through Spring Data JPA

---

## Database Architecture

The system uses five core relational tables connected through Hibernate/JPA relationships and foreign key constraints.

### users

Stores:

* User information
* Authentication state
* Profile data

### skills

Stores:

* User skill tags
* Technical proficiencies

Relationship:

* One user can have multiple skills.

### projects

Stores:

* Project information
* Required technologies
* Team size requirements
* Project lifecycle state

### teams

Stores:

* User-project associations
* Team roles
* Invitation status
* Team formation state

### reviews

Stores:

* Verified peer feedback
* Ratings
* Collaboration history

---

## Local Setup

### Prerequisites

* Java 17 or higher
* MySQL Server (Port 3306)
* Maven
* Python 3.x

---

### 1. Clone the Repository

```bash
git clone https://github.com/adityaverma0147/BuddyBuild.git
cd BuddyBuild
```

### 2. Configure Database and SMTP

Navigate to:

```text
backend/src/main/resources/application.properties
```

Update the configuration values:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/buddybuild_db
spring.datasource.username=root
spring.datasource.password=your_database_password
spring.jpa.hibernate.ddl-auto=update

# SMTP Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_specific_password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

---

### 3. Start the Backend Service

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will be available at:

```text
http://localhost:8080
```

---

### 4. Start the Frontend

```bash
cd frontend
python3 -m http.server 3000
```

Frontend will be available at:

```text
http://localhost:3000
```

---

## Project Structure

```text
BuddyBuild
│
├── frontend
│   ├── HTML
│   ├── CSS
│   └── JavaScript
│
├── backend
│   ├── controllers
│   ├── services
│   ├── repositories
│   ├── entities
│   └── configuration
│
└── database
```

---

## Author

Aditya Verma

LinkedIn:
https://linkedin.com/in/adityaverma0147

GitHub:
https://github.com/adityaverma0147
