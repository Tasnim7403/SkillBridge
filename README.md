# SkillBridge

Java Swing desktop application for exchanging skills between university students.

## Technology
- Java 21
- Swing (desktop interface)
- MySQL
- JDBC with MySQL Connector/J
- Maven
- Git / GitHub

## Requirements
1. Install JDK 21.
2. Install MySQL Community Server.
3. Open this folder in IntelliJ IDEA as a Maven project.
4. Set the Project SDK to JDK 21.
5. Wait for Maven to download dependencies.

## Database
Create the database using `database/01_create_database.sql`.
The complete tables, relationships, constraints and demo data will be added after the team validates the class diagram and relational schema.

## Run
Run `tn.skillbridge.Main` from IntelliJ, or use:

```bash
mvn clean compile
mvn exec:java
```

## Team workflow
- `main`: integrated, working version.
- `chaima-module`: Chaima's development branch.
- `tesnim-module`: Tesnim's development branch.

Do not commit passwords or local database credentials. Coordinate changes to shared model classes, database scripts and `MainFrame`.
