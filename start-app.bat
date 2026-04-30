@echo off
echo ============================================================
echo  Shuttle AI - Full Stack Startup Script
echo ============================================================
echo.

REM --- Start Backend ---
echo [1/2] Launching Backend (Spring Boot)...
start "Shuttle AI Backend" cmd /c "start-backend.bat"

REM --- Start Frontend ---
echo [2/2] Launching Frontend (Vite)...
cd /d "D:\friday\Shuttle_ai\frontend"
start "Shuttle AI Frontend" cmd /c "npm run dev"

echo.
echo ============================================================
echo  Application is starting!
echo  Backend: http://localhost:8081
echo  Frontend: http://localhost:5173
echo ============================================================
pause
