# COMP 3005 – Gym Management System

A gym management application built using Java, Maven, JDBC, and PostgreSQL. The database is hosted on Carleton University's OpenStack server.

## Prerequisites

Before running the application, ensure you have:

- Java JDK 17 or higher
- Apache Maven
- Git
- SSH access to the OpenStack server
- PostgreSQL database credentials

Verify your installations:

```bash
java -version
mvn -version
git --version
```

### macOS Installation

If Java or Maven is missing, install them using Homebrew:

```bash
brew install --cask temurin@21
brew install maven
```

## 1. Clone the Repository

```bash
git clone <repository-url>
cd COMP-3005-Project
```

Open the project folder in your preferred IDE, such as VS Code or IntelliJ IDEA.

## 2. Establish an SSH Tunnel

The PostgreSQL database is hosted remotely on the OpenStack server. An SSH tunnel allows the Java application to securely access the database.

Open a terminal and run:

```bash
ssh -N -L 5433:localhost:5432 YOUR_USERNAME@134.117.135.225
```

Replace `YOUR_USERNAME` with your authorized OpenStack VM username.

Enter your SSH password when prompted. 

**Important:** After successfully connecting, the terminal may appear blank. This is normal. Keep this terminal open while using the application.

## 3. Configure Environment Variables

Open a second terminal and navigate to the project directory.

Create a `.env` file in the root directory, beside `pom.xml`.

Alternatively, copy the provided template:

```bash
cp .env.example .env
```

Add the following configuration:

```ini
DB_URL=jdbc:postgresql://localhost:5433/gym_management
DB_USER=postgres
DB_PASSWORD=YOUR_DATABASE_PASSWORD
```

Replace `gym_management` with the actual PostgreSQL database name and enter your authorized database credentials.

The PostgreSQL password may be different from your SSH password.

**Do not commit the `.env` file to GitHub.** It contains private database credentials and is excluded through `.gitignore`.

## 4. Install Dependencies

From the project root, run:

```bash
mvn clean compile
```

Maven will automatically download the required dependencies, including:

- PostgreSQL JDBC driver
- dotenv-java

A successful compilation should display:

```text
[INFO] BUILD SUCCESS
```

## 5. Test the Database Connection

Run the Java application:

```bash
mvn compile exec:java -Dexec.mainClass=Main
```

If the database connection is successful, the application should display:

```text
Connected to PostgreSQL!
```

Ensure the SSH tunnel is still running in the other terminal.

## Project Structure

```text
COMP-3005-Project/
├── src/
│   └── main/
│       └── java/
│           ├── Main.java
│           └── Database.java
├── sql/
│   ├── schema.sql
│   └── populate.sql
├── .env
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

## Troubleshooting

| Error | Possible Solution |
|---|---|
| `mvn: command not found` | Install Maven. |
| `Connection refused` | Ensure the SSH tunnel is running and the database server is available. |
| `Password authentication failed` | Verify your PostgreSQL username and password. |
| `Permission denied` | Verify your SSH username, password, or private key. |
| `Database does not exist` | Verify the database name in `.env`. |
| `ClassNotFoundException` | Run `mvn clean compile` and verify the Java file locations. |
| `Address already in use` | Close the existing tunnel or use another local port and update `.env`. |
| `DotenvException` | Ensure `.env` exists in the project root. |
| `No suitable driver` | Verify the JDBC URL and Maven dependencies. |

On macOS, you can check whether the SSH tunnel is listening using:

```bash
lsof -nP -iTCP:5433 -sTCP:LISTEN
```

## Disconnecting

When finished using the application, return to the terminal running the SSH tunnel and press:

```text
Ctrl + C
```

You must reestablish the SSH tunnel before running the application again.

## Security

- Never commit database credentials or SSH private keys.
- Keep `.env` excluded from version control.
- Use the SSH tunnel rather than exposing PostgreSQL publicly.
- Do not reset or delete shared database records without consulting the group.
