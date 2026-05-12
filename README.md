# 📊 Skill Progress Tracker
A desktop application built with **Java**, **JavaFX**, and **MySQL** that helps self-learners track their skills, topics, and study sessions in a structured and measurable way.

---

## ✨ Features

- 🔐 **User Registration and Login** — secure credential storage with password hashing
- 📚 **Skill Management** — add skills with names and descriptions
- ✅ **Topic Tracking** — add topics to skills and mark them complete or incomplete
- 📈 **Live Progress** — progress percentage updates instantly as topics are ticked
- ⏱️ **Session Logging** — log study sessions with skill and duration
- 📊 **Dashboard** — view overall progress, stat cards, and weekly consistency score
- 💾 **MySQL Persistence** — all data saved to a MySQL database via JDBC

---

## 🛠️ Technologies Used

| Java | JDK 25 | Core programming language |
| JavaFX | SDK 21 LTS | Graphical User Interface |
| MySQL | 8.0 | Relational database |
| JDBC | Built-in | Database connectivity |
| Eclipse IDE | Latest | Development environment |

---

## 🏗️ Architecture

This project follows the **MVC (Model-View-Controller)** pattern:

```
├── Model        →  User, Skill, Topic, Session
├── View         →  LoginScreen, DashboardScreen, SkillScreen, SessionScreen, RegisterScreen
├── Controller   →  SkillManager, SessionManager, SceneManager, DBHelper
└── Utility      →  DatabaseConnection (Singleton), App
```

**Design Patterns used:**
- **Singleton** — `DatabaseConnection.java` ensures one DB connection throughout the app
- **MVC** — clean separation of data, UI, and logic layers

---

## 🔷 OOP Principles

| Principle | Where Applied |
|---|---|
| **Encapsulation** | Private fields + validated getters/setters in `User`, `Skill`, `Topic`, `Session` |
| **Inheritance** | `BaseEntity` → `ProgressTracker` → `Skill` multi-level hierarchy |
| **Polymorphism** | `Trackable` interface — `calculateProgress()` overridden in `Skill` and `Topic` |
| **Abstraction** | `Trackable`, `Reportable` interfaces and `BaseEntity`, `ProgressTracker` abstract classes |

---

## 📁 Project Structure
```
Skill_Progress_Tracker/
└── src/
    └── skilltracker/
        ├── Trackable.java          ← Interface
        ├── Reportable.java         ← Interface
        ├── BaseEntity.java         ← Abstract Class
        ├── ProgressTracker.java    ← Abstract Class
        ├── User.java               ← Model
        ├── Skill.java              ← Model
        ├── Topic.java              ← Model
        ├── Session.java            ← Model
        ├── SkillManager.java       ← Controller
        ├── SessionManager.java     ← Controller
        ├── Dashboard.java          ← Controller
        ├── DatabaseConnection.java ← Singleton Utility
        ├── DBHelper.java           ← Database Helper
        ├── App.java                ← JavaFX Entry Point
        ├── SceneManager.java       ← Navigation
        ├── LoginScreen.java        ← GUI Screen
        ├── RegisterScreen.java     ← GUI Screen
        ├── DashboardScreen.java    ← GUI Screen
        ├── SkillScreen.java        ← GUI Screen
        └── SessionScreen.java      ← GUI Screen
```

## Prerequisites
- Java JDK 25 or above
- JavaFX SDK 21 LTS — download from [gluonhq.com](https://gluonhq.com/products/javafx/)
- MySQL Server 8.0
- Eclipse IDE
- MySQL Connector/J JAR — download from [dev.mysql.com](https://dev.mysql.com/downloads/connector/j/)

---

## 🚀 How to Use

1. Launch the app — Login screen appears
2. Click **Register** to create a new account
3. Login with your credentials
4. Click **Manage Skills** to add skills and topics
5. Tick topics as you complete them — progress updates live
6. Click **Log Session** to record a study session
7. Return to **Dashboard** to view your overall progress

---

## 🔮 Future Enhancements
- [ ] Connect full MySQL persistence for all users
- [ ] Add JavaFX charts for visual analytics
- [ ] Edit and delete skills and topics
- [ ] Export progress report as PDF
- [ ] Replace hashCode() with BCrypt for secure password hashing
- [ ] Multi-user support

---
