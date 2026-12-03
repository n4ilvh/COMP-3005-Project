# COMP 3005 – Gym Management System

A gym management application built with Java, Maven, JDBC and PostgreSQL, hosted on Carleton University's OpenStack server.
Demo video: 

## Prerequisites

- Java JDK 17 or higher
- Apache Maven, Git and an SSH client
- Authorized OpenStack SSH access and PostgreSQL credentials

### Windows (PowerShell)

Install a JDK and Maven if missing. With Windows Package Manager, for example:

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install Apache.Maven
winget install Git.Git
```

If Maven is unavailable through winget, download it from https://maven.apache.org/download.cgi, extract it and add its `bin` directory to PATH. Set `JAVA_HOME` to the JDK directory if needed. Enable OpenSSH Client in Windows Optional Features if `ssh` is missing. Reopen PowerShell after installation.

### macOS (Terminal)

With Homebrew installed:

```bash
brew install --cask temurin@21
brew install maven git
```

On either OS, verify:

```bash
java -version
mvn -version
git --version
ssh -V
```

## 1. Clone the repository

```bash
git clone <repository-url>
cd COMP-3005-Project
```

Replace the placeholder with the group's repository URL.

## 2. Establish an SSH tunnel

In a separate terminal on either OS:

```bash
ssh -N -o ExitOnForwardFailure=yes -L 5433:localhost:5432 YOUR_USERNAME@134.117.135.225
```

Replace `YOUR_USERNAME` with your authorized VM username. Authenticate when prompted. A blank terminal is normal; keep it open while using the application.

## 3. Configure environment variables

In a second terminal, navigate to the project root (beside `pom.xml`). Create `.env` manually or copy the template if present.

Windows:

```powershell
Copy-Item .env.example .env
```

macOS:

```bash
cp .env.example .env
```

Edit `.env`:

```ini
DB_URL=jdbc:postgresql://localhost:5433/gym_management
DB_USER=postgres
DB_PASSWORD=YOUR_DATABASE_PASSWORD
```

Use the actual database name and authorized credentials. The PostgreSQL password may differ from the SSH password. Do not commit `.env`.

## 4. Database setup

The shared database should already be initialized. For a new empty database only, execute `sql/DDL.sql` followed by `sql/DML.sql` in pgAdmin. Do not rerun these scripts on the populated shared database. The sample data assumes fresh generated IDs.

## 5. Compile

On either OS, from the project root:

```bash
mvn clean compile
```

Maven downloads the PostgreSQL JDBC and dotenv-java dependencies. Expect `[INFO] BUILD SUCCESS`.

## 6. Run the application

### Windows 

Test the main entry point:

```powershell
mvn compile exec:java "-Dexec.mainClass=Main"
```

Run the member module independently:

```powershell
mvn compile exec:java "-Dexec.mainClass=MemberMain"
```

Keep the quotes around the entire `-Dexec.mainClass=...` argument to avoid PowerShell splitting it.

### macOS

Test the main entry point:

```bash
mvn compile exec:java -Dexec.mainClass=Main
```

Run the member module independently:

```bash
mvn compile exec:java -Dexec.mainClass=MemberMain
```

The original `Main` tests the database connection and prints `Connected to PostgreSQL!`. Once the group integrates its menus, use `Main` for the combined application. Until then, use `MemberMain` for member functionality.

In the member menu, select an existing member ID or register a new member. Choose option 8 for the dashboard, 9 for PT scheduling, or 10 for group classes. Account selection by ID is for demonstration, not secure authentication.

## Project structure

```text
COMP-3005-Project/
├── src/main/java/
│   ├── Main.java
│   ├── Database.java
│   ├── MemberMain.java
│   ├── MemberDAO.java
│   ├── MemberService.java
│   └── MemberMenu.java
├── sql/
│   ├── DDL.sql
│   └── DML.sql
├── .env                 # Local only
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

Trainer and admin files are maintained by their respective owners; their actual filenames and entry points must be confirmed before integration.

## Troubleshooting

| Error | Possible solution |
|---|---|
| `mvn` not recognized / command not found | Install Maven, configure PATH and reopen the terminal. |
| `Unknown lifecycle phase ".mainClass=Main"` | Quote the entire Maven `-Dexec.mainClass=Main` argument in PowerShell. |
| `Connection refused` | Verify the SSH tunnel and remote database are running. |
| `Password authentication failed` | Verify PostgreSQL credentials. |
| `Permission denied` | Verify SSH credentials or private key. |
| `Database does not exist` | Check the database name in `.env`. |
| `ClassNotFoundException` | Compile again and check the entry point and Java file locations. |
| `Address already in use` | Close the existing tunnel or change the local port in both SSH and `.env`. |
| `DotenvException` | Ensure `.env` exists in the project root. |
| `No suitable driver` | Check the JDBC URL and Maven dependencies. |
| `relation does not exist` / `column does not exist` | Verify that `.env` points to the normalized database. |

Check the local tunnel port on Windows:

```powershell
Test-NetConnection localhost -Port 5433
```

On macOS:

```bash
lsof -nP -iTCP:5433 -sTCP:LISTEN
```

A listening local port does not by itself prove PostgreSQL authentication works.

## Disconnecting

Exit the application, then press Ctrl+C in the SSH terminal. Reestablish the tunnel before running again.

## Security

- Never commit database credentials or SSH private keys.
- Keep `.env` excluded from version control.
- Use the SSH tunnel instead of exposing PostgreSQL publicly.
- Do not reset or delete shared database records without consulting the group.

## Demo video

Add the accessible final demonstration video link here before submission.


## Group responsibilities and integration

| Role | Planned operations |
|---|---|
| Member | Registration, profile management, health history, dashboard, PT scheduling, group class registration |
| Trainer | Set availability, schedule view, authorized member lookup |
| Admin | Room booking, equipment maintenance, class management, billing and payment |

The member module is implemented; trainer/admin implementation status is not verified. The team needs at least 12 distinct SQL-backed operations overall, including at least 4 member, 2 trainer and 2 admin operations. Demonstrate both success and failure for each implemented operation.

### Shared code and database conventions

- Use `Database.connect()` and prepared statements; close JDBC resources with try-with-resources.
- Use the normalized DDL column names; do not restore composite types.
- Use `scheduled`, `cancelled`, `completed` for class/PT status; `available`, `unavailable` for rooms.
- Scheduling timestamps are database-local timestamps; agree on the server timezone and display it consistently. Intervals are half-open: overlap means `existing.start_at < requested.end_at AND existing.end_at > requested.start_at`.
- Member scheduling writes lock `Trainer_Availability, Room, Group_Fitness_Class, PT_Session, Class_Registration` in that order using `SHARE ROW EXCLUSIVE` inside a transaction. Trainer/admin scheduling writers should use the same protocol and revalidate conflicts before committing. This is a simple coarse-grained strategy for the course project, not a substitute for database-wide constraints. Validate changes to availability, room status/capacity, class times and class capacity against existing bookings. The registration trigger alone does not enforce all these rules.
- PT assumes exclusive room use and capacity for two people. Group class capacity counts registered members; agree whether staff count toward physical capacity.
- Trainers must restrict member lookup to assigned clients. Attendance updates belong to an authorized trainer/admin workflow. Payments are simulated.

### Integrating the CLI

Keep one Scanner for the entire application. In the combined Main menu, the member branch can call `new MemberMenu(scanner).start();`. Agree on equivalent trainer/admin entry points with their owners, then wire them into Main. Do not close the shared Scanner inside a role menu. The supplied Main currently only tests the connection; no trainer/admin entry points are assumed. Run the combined Main command above once integration is complete.

### Git workflow

Work on separate feature branches, pull shared changes before integrating, and open a pull request for review. For example, from an up-to-date main branch:

```bash
git switch -c feature/member
# edit and test files
git add src/main/java/MemberDAO.java src/main/java/MemberService.java src/main/java/MemberMenu.java src/main/java/MemberMain.java README.md
git commit -m "Complete member operations"
git push -u origin feature/member
```

If the branch already exists, use `git switch feature/member` instead. Coordinate edits to Main, DDL, DML and README. Never commit .env or generated target/ files.

## Member demonstration and testing

Use a dedicated test database or coordinate test records with the team. Fresh DML creates members 1–4 and classes 1–3. Dates are relative to the day DML ran; inspect actual availability before booking. If dates have expired, create new future test slots rather than resetting the shared database.

| Operation | Success case | Failure case |
|---|---|---|
| Registration | New unique email | Duplicate email |
| Profile | Update contact or goal | Invalid email or negative target |
| Health history | Insert two measurements | Empty/negative measurement |
| Dashboard | View member with data | New member with no records (empty state) |
| PT booking | Member 2, trainer 1, room 1, 19:00–20:00 on the date of trainer 1's 16:00–21:00 slot after Weight Training | Overlap with class, unavailable room, or outside availability |
| PT reschedule/cancel | Change own future session then cancel | Another member's session or cancelled session |
| Class registration | Member 3 joins Weight Training if original sample data is unchanged | Duplicate registration or member 4 attempts to join after capacity is reached |
| Class withdrawal | Withdraw own future registration | Withdraw missing or past registration |

Use menu 9 for PT and menu 10 for classes. Verify database rows after each operation. For a nonzero past attendance count, arrange a completed class and authorized attendance update; the registration trigger rejects new registrations for past classes. Do not bypass the trigger on the shared database.

## Final submission checklist

- Confirm all three roles are integrated and at least 12 distinct operations work.
- Include `sql/DDL.sql`, `sql/DML.sql`, application source and `docs/ERD.pdf` (ER diagram, relational mapping and normalization to at least 3NF).
- The specification requests an `/app` source folder; agree on final packaging of the current Maven layout and verify the submitted run instructions.
- Verify sample data for every table, view, trigger and index.
- Record a demo showing each operation, success/failure cases and SQL logic; all members should contribute.
- Replace the demo link placeholder above and verify it is accessible without sign-in.
