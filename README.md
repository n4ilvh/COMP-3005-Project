# COMP 3005 – Gym Management System

A gym management application built with Java, Maven, JDBC and PostgreSQL, hosted on Carleton University's OpenStack server.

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

Replace `YOUR_USERNAME` with your authorized VM username (student is the default). Authenticate when prompted. A blank terminal is normal; keep it open while using the application.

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

### Windows (PowerShell)

Test the main entry point:

```powershell
mvn compile exec:java "-Dexec.mainClass=Main"
```

Run the member module independently:

```powershell
mvn compile exec:java "-Dexec.mainClass=MemberMain"
```

Keep the quotes around the entire `-Dexec.mainClass=...` argument to avoid PowerShell splitting it.

### macOS (Terminal)

Test the main entry point:

```bash
mvn compile exec:java -Dexec.mainClass=Main
```

Run the member module independently:

```bash
mvn compile exec:java -Dexec.mainClass=MemberMain
```

The original `Main` tests the database connection and prints `Connected to PostgreSQL!`. Once the group integrates its menus, use `Main` for the combined application. Until then, use `MemberMain` for member functionality.

In the member menu, select an existing member ID or register a new member. Choose option 8 to view the dashboard. Account selection by ID is for demonstration, not secure authentication.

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

Trainer and admin files may also be present as development progresses.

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
