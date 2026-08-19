@echo off
set APP_HOME=%~dp0
call gradle -p "%APP_HOME%" %*
