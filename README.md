# Cinema Ticket Management System

A staff-side Java Swing application for cinema ticket sales and operations. The
system covers movie and showtime management, employee records, seat selection,
ticket sales, PDF ticket output, and revenue/statistics views backed by SQL
Server.

This repository is a four-member university course project. It demonstrates a
desktop GUI integrated with a relational database through JDBC and the DAO
pattern; it is not presented as a production cinema platform.

## My Contributions

My primary implementation responsibilities were:

- `Phim.java` and `PhimDAO.java`: movie data, CRUD, and search.
- `ThongKeDAO.java`: revenue, ticket-volume, occupancy, movie, and employee
  statistics queries.
- `FormPhim.java` and `FormThongKe.java`: movie-management and statistics UI.

I also contributed to the project documentation and reviewed the complete
application workflow. Ticket selling and PDF output are system features, but
they are not listed as my primary implementation contributions.

## Main Features

- Staff/admin authentication and role-based navigation.
- Movie, showtime, and employee CRUD/search workflows.
- Seat selection, ticket creation, ticket history, and ticket cancellation.
- PDF ticket/invoice output with iText.
- Date-range revenue, ticket-volume, occupancy, top-movie, and staff-performance
  statistics.

## Engineering Highlights

- Maven dependency management with a pinned Maven Wrapper; third-party JARs are
  not committed.
- Database credentials loaded from an ignored local properties file or
  environment variables.
- One scoped JDBC connection per DAO operation, with `try-with-resources` for
  connection, statement, and result-set cleanup.
- Explicit commit/rollback boundaries for multi-step seat and ticket updates.
- Six H2-backed integration tests for movie CRUD and revenue/statistics logic;
  tests do not require a local SQL Server instance.

## Tech Stack

- Java 21 and Java Swing
- JDBC and SQL Server
- Maven and Maven Wrapper
- JUnit 5 and H2 for tests
- iText 7 for PDF output

## Project Structure

```text
cinema-ticket-management-java/
├── .mvn/wrapper/                 # pinned Maven Wrapper configuration
├── config/
│   └── db.properties.example     # safe local configuration template
├── data/
│   └── ALL.sql                   # SQL Server schema and demo data
├── docs/screenshots/             # application screenshots
├── src/
│   ├── connectDB/                # connection configuration/provider
│   ├── dao/                      # JDBC data-access layer
│   ├── entity/                   # domain entities
│   ├── gui/                      # Swing user interface
│   └── IMG/                      # UI images
├── tests/dao/                    # H2-backed DAO integration tests
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Prerequisites

- JDK 21 or newer.
- SQL Server for running the desktop application.
- SQL Server Management Studio or another SQL client for importing the schema.

Maven does not need to be installed globally because the repository includes a
wrapper.

## Quick Start

### 1. Clone the repository

```bash
git clone https://github.com/ChungKein4320/cinema-ticket-management-java.git
cd cinema-ticket-management-java
```

### 2. Create the local database

Run [`data/ALL.sql`](data/ALL.sql) in SQL Server. The script creates the
`QuanLyRapPhim` database and inserts demonstration data.

The seeded login accounts are for local demonstration only:

| Username | Password | Role |
|---|---|---|
| `admin` | `123` | admin |
| `nhanvien` | `123` | staff |

These are intentionally non-production credentials stored in the demo SQL
script. Do not reuse them in a real system.

### 3. Configure the database connection

On Windows PowerShell:

```powershell
Copy-Item config\db.properties.example config\db.properties
```

Edit the ignored `config/db.properties` file:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=QuanLyRapPhim;encrypt=true;trustServerCertificate=true
db.username=your_local_sql_server_username
db.password=your_local_sql_server_password
```

Alternatively, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. Environment
variables take precedence over the local properties file. A different config
path can be selected with the `cinema.db.config` Java system property.

### 4. Build and test

On Windows:

```powershell
.\mvnw.cmd clean test
```

On macOS or Linux:

```bash
./mvnw clean test
```

The expected result is six passing tests. Maven resolves iText, the SQL Server
JDBC driver, JUnit, and H2 from Maven Central.

### 5. Run the application

Import the repository as an existing Maven project in Eclipse or IntelliJ, then
run `src/gui/MainFrame.java`. The application validates the configured database
connection before opening the welcome screen.

## Automated Tests

| Test class | Coverage |
|---|---|
| `PhimDAOTest` | insert/read field preservation; update; normalized-name search; delete; missing ID |
| `ThongKeDAOTest` | date-range revenue; ticket/status filtering; show count; occupancy; daily ordering; empty range |

Each test creates an isolated H2 in-memory database in SQL Server compatibility
mode. Production code continues to use the SQL Server connection configured by
the user.

## Screenshots

### Login

![Login screen](docs/screenshots/login_screen.png)

### Movie Management

![Movie management](docs/screenshots/movie_management.png)

### Ticket Selling and Seat Selection

![Ticket selling](docs/screenshots/ticket_selling.png)

![Seat selection](docs/screenshots/seat_selection.png)

### Ticket Output and Statistics

![Ticket PDF](docs/screenshots/ticket_pdf.png)

![Statistics](docs/screenshots/statistics.png)

## Security and Limitations

- Real database credentials must remain in `config/db.properties` or environment
  variables and must never be committed.
- Earlier Git history contained a local SQL Server credential. Any password that
  was previously committed should be considered exposed and rotated.
- Demo account passwords in `data/ALL.sql` are plain text for coursework setup;
  the authentication design is not suitable for production.
- The application is a desktop course project and does not include production
  concerns such as password hashing, authorization hardening, migrations,
  connection pooling, or deployment automation.

## Acknowledgement

Developed by a four-member student team for the course topic "Quản lý bán vé tại
1 rạp chiếu phim." The contribution statement above distinguishes my primary
implementation work from the broader feature set delivered by the team.
