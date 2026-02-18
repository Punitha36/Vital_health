# Bajaj Finserv Health Qualifier App

This Spring Boot application is designed to:
1.  Register with the Bajaj Health API (`/generateWebhook`).
2.  Receive a challenge (Webhook URL + Token).
3.  Solve a SQL challenge based on the `regNo`.
4.  Submit the solution.

## Prerequisites
- Java 17+
- Maven

## Setup
1.  **Open the project** in your IDE.
2.  **Add the SQL Logic**:
    - Open `src/main/java/com/bajaj/health/service/ChallengeService.java`.
    - Locate `getOddSolution()` and `getEvenSolution()`.
    - Replace the placeholder strings with the actual SQL queries for Question 1 and Question 2 respectively.
    - *Note: The application is currently hardcoded for `REG_NO = "REG12347"` (Odd).*

## Running the App

### Option 1: Command Line (Requires Maven)
1. Install [Maven](https://maven.apache.org/download.cgi) and add to PATH.
   - *Verify by running `mvn -version` in a new terminal.*
2. Run in terminal:
   ```bash
   mvn spring-boot:run
   ```

> [!TIP]
> **Troubleshooting**: If you see `mvn : The term 'mvn' is not recognized...`, it means Maven is not installed or not in your PATH.
> **Solution**: Use **Option 2** (IDE) which handles this for you, or install Maven manually.

### Option 2: IDE (IntelliJ / Eclipse / VS Code)
1. Open this folder as a project.
2. Run `QualifierApplication.java`.

## Structure
- `QualifierApplication.java`: Main entry point.
- `ChallengeService.java`: logic for API calls and solving the challenge.
- `dto/*.java`: Data Transfer Objects for JSON parsing.
