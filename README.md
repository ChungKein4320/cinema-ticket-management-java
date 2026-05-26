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
```

## Project Structure

```text
cinema-ticket-management-java/
├── README.md
├── .gitignore
├── data/
│   └── ALL.sql
├── docs/
│   └── screenshots/
├── lib/
│   ├── commons-7.2.5.jar
│   ├── font-asian-7.2.5.jar
│   ├── io-7.2.5.jar
│   ├── kernel-7.2.5.jar
│   ├── layout-7.2.5.jar
│   ├── slf4j-api-1.7.36.jar
│   ├── slf4j-simple-1.7.36.jar
│   └── sqljdbc42.jar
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

The database connection is configured in:

```text
src/connectDB/ConnectDB.java
```

Default connection target:

```text
jdbc:sqlserver://localhost:1433;
databaseName=QuanLyRapPhim;
encrypt=true;
trustServerCertificate=true;
```

Before running the application, make sure your local SQL Server username and password match the configuration in `ConnectDB.java`.

For a public GitHub repository, do not commit real database credentials. Use local testing credentials only.

## How to Run

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/cinema-ticket-management-java.git
cd cinema-ticket-management-java
```

### 2. Set up SQL Server

Open SQL Server Management Studio or another SQL Server client and run:

```text
data/ALL.sql
```

This creates the `QuanLyRapPhim` database and inserts demo records.

### 3. Configure database connection

Open:

```text
src/connectDB/ConnectDB.java
```

Update the SQL Server username and password according to your local environment.

Example:

```java
String user = "sa";
String pass = "your_local_password";
```

Do not commit real credentials.

### 4. Import project into Eclipse

Recommended IDE:

```text
Eclipse IDE for Java Developers
```

Steps:

```text
File -> Import -> Existing Projects into Workspace
Select project root folder
Finish
```

If needed, add all `.jar` files in `lib/` to the Java Build Path.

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

## Limitations

- This is a course project, not a production cinema system.
- Database credentials are configured locally.
- Passwords in the demo SQL script are plain text and only intended for local testing.
- The application is desktop-based and designed for staff-side usage only.

## Acknowledgement

This project was developed as a 4-member Java course project. My primary implementation responsibilities were movie management and statistics-related components, while I also reviewed and understood the remaining modules in the system.
