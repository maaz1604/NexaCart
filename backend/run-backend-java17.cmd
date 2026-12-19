@echo off
setlocal
pushd "%~dp0" || exit /b 1
call mvnw.cmd "-Djava.version=17" spring-boot:run %*
set "result=%errorlevel%"
popd
exit /b %result%
