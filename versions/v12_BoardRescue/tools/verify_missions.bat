@echo off
setlocal
cd /d "%~dp0.."
set "SRC=app\src\main\java\com\example\famous_camera"
set "TEST=app\src\test\java\com\example\famous_camera"
set "OUT=%TEMP%\monster_mission_v11_%RANDOM%_%RANDOM%"
mkdir "%OUT%"
set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME (
  set "JAVAC=%JAVA_HOME%\bin\javac.exe"
  set "JAVA=%JAVA_HOME%\bin\java.exe"
)
"%JAVAC%" -encoding UTF-8 -source 8 -target 8 -d "%OUT%" "%SRC%\MissionDefinition.java" "%SRC%\MonsterCatalog.java" "%SRC%\RescueEngine.java" "%SRC%\RescueBoardState.java" "%TEST%\RescueMissionVerification.java"
if errorlevel 1 goto fail
"%JAVA%" -cp "%OUT%" com.example.famous_camera.RescueMissionVerification
if errorlevel 1 goto fail
rmdir /s /q "%OUT%"
exit /b 0
:fail
rmdir /s /q "%OUT%"
exit /b 1
