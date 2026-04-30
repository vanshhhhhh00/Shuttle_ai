@echo off
echo ============================================================
echo  Shuttle AI - Backend Startup Script
echo ============================================================
echo.

REM --- Start PostgreSQL ---
echo [1/3] Starting PostgreSQL Server...
set "PGDATA=C:\Program Files\PostgreSQL\16\data"
set "PATH=C:\Program Files\PostgreSQL\16\bin;%PATH%"

REM Check if postgres is already running
netstat -ano | findstr ":5432" >nul 2>&1
if %errorlevel%==0 (
    echo     PostgreSQL already running on port 5432. OK!
) else (
    start "" /B "C:\Program Files\PostgreSQL\16\bin\postgres.exe" -D "%PGDATA%"
    timeout /t 4 /nobreak >nul
    netstat -ano | findstr ":5432" >nul 2>&1
    if %errorlevel%==0 (
        echo     PostgreSQL started successfully!
    ) else (
        echo     WARNING: Could not start PostgreSQL automatically.
        echo     Please start PostgreSQL manually via pgAdmin 4 or Services.
        echo     Then run this script again or start the backend separately.
        echo.
    )
)

REM --- Create the ai_app database if not exists ---
echo [2/3] Ensuring ai_app database exists...
set "PGPASSWORD=123456"
"C:\Program Files\PostgreSQL\16\bin\psql.exe" -h 127.0.0.1 -p 5432 -U postgres -c "CREATE DATABASE ai_app;" 2>nul
echo     Done (may show error if already exists - that is OK)

REM --- Start Spring Boot Backend ---
echo [3/3] Starting Spring Boot Backend on port 8081...
echo.
cd /d "D:\friday\Shuttle_ai\backend"
call mvnw.cmd spring-boot:run
