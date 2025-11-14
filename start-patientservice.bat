@echo off
echo ========================================
echo Starting Patient Service
echo ========================================
echo.
echo Patient Service will be available at:
echo - Via Gateway: http://localhost:8080/api/patients
echo - Direct: http://localhost:8082/api/patients
echo.
echo IMPORTANT: Make sure Eureka Server and Gateway are running first!
echo.
cd /d "%~dp0"
call mvnw.cmd spring-boot:run

