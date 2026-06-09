# Smart Agriculture Management System

A Java Swing desktop application with MySQL (JDBC) for managing farm operations.

## Project Structure
```
SmartAgriculture/
├── src/
│   ├── DBConnection.java       - MySQL JDBC connection manager
│   ├── LoginUI.java            - Login screen (entry point)
│   ├── RegisterUI.java         - Farmer/Admin registration
│   ├── DashboardUI.java        - Main dashboard with stats & navigation
│   ├── CropManagementUI.java   - CRUD for crop records
│   ├── CropSuggestionUI.java   - Smart crop recommendation engine
│   ├── WeatherUI.java          - Static weather info by region
│   ├── FertilizerUI.java       - Fertilizer recommendation system
│   ├── MarketUI.java           - Market prices module
│   ├── EquipmentUI.java        - Equipment management & rental
│   ├── ReportUI.java           - Report generation module
│   └── AdminUI.java            - Admin control panel
└── database/
    └── smart_agriculture.sql   - Database schema + seed data
```

## Setup Instructions

### 1. Database Setup
1. Open MySQL Workbench or phpMyAdmin
2. Run the SQL file: `database/smart_agriculture.sql`
3. This creates the database, all tables, and sample data

### 2. Configure DB Connection
Open `src/DBConnection.java` and update:
```java
private static final String USER = "root";       // your MySQL username
private static final String PASSWORD = "";        // your MySQL password
```

### 3. Add MySQL JDBC Driver
Download `mysql-connector-j-8.x.x.jar` from:
https://dev.mysql.com/downloads/connector/j/

### 4. Compile & Run

**Using Command Line:**
```bash
# From SmartAgriculture/src/ directory
javac -cp .;path/to/mysql-connector.jar *.java
java -cp .;path/to/mysql-connector.jar LoginUI
```

**Using IDE (IntelliJ / Eclipse):**
1. Create a new Java project
2. Add all `.java` files from `src/`
3. Add the MySQL connector JAR to the project classpath
4. Run `LoginUI.java` as the main class

## Default Login
- Username: `admin`
- Password: `admin123`
- Role: Admin

## Features
| Module | Description |
|--------|-------------|
| Login/Register | Role-based auth (Admin/Farmer) |
| Dashboard | Stats cards, quick overview |
| Crop Management | Full CRUD for crop records |
| Crop Suggestion | AI-like recommendation by soil/water/season |
| Weather Info | Static regional weather data |
| Fertilizer | Organic & chemical recommendations |
| Market Prices | Crop prices with demand status |
| Equipment | Add/manage farming tools & rental |
| Reports | Generate & view farming reports |
| Admin Panel | Manage users, crops, system stats |

## Database Tables
- `users` - Farmer and admin accounts
- `crops` - Crop records per farmer
- `fertilizers` - Fertilizer recommendations
- `market_prices` - Crop market prices
- `equipment` - Farming equipment
- `reports` - Generated farm reports
