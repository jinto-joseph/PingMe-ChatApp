# PingMe-ChatApp

# 💬 PingMe — Instant Messaging. Simple. Smart. Secure.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Swing](https://img.shields.io/badge/Java%20Swing-GUI-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-lightblue)
![License](https://img.shields.io/badge/License-MIT-green)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

> **PingMe** is a Java-based real-time chat application built using **Java Swing**, **JDBC**, and **PostgreSQL**.  
> Designed for private and group chats, PingMe allows users to connect seamlessly in a secure and user-friendly environment.

---

## 🧠 Overview

**PingMe** is a modern, lightweight **instant messaging app** that lets users send real-time messages, manage friends, and create group chats.  
It follows the **MVC (Model–View–Controller)** architecture to ensure clean separation of logic, presentation, and data layers.

### 🔑 Core Highlights
- 🔐 Secure Login & Registration  
- 💬 Private & Group Chats  
- 👥 Friend Request System  
- 📨 Offline Message Delivery  
- 🕓 Ephemeral (Self-Destructing) Messages  
- 📊 Chat Analytics Dashboard  
- 🧠 Smart, Intuitive UI  
- 💾 PostgreSQL + JDBC Integration  

---

## 🧩 Architecture Overview

```

+-------------------------+
|      User Interface     |
|   (Swing GUI - Lukson)  |
+-----------+-------------+
|
v
+-----------+-------------+
| Application Logic (JDBC)|
|     (Jinto Joseph)      |
+-----------+-------------+
|
v
+-----------+-------------+
|  PostgreSQL Database    |
+-------------------------+

```

---

## ⚙️ Tech Stack

| Layer | Technology |
| ------ | ----------- |
| Programming | Java (JDK 17+) |
| GUI | Java Swing |
| Database | PostgreSQL |
| Connectivity | JDBC |
| Testing | JUnit |
| Version Control | Git + GitHub |
| Architecture | MVC Pattern |

---

## 📁 Folder Structure

```

PingMe-ChatApp/
├── .gitignore              # Prevents unwanted files
├── LICENSE
├── README.md
├── assets/                 # UI resources
├── docs/                   # Documentation  
├── lib/                    # JDBC driver
│   └── postgresql-42.7.4.jar
├── sql/
│   └── schema.sql          # Database schema
└── src/
    ├── database/           # Backend - Database layer
    │   ├── DBConnection.java
    │   ├── DatabaseUtil.java
    │   ├── UserDAO.java
    │   ├── MessageDAO.java
    │   ├── FriendDAO.java
    │   └── GroupDAO.java
    ├── model/              # Backend - Data models
    │   ├── User.java
    │   ├── Message.java
    │   ├── Friend.java
    │   ├── Group.java
    │   └── GroupMember.java
    ├── service/            # Backend - Business logic
    │   ├── AuthService.java
    │   ├── ChatService.java
    │   ├── FriendService.java
    │   └── GroupService.java
    ├── gui/                # Frontend - Modern UI
    │   ├── components/
    │   │   ├── ModernButton.java
    │   │   └── ModernTextField.java
    │   ├── LoginPanel.java
    │   ├── RegisterPanel.java
    │   ├── MainChatWindow.java
    │   ├── MainWindow.java
    │   └── PingMeApp.java   # Main entry point
    ├── main/               # Utilities
    │   └── DatabaseConnectionTest.java
    └── test/               # Essential tests only
        ├── SimpleIntegrationTest.java
        ├── FinalBackendTest.java
        └── ServiceTest.java
```

---

## 🧮 Database Design

**Tables:**
- `users`
- `friends`
- `messages`
- `groups`
- `group_members`

Refer to `sql/schema.sql` for the full schema.

---

## 👨‍💻 Team Roles

| Member | Role | Responsibilities |
| ------- | ---- | ---------------- |
| **Jinto Joseph** | Backend Developer & DB Architect | JDBC logic, SQL schema, server integration |
| **Lukson Akhi Elakattu** | Frontend Developer | Swing GUI, user experience, event handling |

---

## 🌿 Git Collaboration Workflow

```

main
├── backend-jinto
├── frontend-lukson
└── integration

````

### Example Commands
```bash
git checkout -b backend-jinto
git add .
git commit -m "Added login and registration backend"
git push origin backend-jinto
````

---

## 🧭 Setup & Installation

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/<your-username>/PingMe-ChatApp.git
cd PingMe-ChatApp
```

### 2️⃣ Create Database (PostgreSQL)

```sql
CREATE DATABASE pingme;
\c pingme;
\i sql/schema.sql;
```

### 3️⃣ Configure JDBC

Edit `DBConnection.java`:

```java
String url = "jdbc:postgresql://localhost:5432/pingme";
String user = "postgres";
String password = "your_password";
```

### 4️⃣ Compile & Run

```bash
javac -d bin src/**/*.java
java -cp bin main.Main
```

---

## 🖼️ Screenshots

| Screen                  | Preview                                  |
| ----------------------- | ---------------------------------------- |
| **Login Page**          | ![Login Screen](assets/login_screen.png) |
| **Chat Window**         | ![Chat Window](assets/chat_window.png)   |
| **Analytics Dashboard** | ![Chat Analytics](assets/analytics.png)  |

---

## 📈 Expected Outcome

✅ Secure authentication
✅ Friend request + chat system
✅ Message persistence
✅ Optional auto-delete messages
✅ Responsive UI

---

## 🚀 Future Enhancements

* 🌐 Real-time chat with WebSockets
* 📎 File & media sharing
* 😊 Emoji & reactions
* 🎙 Voice/Video call support
* 🤖 AI-based chat summarization

---

## 🏷️ Tagline

> 💬 *PingMe — Talk Freely. Stay Connected.*

---

## 🧾 License

This project is licensed under the [MIT License](LICENSE).

---

## 🧑‍🏫 Credits

Developed by
**Jinto Joseph** and **Lukson**
💡 *Karunya Institute of Technology & Sciences (2025)*

```

---

Would you like me to generate the **ZIP folder (PingMe-ChatApp)** with the folder structure and this README + SQL file inside, so you can directly upload it to GitHub or open it in IntelliJ?
```
