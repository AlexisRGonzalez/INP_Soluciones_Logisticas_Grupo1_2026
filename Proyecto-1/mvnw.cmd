@echo off
setlocal
if not defined JAVA_HOME (
  if exist "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot" (
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
  )
)
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
  mvn %*
  exit /b %ERRORLEVEL%
)
set "MVN_VER=3.9.9"
set "MVN_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MVN_VER%"
if not exist "%MVN_DIR%\apache-maven-%MVN_VER%\bin\mvn.cmd" (
  echo Descargando Apache Maven %MVN_VER% por primera vez...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "New-Item -ItemType Directory -Force -Path '%MVN_DIR%' | Out-Null; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VER%/apache-maven-%MVN_VER%-bin.zip' -OutFile '%MVN_DIR%\mvn.zip'; Expand-Archive -Path '%MVN_DIR%\mvn.zip' -DestinationPath '%MVN_DIR%' -Force"
)
call "%MVN_DIR%\apache-maven-%MVN_VER%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
