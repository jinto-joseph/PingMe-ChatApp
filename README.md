# PingMe-ChatApp

# 💬 PingMe — Instant Messaging. Simple. Smart. Secure.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Swing](https://img.shields.io/badge/Java%20Swing-GUI-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-lightblue)
![License](https://img.shields.io/badge/License-MIT-green)
![Status](https://img.shields.io/badge/Status-Production%20Ready-brightgreen)

> **PingMe** is a modern Java-based chat application featuring a **WhatsApp-inspired GUI** built with **Java Swing**, **JDBC**, and **PostgreSQL**.  
> Designed with a professional interface for private and group chats, PingMe delivers a seamless messaging experience with modern UI components and robust backend integration.

---

## 🧠 Overview

**PingMe** is a production-ready **instant messaging application** featuring a modern WhatsApp-style interface that delivers professional messaging capabilities.  
Built with **Java Swing** and **PostgreSQL**, it follows the **MVC (Model–View–Controller)** architecture with custom UI components for an enhanced user experience.

### 🔑 Core Features
- 🎨 **Modern WhatsApp-Style Interface** with custom UI components
- 🔐 **Secure Authentication** with login and registration
- 💬 **Real-Time Chat Interface** with message bubbles and timestamps  
- 👥 **Friend Management System** with contact lists
- 🎯 **Professional UI Components** (ModernButton, ModernTextField)
- 🌙 **Dark Theme Support** with hover effects and animations
- � **Responsive Layout** with three-panel chat design
- 💾 **PostgreSQL Integration** with JDBC connectivity
- ⚡ **Asynchronous Operations** with SwingWorker implementation  

---

## 🧩 Architecture Overview

```
┌─────────────────────────────────────────┐
│           Modern GUI Layer              │
│  ┌─────────────┐  ┌─────────────────┐   │
│  │ Custom UI   │  │ WhatsApp-Style  │   │
│  │ Components  │  │ Chat Interface  │   │
│  └─────────────┘  └─────────────────┘   │
└─────────────┬───────────────────────────┘
              │
┌─────────────▼───────────────────────────┐
│         Service Layer (MVC)             │
│  ┌─────────────┐  ┌─────────────────┐   │
│  │ AuthService │  │ ChatService     │   │
│  │ UserService │  │ FriendService   │   │
│  └─────────────┘  └─────────────────┘   │
└─────────────┬───────────────────────────┘
              │
┌─────────────▼───────────────────────────┐
│         Database Layer                  │
│         PostgreSQL + JDBC               │
└─────────────────────────────────────────┘
```

---

## 🎨 Custom UI Components

### ModernButton.java
- 🎯 **Rounded corners** with customizable radius
- 🌈 **Hover effects** with smooth color transitions  
- ⚡ **Click animations** with visual feedback
- 🎨 **Customizable colors** for different button types

### ModernTextField.java  
- 🔍 **Focus indicators** with border highlighting
- 📝 **Placeholder text** support with fade effects
- 🎭 **Custom styling** with rounded borders
- ⌨️ **Enhanced input handling** for better UX

### WhatsApp-Style Chat Interface
- 📱 **Three-panel layout**: Sidebar + Chat List + Message Area
- 💬 **Message bubbles** with sender identification
- ⏰ **Timestamps** for message tracking
- 👤 **User avatars** in contact lists
- 🎨 **Professional color scheme** (#128C7E, #25D366, #075E54)

---

## ⚙️ Tech Stack

| Layer | Technology | Details |
| ------ | ----------- | ------- |
| **Programming** | Java (JDK 17+) | Modern Java features with lambda expressions |
| **GUI Framework** | Java Swing | Custom components with modern styling |
| **UI Components** | Custom Swing Components | ModernButton, ModernTextField with animations |
| **Look & Feel** | Nimbus + Custom Styling | Professional dark theme design |
| **Database** | PostgreSQL 13+ | Relational database with ACID compliance |
| **Connectivity** | JDBC Driver | PostgreSQL JDBC 42.7.2 |
| **Architecture** | MVC Pattern | Clean separation of concerns |
| **Async Processing** | SwingWorker | Non-blocking UI operations |
| **Version Control** | Git + GitHub | Professional development workflow |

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

## 👨‍💻 Development Team

| Member | Primary Role | Key Contributions |
| ------- | ---- | ---------------- |
| **Jinto Joseph** | Full-Stack Developer & Architect | Backend services, database design, modern GUI implementation, custom UI components |
| **Lukson Akhi Elakattu** | Frontend Collaborator | Initial UI concepts, user experience design consultation |

### 🏗️ Current Implementation Status
- ✅ **Backend Services**: Complete with authentication, chat, and friend management
- ✅ **Modern GUI**: WhatsApp-style interface with custom components  
- ✅ **Database Integration**: PostgreSQL with JDBC connectivity
- ✅ **Custom UI Components**: Professional styling with hover effects
- ✅ **Production Ready**: Fully functional chat application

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

### 1️⃣ Prerequisites
- **Java JDK 17+** installed
- **PostgreSQL** database server
- **Git** for version control

### 2️⃣ Clone the Repository

```bash
git clone https://github.com/jinto-joseph/PingMe-ChatApp.git
cd PingMe-ChatApp
```

### 3️⃣ Database Setup

```sql
# Connect to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE pingme;
\c pingme;

# Import schema
\i sql/schema.sql;
```

### 4️⃣ Configure Database Connection

Edit `src/database/DBConnection.java`:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/pingme";
private static final String USER = "postgres";  // Your PostgreSQL username
private static final String PASSWORD = "your_password";  // Your PostgreSQL password
```

### 5️⃣ Compile & Run Application

```bash
# Compile all Java files
javac -cp "lib/*:src" src/gui/components/*.java src/gui/*.java

# Run the application
java -cp "lib/*:src" gui.PingMeApp
```

### 6️⃣ Quick Start Demo

The application includes demo credentials for testing:
- **Username**: `demo`
- **Password**: `demo123`

Or register a new account through the registration panel.

---

## 🖼️ Application Screenshots

| Feature                  | Description                                  |
| ----------------------- | ---------------------------------------- |
| **Modern Login Interface** | Clean login form with custom styled components and hover effects |
| **Registration Panel** | Multi-field registration with validation and professional styling |
| **WhatsApp-Style Chat** | Three-panel layout with sidebar navigation, contact list, and message bubbles |
| **Custom UI Components** | ModernButton and ModernTextField with animations and focus states |
| **Dark Theme Design** | Professional color scheme inspired by modern messaging apps |

### 🎨 UI Features
- 🎯 **Custom Components**: Rounded corners, hover effects, and smooth animations
- 🌙 **Modern Color Scheme**: Dark theme with WhatsApp-inspired colors (#128C7E, #25D366)
- 📱 **Responsive Layout**: Adaptive design that works across different screen sizes
- ⚡ **Interactive Elements**: Real-time feedback on buttons and form inputs

---

## 📈 Current Features & Capabilities

### ✅ Implemented Features
- 🔐 **Secure Authentication System** with login and registration
- 🎨 **Modern WhatsApp-Style Interface** with professional design
- 💬 **Chat Interface** with message bubbles and timestamps
- 👥 **Friend Management** with contact list and friend requests
- 🎯 **Custom UI Components** with hover effects and animations
- 🌙 **Dark Theme** with modern color schemes
- ⚡ **Asynchronous Operations** for smooth user experience
- 💾 **PostgreSQL Integration** for data persistence
- 📱 **Responsive Three-Panel Layout** for optimal chat experience

### 🔧 Technical Implementation
- **MVC Architecture** for clean code separation
- **SwingWorker** for non-blocking UI operations  
- **Custom Painting** for rounded corners and modern styling
- **Event-Driven Design** for real-time UI updates
- **JDBC Integration** for database connectivity

---

## 🚀 Future Enhancements

### 🔮 Planned Features
- 🌐 **Real-Time Messaging** with WebSocket integration
- 📎 **File & Media Sharing** with drag-and-drop support  
- 😊 **Emoji Support** and message reactions
- 🔔 **Push Notifications** for new messages
- 👥 **Group Chat Management** with admin controls
- 🎙️ **Voice/Video Calling** integration
- 📱 **Mobile App Version** (Android/iOS)
- 🌍 **Multi-Language Support** and internationalization

### 🏗️ Technical Roadmap
- **WebSocket Implementation** for real-time communication
- **Spring Boot Migration** for enhanced backend capabilities
- **REST API Development** for cross-platform compatibility
- **Database Optimization** with connection pooling
- **Security Enhancements** with encryption and JWT tokens

---

## 🏷️ Tagline

> 💬 *PingMe — Talk Freely. Stay Connected.*

---

## 🧾 License

This project is licensed under the [MIT License](LICENSE).

---

## � Development & Credits

**Primary Developer**: **Jinto Joseph**  
**Collaborative Partner**: **Lukson Akhi Elakattu**  
**Institution**: *Karunya Institute of Technology & Sciences*  
**Year**: *2025*

### 📚 Learning Outcomes
This project demonstrates:
- **Modern Java Swing Development** with custom UI components
- **MVC Architecture Implementation** for scalable applications  
- **Database Integration** with PostgreSQL and JDBC
- **Professional Git Workflow** and version control practices
- **UI/UX Design Principles** inspired by popular messaging apps

### 🌟 Acknowledgments
Special thanks to the open-source community and modern messaging applications like WhatsApp, Telegram, and Discord for UI/UX inspiration.

```

---

Would you like me to generate the **ZIP folder (PingMe-ChatApp)** with the folder structure and this README + SQL file inside, so you can directly upload it to GitHub or open it in IntelliJ?
```
