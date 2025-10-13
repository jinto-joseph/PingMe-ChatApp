# 🧪 PingMe ChatApp - Testing Guide

## 🚀 Quick Start Testing

### Option 1: Automated Testing (Recommended)
```bash
# Run the complete automated test script
./test_backend.sh
```

This script will:
- ✅ Check Java installation
- ✅ Install/configure PostgreSQL
- ✅ Create database and user
- ✅ Initialize schema
- ✅ Download JDBC driver
- ✅ Compile Java files
- ✅ Test all components
- ✅ Run the main application

### Option 2: Manual Step-by-Step Testing

#### Step 1: Install PostgreSQL
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib postgresql-client
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

#### Step 2: Create Database
```bash
sudo -u postgres psql
```
```sql
CREATE DATABASE pingme_db;
CREATE USER pingme_user WITH ENCRYPTED PASSWORD 'pingme_password';
GRANT ALL PRIVILEGES ON DATABASE pingme_db TO pingme_user;
ALTER USER pingme_user CREATEDB;
\q
```

#### Step 3: Initialize Schema
```bash
PGPASSWORD=pingme_password psql -h localhost -U pingme_user -d pingme_db -f sql/schema.sql
```

#### Step 4: Download JDBC Driver
```bash
mkdir -p lib
cd lib
wget https://jdbc.postgresql.org/download/postgresql-42.7.4.jar
cd ..
```

#### Step 5: Compile Java Files
```bash
javac -cp "lib/*:." src/database/*.java src/model/*.java src/service/*.java src/main/*.java src/test/*.java
```

#### Step 6: Test Database Connection
```bash
java -cp "lib/*:src" main.DatabaseConnectionTest
```

#### Step 7: Run Integration Tests
```bash
java -cp "lib/*:src" test.SimpleIntegrationTest
```

#### Step 8: Run Main Application
```bash
java -cp "lib/*:src" main.Main
```

## 🎯 Testing Checklist

### ✅ Database Tests
- [ ] PostgreSQL installed and running
- [ ] Database `pingme_db` created
- [ ] User `pingme_user` has proper permissions
- [ ] All tables created from schema.sql
- [ ] Sample data loaded successfully

### ✅ Connection Tests
- [ ] JDBC driver downloaded
- [ ] Database connection established
- [ ] Connection pool working
- [ ] Error handling functional

### ✅ Backend Components
- [ ] All Java files compile without errors
- [ ] Model classes (POJOs) working
- [ ] DAO classes functional
- [ ] Service layer operational
- [ ] Main application starts

### ✅ Functionality Tests
- [ ] User registration/login simulation
- [ ] Message sending/receiving simulation
- [ ] Friend system simulation
- [ ] Group management simulation
- [ ] Database cleanup working

## 🐛 Troubleshooting

### PostgreSQL Issues
```bash
# Check if PostgreSQL is running
sudo systemctl status postgresql

# Start PostgreSQL
sudo systemctl start postgresql

# Check database exists
sudo -u postgres psql -l | grep pingme_db

# Reset password if needed
sudo -u postgres psql -c "ALTER USER pingme_user PASSWORD 'pingme_password';"
```

### Java Compilation Issues
```bash
# Check Java version (need 17+)
java --version

# Check JDBC driver exists
ls -la lib/postgresql-*.jar

# Clean and recompile
rm -rf src/**/*.class
javac -cp "lib/*:." src/database/*.java src/model/*.java src/service/*.java src/main/*.java
```

### Connection Issues
```bash
# Test PostgreSQL connection directly
PGPASSWORD=pingme_password psql -h localhost -U pingme_user -d pingme_db -c "SELECT version();"

# Check PostgreSQL logs
sudo tail -f /var/log/postgresql/postgresql-*.log
```

## 📊 Expected Test Results

### ✅ Successful Test Output Should Show:
```
✅ Database connection successful
✅ Database schema is properly initialized
✅ All required tables present
✅ Services initialized successfully
✅ GUI initialized successfully
🚀 PingMe application started successfully!
```

### 📈 Database Statistics Should Show:
```
- users: X records
- messages: X records  
- friends: X records
- groups: X records
- group_members: X records
```

## 🔧 Manual Testing Commands

### Test Individual Components:
```bash
# Test only database connection
java -cp "lib/*:src" main.DatabaseConnectionTest

# Test basic integration
java -cp "lib/*:src" test.SimpleIntegrationTest

# Run main app with GUI
java -cp "lib/*:src" main.Main
```

### Database Queries for Manual Testing:
```sql
-- Connect to database
PGPASSWORD=pingme_password psql -h localhost -U pingme_user -d pingme_db

-- Check tables
\dt

-- View sample data
SELECT * FROM users LIMIT 5;
SELECT * FROM messages LIMIT 5;

-- Check user count
SELECT COUNT(*) FROM users;
```

## 🎉 Success Criteria

Your backend is working correctly if:
1. ✅ All compilation completes without errors
2. ✅ Database connection test passes
3. ✅ Integration tests complete successfully
4. ✅ Main application GUI opens without crashes
5. ✅ Database contains expected tables and sample data
6. ✅ No critical errors in console output

## 🚀 Next Steps After Testing

1. **If all tests pass**: Your backend is ready for frontend integration!
2. **If tests fail**: Use the troubleshooting section above
3. **For development**: Add more comprehensive unit tests
4. **For production**: Configure security settings and deployment

---

**Note**: The current GUI is a demo/testing interface. The actual frontend will be developed by Lukson Akhi Elakattu.
