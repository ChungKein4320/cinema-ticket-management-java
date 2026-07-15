# Cinema Ticket Management System

A Java Swing desktop application for managing ticket sales at a cinema.

This was a 4-member Java course project. The system is designed for cinema staff, not for customers. It supports movie management, showtime management, employee management, seat/ticket selling, ticket printing, ticket history, and basic revenue/statistics features.

## Project Context

Course project topic:

```text
Quản lý bán vé tại 1 rạp chiếu phim
```

The assignment required a staff-side management application with CRUD operations, search, invoice/ticket creation, basic statistics, database design, class diagram, implementation screenshots, and Java coding convention.

## My Contributions

This was a group project. My main contributions were:

```text
- Phim.java
- PhimDAO.java
- ThongKeDAO.java
- FormPhim.java
- FormThongKe.java
```

I also participated in the project documentation and reviewed the remaining modules to understand the full system workflow.

## Features

### Authentication

- Staff/admin login
- Role-based menu behavior

### Movie Management

- Add movies
- Update movie information
- Delete movies
- Search movies
- View movie list

### Showtime Management

- Manage movie showtimes
- Assign movies to rooms and time slots
- View showtime details

### Employee Management

- Manage employee information
- Add, update, delete, and search employees

### Ticket Selling

- Select showtime
- Select seats
- Create movie tickets
- Save ticket records to the database

### Ticket List

- View sold tickets
- Search ticket records
- Review ticket details

### Ticket Printing

- Generate ticket/invoice PDF output

### Statistics

- Basic cinema statistics
- Revenue/statistical views
- Movie-related statistics

## Tech Stack

```text
Java
Java Swing
JDBC
SQL Server
DAO Pattern
iText PDF library
Eclipse IDE
Maven
```

## Project Structure

```text
cinema-ticket-management-java/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── config/
│   └── db.properties.example
├── README.md
├── .gitignore
├── data/
│   └── ALL.sql
├── docs/
│   └── screenshots/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src/
    ├── IMG/
    ├── connectDB/
    │   └── ConnectDB.java
    ├── dao/
    │   ├── GheDAO.java
    │   ├── NhanVienDAO.java
    │   ├── PhimDAO.java
    │   ├── SuatChieuDAO.java
    │   ├── TaiKhoanDAO.java
    │   ├── ThongKeDAO.java
    │   └── VeDAO.java
    ├── entity/
    │   ├── Ghe.java
    │   ├── NhanVien.java
    │   ├── Phim.java
    │   ├── Phong.java
    │   ├── SuatChieu.java
    │   ├── TaiKhoan.java
    │   └── Ve.java
    └── gui/
        ├── FormDanhSachVe.java
        ├── FormInVe.java
        ├── FormNhanVien.java
        ├── FormPhim.java
        ├── FormSuatChieu.java
        ├── FormThongKe.java
        ├── FormVe.java
        ├── MainFrame.java
        ├── Menu.java
        ├── SeatDialog.java
        └── SignIn.java
```

## Database Setup

The database script is located at:

```text
data/ALL.sql
```

The script creates the database:

```text
QuanLyRapPhim
```

and inserts demo data for accounts, employees, movies, rooms, seats, showtimes, and tickets.

### Demo Accounts

The SQL script includes demo accounts for local testing:

| Username | Password | Role |
|---|---|---|
| admin | 123 | admin |
| nhanvien | 123 | nhanVien |

These accounts are for local demo/testing only.

## Database Connection

The repository contains a safe configuration template:

```text
config/db.properties.example
```

Default connection target:

```text
jdbc:sqlserver://localhost:1433;
databaseName=QuanLyRapPhim;
encrypt=true;
trustServerCertificate=true;
```

Copy the template to `config/db.properties` and enter credentials for your local SQL Server. The real file is excluded by `.gitignore`.

You can instead provide `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as environment variables. Environment variables take precedence over the local properties file.

## How to Run

Maven Wrapper is the preferred build path. Dependencies are resolved from Maven Central and third-party JAR files are not committed to the repository.

### Build with Maven

Requirements:

```text
JDK 21 or newer
```

From the repository root:

```powershell
.\mvnw.cmd clean compile
```

On macOS or Linux, use `./mvnw clean compile`. The wrapper downloads the pinned Maven version when needed. The `pom.xml` maps the existing `src/` directory as the Maven source root and resolves iText, Microsoft SQL Server JDBC, and SLF4J from Maven Central.

### 1. Clone the repository

```bash
git clone https://github.com/ChungKein4320/cinema-ticket-management-java.git
cd cinema-ticket-management-java
```

### 2. Set up SQL Server

Open SQL Server Management Studio or another SQL Server client and run:

```text
data/ALL.sql
```

This creates the `QuanLyRapPhim` database and inserts demo records.

### 3. Configure database connection

Create the ignored local configuration:

```powershell
Copy-Item config\db.properties.example config\db.properties
```

Then update `config/db.properties` according to your local environment:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=QuanLyRapPhim;encrypt=true;trustServerCertificate=true
db.username=your_local_sql_server_username
db.password=your_local_sql_server_password
```

Do not commit `config/db.properties`. For another location, start Java with `-Dcinema.db.config=C:\path\to\db.properties`.

### 4. Import project into Eclipse

Recommended IDE:

```text
Eclipse IDE for Java Developers
```

Steps:

```text
File -> Import -> Existing Maven Projects
Select project root folder
Finish
```

Eclipse Maven integration reads dependencies from `pom.xml`; no manual Java Build Path configuration is required.

### 5. Run the application

Run:

```text
src/gui/MainFrame.java
```

The application opens the welcome screen. Click login and use one of the demo accounts.

## Main Classes

### Entity Layer

| Class | Description |
|---|---|
| `Phim.java` | Movie entity |
| `NhanVien.java` | Employee entity |
| `SuatChieu.java` | Showtime entity |
| `Ghe.java` | Seat entity |
| `Phong.java` | Room entity |
| `Ve.java` | Ticket entity |
| `TaiKhoan.java` | Account entity |

### DAO Layer

| Class | Description |
|---|---|
| `PhimDAO.java` | Movie CRUD and search logic |
| `NhanVienDAO.java` | Employee data access |
| `SuatChieuDAO.java` | Showtime data access |
| `GheDAO.java` | Seat data access |
| `VeDAO.java` | Ticket data access |
| `TaiKhoanDAO.java` | Login/account data access |
| `ThongKeDAO.java` | Statistics queries |

### GUI Layer

| Class | Description |
|---|---|
| `MainFrame.java` | Application entry screen |
| `SignIn.java` | Login screen |
| `Menu.java` | Main navigation frame |
| `FormPhim.java` | Movie management UI |
| `FormSuatChieu.java` | Showtime management UI |
| `FormVe.java` | Ticket selling UI |
| `FormDanhSachVe.java` | Ticket list UI |
| `FormNhanVien.java` | Employee management UI |
| `FormThongKe.java` | Statistics UI |
| `FormInVe.java` | Ticket/PDF output UI |
| `SeatDialog.java` | Seat selection dialog |

## Screenshots

### Login Screen

![Login Screen](docs/screenshots/login_screen.png)

### Movie Management

![Movie Management](docs/screenshots/movie_management.png)

### Ticket Selling

![Ticket Selling](docs/screenshots/ticket_selling.png)

### Seat Selection

![Seat Selection](docs/screenshots/seat_selection.png)

### Ticket Output

![Ticket Output](docs/screenshots/ticket_pdf.png)

### Statistics

![Statistics](docs/screenshots/statistics.png)

## GitHub Notes

Before committing, do not include generated files such as:

```text
bin/
*.class
IN/
*.pdf
```

Recommended `.gitignore` entries:

```gitignore
bin/
target/
out/
*.class

.metadata/
.settings/
.classpath
.project

.idea/
*.iml
.vscode/

IN/
*.pdf
*.log

.env
*.properties
```

If this repository is public, make sure there are no real passwords, tokens, or private data in the code.

Earlier revisions stored a local SQL Server credential in `ConnectDB.java`. The current source loads credentials from ignored local configuration or environment variables, but Git history may retain older values. Rotate any database password that has ever been committed.

## Limitations

- This is a course project, not a production cinema system.
- Database credentials are configured locally.
- Passwords in the demo SQL script are plain text and only intended for local testing.
- The application is desktop-based and designed for staff-side usage only.

## Acknowledgement

This project was developed as a 4-member Java course project. My primary implementation responsibilities were movie management and statistics-related components, while I also reviewed and understood the remaining modules in the system.
