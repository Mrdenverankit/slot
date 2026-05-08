# SlotSync — Appointment & Multi-Service Booking System

A complete Java Swing desktop application backed by MySQL, built in a clean MVC structure. Supports multiple service categories (Hotel, Healthcare, Salon, Consulting, Fitness, Education, Vehicle Service), role-based access (Admin / Staff / User), real-time slot availability with double-booking prevention, reports, and CSV export.

> This project is meant to be downloaded and run on **your own computer** with a JDK and MySQL. It cannot run inside the Replit web preview because Java Swing opens native desktop windows.

---

## 1. Prerequisites

Install on your machine:

| Tool | Version | Notes |
|---|---|---|
| **JDK** | 11 or newer | `java -version` and `javac -version` should both work |
| **MySQL Server** | 5.7 or 8.x | Running on `localhost:3306` |
| **MySQL Connector/J** | 8.0.x or newer | One JAR file (driver). Download from https://dev.mysql.com/downloads/connector/j/ — pick the **Platform Independent** ZIP/TAR |

After downloading the connector, copy the file `mysql-connector-j-X.X.X.jar` into the `lib/` folder of this project.

---

## 2. Database setup

Open a terminal and run:

```bash
mysql -u root -p < database/schema.sql
```

This creates the database `slotsync_system`, all tables, a default admin user, and sample services and slots.

**Default logins:**
- Admin:   `admin` / `admin123`
- User:    `demo`  / `demo123`

**New features in this version:**
- ⭐ Premium membership — 10% off every booking, gold badge in dashboard, upgrade button in Settings
- ✉ Help & Support panel — customers submit queries, admin replies, opens email client too
- 🕐 Booking screen now splits **Today (Same-Day)** and **Advance Booking** slots clearly
- 📞 Customer Support: +91 1800-123-4567 visible everywhere

If your MySQL user/password is not `root`/`root`, edit `src/com/slotsync/db/DBConnection.java` and update the `USER` and `PASS` constants.

---

## 3. Compile

### Linux / macOS

```bash
cd slotsync
mkdir -p out
javac -d out -cp "lib/*" $(find src -name "*.java")
```

### Windows (PowerShell)

```powershell
cd slotsync
mkdir out
$files = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -d out -cp "lib/*" $files
```

A helper script is included:

```bash
bash build.sh        # Linux / macOS
build.bat            # Windows
```

---

## 4. Run

### Linux / macOS
```bash
java -cp "out:lib/*" com.slotsync.Main
```

### Windows
```powershell
java -cp "out;lib/*" com.slotsync.Main
```

A helper script is included:

```bash
bash run.sh          # Linux / macOS
run.bat              # Windows
```

---

## 5. Project Structure

```
slotsync/
├── README.md
├── build.sh / build.bat        Compile helpers
├── run.sh   / run.bat          Launch helpers
├── database/
│   └── schema.sql              MySQL schema + seed data
├── lib/                        Drop mysql-connector-j-*.jar here
└── src/com/slotsync/
    ├── Main.java               Entry point
    ├── db/
    │   └── DBConnection.java   JDBC connection factory
    ├── model/                  POJOs (User, Service, Slot, Booking)
    ├── dao/                    Data access (UserDAO, ServiceDAO, SlotDAO, BookingDAO)
    ├── util/                   SessionManager, UIUtils
    └── ui/
        ├── LoginUI.java
        ├── RegisterUI.java
        ├── DashboardUI.java     Sidebar + topbar + CardLayout shell
        └── panels/
            ├── DashboardHomePanel.java   Stats cards
            ├── BookingPanel.java         Multi-service booking form
            ├── MyBookingsPanel.java      JTable + cancel/reschedule
            ├── SlotManagementPanel.java  CRUD slots (Admin/Staff)
            ├── ServicesPanel.java        CRUD services (Admin/Staff)
            ├── UsersPanel.java           CRUD users (Admin only)
            ├── ReportsPanel.java         Analytics + CSV export
            └── SettingsPanel.java        Profile + change password
```

---

## 6. Features

### Authentication
- Login with username **or** email
- Register with role selection (Admin / Staff / User)
- Input validation (email regex, mobile digits, password length, password confirm)
- Errors shown via `JOptionPane`

### Dashboard
- Sidebar navigation with hover effects (CardLayout)
- Top navbar with welcome message + live date/time clock
- Stats cards: Total Appointments, Today's Bookings, Active Slots, Available Services, Pending Requests, Revenue

### Multi-Service Booking
The same booking flow handles every category. Out of the box:
- Hotel (Single / Deluxe rooms)
- Healthcare (Doctor / Dentist appointments)
- Salon (Haircut / Facial)
- Consulting (Business meetings)
- Fitness (Personal trainer)
- Education (Classes)
- Vehicle Service (Car wash)

Add new categories simply by inserting rows into the `services` table.

### Slot Management
- Real-time availability (green/red buttons)
- Atomic `tryReserve` prevents double-booking
- Capacity-based slots (more than one user per slot if allowed)

### Bookings
- JTable view of personal bookings (Admin sees all)
- Cancel and reschedule actions
- Status workflow: PENDING / CONFIRMED / CANCELLED / COMPLETED

### Admin Tools
- Users CRUD with role changes
- Services CRUD with search/filter
- Slots CRUD

### Reports
- Most popular services
- Bookings by day (last 14 days)
- Total revenue
- CSV export

### Settings
- Update profile (name / email / mobile)
- Change password (with current-password check)

---

## 7. Tech Stack

- Java 11+ (Swing GUI)
- MySQL 5.7 / 8.x
- JDBC (MySQL Connector/J)
- MVC architecture (model / dao / ui)
- No build tool required (plain `javac`); easy to convert to Maven/Gradle if desired

---

## 8. Notes & Tips

- Passwords are stored in plain text for simplicity. For production, hash with BCrypt.
- The Replit preview cannot show Swing windows; download this folder and run locally.
- To reset the database, re-run the schema script — it drops and recreates `slotsync_system`.
- For dark mode or charts, plug in FlatLaf and JFreeChart respectively.
