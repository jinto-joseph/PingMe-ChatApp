# PingMe ChatApp - Testing Guide

## 🔧 Environment Setup

### 1. Install PostgreSQL
```bash
# Update package list
sudo apt update

# Install PostgreSQL and additional tools
sudo apt install postgresql postgresql-contrib postgresql-client

# Start PostgreSQL service
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Check status
sudo systemctl status postgresql
```

### 2. Configure PostgreSQL Database
```bash
# Switch to postgres user
sudo -u postgres psql

# In PostgreSQL shell, run these commands:
CREATE DATABASE pingme_db;
CREATE USER pingme_user WITH ENCRYPTED PASSWORD 'pingme_password';
GRANT ALL PRIVILEGES ON DATABASE pingme_db TO pingme_user;
ALTER USER pingme_user CREATEDB;
\q
```

### 3. Initialize Database Schema
```bash
# Run the schema file
psql -h localhost -U pingme_user -d pingme_db -f sql/schema.sql
```

### 4. Download PostgreSQL JDBC Driver
```bash
# Create lib directory
mkdir -p lib

# Download PostgreSQL JDBC driver
cd lib
wget https://jdbc.postgresql.org/download/postgresql-42.7.4.jar
cd ..
```

## 🧪 Testing Phases

### Phase 1: Compilation Test
```bash
# Compile all Java files
javac -cp "lib/*:." src/database/*.java src/model/*.java src/service/*.java src/main/*.java
```

### Phase 2: Database Connection Test
```bash
# Test database connection (we'll create a simple test)
java -cp "lib/*:src" main.DatabaseConnectionTest
```

### Phase 3: Individual Component Tests
```bash
# Test each component separately
java -cp "lib/*:src" test.ModelTest
java -cp "lib/*:src" test.DAOTest  
java -cp "lib/*:src" test.ServiceTest
```

### Phase 4: Full Application Test
```bash
# Run the main application
java -cp "lib/*:src" main.Main
```

## 🎯 Test Scenarios

### Database Tests
- [ ] Connection establishment
- [ ] Schema validation
- [ ] CRUD operations
- [ ] Transaction handling

### Authentication Tests
- [ ] User registration
- [ ] Password hashing
- [ ] Login validation
- [ ] Session management

### Messaging Tests
- [ ] Send messages
- [ ] Receive messages
- [ ] Ephemeral messages
- [ ] Message cleanup

### Friend System Tests
- [ ] Send friend requests
- [ ] Accept/decline requests
- [ ] Friend list management

### Group Tests
- [ ] Create groups
- [ ] Add/remove members
- [ ] Role management
- [ ] Group messaging

## 🚨 Troubleshooting

### Common Issues
1. **PostgreSQL connection failed**: Check if PostgreSQL is running
2. **Class not found**: Verify JDBC driver is in lib folder
3. **Permission denied**: Check database user permissions
4. **Port conflicts**: Default PostgreSQL port is 5432

### Log Files
- Application logs: Check console output
- PostgreSQL logs: `/var/log/postgresql/`