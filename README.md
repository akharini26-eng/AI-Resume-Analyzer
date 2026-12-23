# AI Resume Analyzer

AI Resume Analyzer is a web-based application developed using Java Spring Boot, MySQL, and Thymeleaf. It helps users evaluate their resumes, identify relevant skills, compare their resumes against job descriptions, and receive suggestions for improvement.

## 🚀 Features

- User registration and login.
- Upload and analyze resumes.
- Calculate resume scores.
- Extract and identify skills.
- Match resume skills with job descriptions.
- Display matched and missing skills.
- Calculate job match percentage.
- Provide personalized improvement suggestions.
- Compare resumes with job descriptions.
- Maintain resume analysis history.
- User profile management.

## 🛠️ Technologies Used

**Backend**
- Java 17
- Spring Boot
- Spring Data JPA

**Frontend**
- Thymeleaf
- HTML
- CSS
- JavaScript

**Database**
- MySQL

**Build Tool**
- Maven

## 📂 Project Structure

```text
AIResumeAnalyzer/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/AIResumeAnalyzer/
│       │       ├── controller/
│       │       ├── entity/
│       │       ├── repository/
│       │       ├── service/
│       │       └── config/
│       └── resources/
│           ├── templates/
│           ├── static/
│           └── application.properties
├── pom.xml
└── README.md
```

## ⚙️ Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/akharini26-eng/AI-Resume-Analyzer.git
```

### 2. Open the project

Import the project into IntelliJ IDEA or Eclipse as a Maven project.

### 3. Create the MySQL database

```sql
CREATE DATABASE ai_resume_analyzer;
```

### 4. Configure database connection

Update your database username, password, and database configuration in `application.properties`.

Keep your credentials private. Do not commit passwords or API keys to GitHub.

### 5. Run the application

Run the Spring Boot main application class, or execute:

```bash
mvn spring-boot:run
```

### 6. Open the application

```text
http://localhost:8080
```

## 🎯 Project Objective

The objective of this project is to help job seekers understand their resume strengths, identify missing skills, and improve their resumes according to job requirements.

## 👩‍💻 Developer

**Harini Karthikeyan**

- GitHub: [akharini26-eng](https://github.com/akharini26-eng)
- LinkedIn: [Harini Karthikeyan](https://www.linkedin.com/in/harini-ak-b28b6a41a/)

---

⭐ If you find this project useful, consider giving it a star!
