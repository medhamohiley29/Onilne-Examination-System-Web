@echo off
rem Builds the project and runs it on Tomcat. Open http://localhost:8080/oes/ and press Ctrl+C here to stop.
setlocal enabledelayedexpansion

rem Tomcat's own scripts need a correct ComSpec; this only affects this window.
set "ComSpec=%SystemRoot%\System32\cmd.exe"

set "TOMCAT=%USERPROFILE%\apache-tomcat-10.1.61"
set "PROJECT=%~dp0"
set "PROJECT=%PROJECT:~0,-1%"
set "WEB=%PROJECT%\WebContent"

rem Uses the Java that came with Eclipse, unless JAVA_HOME is set.
if defined JAVA_HOME (
    set "JAVA=%JAVA_HOME%"
) else (
    for /d %%d in ("%USERPROFILE%\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_*") do set "JAVA=%%d\jre"
)
if not exist "%JAVA%\bin\javac.exe" (
    echo Could not find javac. Set JAVA_HOME to a JDK and try again.
    exit /b 1
)
if not exist "%TOMCAT%\bin\catalina.bat" (
    echo Could not find Tomcat at %TOMCAT%. Edit the TOMCAT line in this file.
    exit /b 1
)

echo Compiling...
if not exist "%WEB%\WEB-INF\classes" mkdir "%WEB%\WEB-INF\classes"
dir /s /b "%PROJECT%\src\*.java" > "%TEMP%\oes-sources.txt"
powershell -NoProfile -Command "(Get-Content '%TEMP%\oes-sources.txt') -replace '\\','/' | ForEach-Object { '\"' + $_ + '\"' } | Set-Content '%TEMP%\oes-sources.txt'"
"%JAVA%\bin\javac.exe" -encoding UTF-8 --release 17 -cp "%TOMCAT%\lib\servlet-api.jar;%WEB%\WEB-INF\lib\*" -d "%WEB%\WEB-INF\classes" @"%TEMP%\oes-sources.txt"
if errorlevel 1 exit /b 1
copy /y "%PROJECT%\src\db.properties" "%WEB%\WEB-INF\classes\" > nul

rem Tells Tomcat to serve the app from this project folder at /oes.
if not exist "%TOMCAT%\conf\Catalina\localhost" mkdir "%TOMCAT%\conf\Catalina\localhost"
powershell -NoProfile -Command "(Get-Content '%PROJECT%\deploy\oes.xml') -replace '@WEB@',('%WEB%' -replace '\\','/') | Set-Content '%TOMCAT%\conf\Catalina\localhost\oes.xml'"

set "JRE_HOME=%JAVA%"
set "CATALINA_HOME=%TOMCAT%"
set "CATALINA_BASE=%TOMCAT%"
set "JAVA_HOME="
echo.
echo Starting Tomcat. Open http://localhost:8080/oes/ - press Ctrl+C here to stop.
call "%TOMCAT%\bin\catalina.bat" run
