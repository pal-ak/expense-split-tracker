<a id="top"></a>
# EXPENSE-SPLIT-TRACKER
_Simplify Sharing, Master Your Expenses Effortlessly_

![last-commit](https://img.shields.io/github/last-commit/pal-ak/expense-split-tracker?style=flat&logo=git&logoColor=white&color=0080ff)
![repo-top-language](https://img.shields.io/github/languages/top/pal-ak/expense-split-tracker?style=flat&color=0080ff)
![repo-language-count](https://img.shields.io/github/languages/count/pal-ak/expense-split-tracker?style=flat&color=0080ff)

Built with:

![Java](https://img.shields.io/badge/Java-ED8B00.svg?style=flat&logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A.svg?style=flat&logo=Gradle&logoColor=white)
![SpringBoot](https://img.shields.io/badge/SpringBoot-6DB33F.svg?style=flat&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1.svg?style=flat&logo=PostgreSQL&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit5-25A162.svg?style=flat&logo=junit5&logoColor=white)
![Mockito](https://img.shields.io/badge/Mockito-45b8d8.svg?style=flat&logo=java&logoColor=white)

---

## 📑 Table of Contents
- [Overview](#overview)
- [Features](#features)
- [API Endpoints](#api-endpoints)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Installation](#installation)
  - [Usage](#usage)
  - [Testing](#testing)

---

## Overview
The **Expense Split Tracker** is a Spring Boot application that helps groups of users fairly split and track shared expenses.  
It supports equal, exact, and percentage-based splits, maintains running balances, allows debt settlement, and provides transaction history.

---

## Features
- 👥 **Groups & Users**: Create groups and add members.
- 💸 **Expenses**:
  - Equal split
  - Exact amount split
  - Percentage split
- 📊 **Balances**: Track how much each user owes or is owed.
- 🤝 **Settlements**: Record payments to settle debts.
- 🧾 **Audit History** (via `AuditEvent`): Log expenses & settlements.
- ✅ **Validations**:
  - Currency compatibility checks
  - Prevent overpayment
- 🌟 **Optional Goodies**:
  - Debt simplification (reduce transactions)
  - Swagger/OpenAPI documentation
  - Tested with JUnit 5 + Mockito

---

## API Endpoints
Base URL: `http://localhost:8080/api/v1`

| Resource      | Method | Endpoint                                 | Description                       |
|---------------|--------|------------------------------------------|-----------------------------------|
| Users         | POST   | `/users`                                 | Create a user                     |
| Users         | GET    | `/users/{id}`                            | Get user by id                    |
| Groups        | POST   | `/groups`                                | Create a group                    |
| Groups        | POST   | `/groups/{groupId}/members`              | Add a member to a group           |
| Expenses      | POST   | `/groups/{groupId}/expenses`             | Add expense (equal/exact/percent) |
| Balances      | GET    | `/groups/{groupId}/balances`             | Get group balances                |
| Settlements   | POST   | `/groups/{groupId}/settlements`          | Record settlement                 |

👉 Full Swagger docs available at:  
`http://localhost:8080/swagger-ui/index.html`

---

## Getting Started

### Prerequisites
- Java 21+
- Gradle 8+
- PostgreSQL (running locally, default: `localhost:5432/expense_db`)

### Installation

1. Clone the repository:
   ```sh
   git clone https://github.com/pal-ak/expense-split-tracker
   cd expense-split-tracker
   ```
2. Update database credentials in ```src/main/resources/application.yml``` if needed.

3. Build the project:
   ```sh
   ./gradlew build
   ```
### Usage

Run the app locally:
 ```sh
   ./gradlew bootRun
   ```

### Testing

This project uses JUnit 5 + Mockito for unit tests.
To run the test suite:
```sh
./gradlew test
```

<p align="right"><a href="#top">⬆ Return to Top</a></p>

## 🗄️ Database Schema

The application uses **PostgreSQL** to persist data. Below is the core schema:

### Entities

- **User**
  - `id` (PK)
  - `name`
  - `email`

- **Group**
  - `id` (PK)
  - `name`
  - `baseCurrency`

- **GroupMember**
  - `id` (PK)
  - `groupId` (FK → Group.id)
  - `userId` (FK → User.id)
  - `role` (default: MEMBER)

- **Expense**
  - `id` (PK)
  - `groupId` (FK → Group.id)
  - `payerId` (FK → User.id)
  - `amount`
  - `currency`
  - `splitType` (EQUAL / EXACT / PERCENTAGE)
  - `description`
  - `expenseDate`
  - `createdAt`

- **ExpenseShare**
  - `id` (PK)
  - `expenseId` (FK → Expense.id)
  - `userId` (FK → User.id)
  - `shareAmount`

- **Settlement**
  - `id` (PK)
  - `groupId` (FK → Group.id)
  - `fromUserId` (FK → User.id)
  - `toUserId` (FK → User.id)
  - `amount`
  - `currency`
  - `status` (default: COMPLETED)
  - `createdAt`

- **AuditEvent** (for logging activity)
  - `id` (PK)
  - `groupId` (FK → Group.id)
  - `eventType` (EXPENSE_ADDED, SETTLEMENT_MADE, etc.)
  - `description`
  - `createdAt`
