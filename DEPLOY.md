# Expense Tracker deployment

## Backend and database: Railway

Railway can detect Java/Spring Boot with Railpack, so this project does not require a Dockerfile. Create a Railway project, add a MySQL database, then deploy this repository as a service with the project root as its root directory.

If automatic detection does not choose these commands, set:

- Build command: `mvn -DskipTests package`
- Start command: `java -jar target/expense-tracker-0.0.1-SNAPSHOT.jar`

Add these variables to the backend service:

- `SPRING_PROFILES_ACTIVE=prod`
- `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, and `MYSQLPASSWORD` from the Railway MySQL service
- `FRONTEND_ORIGIN=https://your-frontend.vercel.app`

Railway provides `PORT`. The production profile uses HTTPS session cookies for browser login.

## Frontend: Vercel

Import the same repository and set the project Root Directory to `frontend`. The Vercel config supports React routes. Add this environment variable:

- `VITE_API_BASE_URL=https://your-backend.up.railway.app`

Use your deployed backend URL without a trailing slash. After the frontend deploys, set `FRONTEND_ORIGIN` in Railway to the exact Vercel site origin, then redeploy the backend.

## Local development

The existing local `application.properties` is intentionally ignored by Git because it contains local database credentials. Keep it on your computer. Run the Spring Boot backend on port 8081 and the Vite frontend from `frontend` on port 5174.
