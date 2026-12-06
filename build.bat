@echo off
where gradle >nul 2>nul || (echo Brak Gradle. Zainstaluj: winget install Gradle.Gradle  i uruchom ponownie & pause & exit /b)
call gradle build
if exist build\libs\gogurclient-1.0.0.jar copy /Y build\libs\gogurclient-1.0.0.jar GOGURCLIENT.jar
echo.
echo Gotowe: GOGURCLIENT.jar -> wrzuc do .minecraft\mods
pause
