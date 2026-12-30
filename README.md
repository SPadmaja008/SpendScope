# SpendScope

A personal finance tracker for managing expenses, income, budgets, recurring bills, and wallet balances.

**Live app:** https://spend-scope-theta.vercel.app

## Features

- Account registration and login
- Add, edit, delete, search, and filter expenses
- Monthly budgets with 80% warnings and over-budget alerts
- Income entries with edit and delete
- Bank, Cash, and UPI wallet balances and transfers
- Recurring bills with a Run Now option
- CSV import and export
- Monthly dashboard with spending and income charts

## Built with

- React, Vite, and Chart.js
- Java 21 and Spring Boot
- Spring Security and MySQL

## Run locally

1. Start MySQL and create the `expense_db` database.
2. Start the backend from the project root:

   ```powershell
   .\mvnw.cmd spring-boot:run
3. Start the frontend:
   cd frontend
   npm install
   npm run dev
The backend runs on port 8081 and Vite runs on port 5174.
Deployment
The frontend is deployed on Vercel. The Spring Boot backend and MySQL database are deployed on Railway.

Then push it to GitHub:

```powershell
git add README.md
git commit -m "Add project README"
git push
