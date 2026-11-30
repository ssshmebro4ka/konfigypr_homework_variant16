@echo off
chcp 65001 >nul

call "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.3\plugins\maven\lib\maven3\bin\mvn.cmd" clean compile dependency:copy-dependencies -DoutputDirectory=target/lib

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Build failed!
    pause
    exit /b %ERRORLEVEL%
)

if "%~1"=="" (
    echo [WARNING] No input file provided. Running default example...
    java -cp "target/classes;target/lib/*" ru.edu.configlang.Main tests\example_1.txt
) else (
    echo Running transpiler on %1...
    java -cp "target/classes;target/lib/*" ru.edu.configlang.Main %1
)

pause