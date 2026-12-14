# AI-Based Attendance with Face Detection

## Requirements
- JDK 17
- Apache Maven 3.8+
- Apache Tomcat 9
- Jenkins (for CI/CD)
- Modern browser with camera access

## Important compatibility
This project uses `javax.servlet` and Servlet 4.0, which is compatible with Tomcat 9.
Use JDK 17. Check Java with `java -version` and Maven with `mvn -version`.

## Build
From the project root:
```bash
mvn clean package
```
The WAR file is generated at `target/attendance.war`.

## Deploy to Tomcat 9
Copy `target/attendance.war` to:
- Windows: `%CATALINA_HOME%\webapps\attendance.war`
- Linux/macOS: `$CATALINA_HOME/webapps/attendance.war`

Start Tomcat. Open:
`http://localhost:8080/attendance/`

Health check:
`http://localhost:8080/attendance/hello`

Dashboard:
`http://localhost:8080/attendance/dashboard.html`

## CSV storage
By default, records are stored outside the deployed WAR at:
`%CATALINA_BASE%\attendance\attendance.csv` (Windows)
or `$CATALINA_BASE/attendance/attendance.csv` (Linux/macOS).

Tomcat creates the folder and file automatically. Ensure the Tomcat service account can write to that directory.

To choose another file, add this JVM option to Tomcat:
`-Dattendance.file=C:/attendance-data/attendance.csv`

The included `attendance/attendance.csv` is a starter template; the running app uses the Tomcat base directory by default.

## Jenkins
1. Put this project in a Git repository.
2. In Jenkins, configure tools under Manage Jenkins > Tools:
   - JDK installation name: `JDK17`
   - Maven installation name: `Maven`
3. Create a Pipeline job connected to the repository.
4. Jenkins reads the root `Jenkinsfile` and runs the build.
5. The WAR is archived as a build artifact.

Optional deployment:
- Set a Jenkins environment variable named `TOMCAT_WEBAPPS` to the Tomcat `webapps` directory.
- Ensure the Jenkins agent account has permission to copy files there.
- The pipeline copies the WAR to that directory. Restart/reload Tomcat if required by your environment.

## Camera notes
Camera access normally requires `localhost` or HTTPS. Allow camera permission in the browser.
The first use downloads the MediaPipe JavaScript package and face detector model from their CDNs, so internet access is required.

## Demo limitations and security
This sample detects whether a face is visible; it does not identify or authenticate a student. The browser sends a face-detected flag, which is not proof that a genuine live face was present. Do not use this as a production attendance or identity system without server-verifiable identity, anti-spoofing/liveness checks, authentication, authorization, CSRF protection, audit controls, and privacy safeguards.
CSV storage is suitable only for a small demo. Back up the file and restrict access to the Tomcat data directory.
