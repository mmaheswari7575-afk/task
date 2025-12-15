@echo off
setlocal

:: Set Java Path
set "JAVA_BIN=C:\Program Files\Java\jdk-21\bin"

echo [INFO] Using Java at: %JAVA_BIN%

:: Search for JAR
set FOUND_JAR=
for %%f in (mysql-connector-j-*.jar) do (
    set FOUND_JAR=%%f
    goto :FOUND_JAR
)

:NO_JAR
echo.
echo [ERROR] MySQL Connector JAR NOT FOUND.
echo [ERROR] Cannot run Vehicle Rental System without the database driver.
echo.
pause
exit /b

:FOUND_JAR
echo.
echo [INFO] Found Driver: %FOUND_JAR%
echo [INFO] Running REAL Database System...
echo.
"%JAVA_BIN%\javac.exe" VehicleRentalSystem.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation Failed!
    print
    exit /b
)
"%JAVA_BIN%\java.exe" -cp ".;%FOUND_JAR%" VehicleRentalSystem
goto :END

:END
pause
