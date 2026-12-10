@echo off
chcp 65001 >nul
title M1 Fission - Build
cd /d "%~dp0"

echo ============================================
echo   M1 Fission Mod - Gradle Build
echo   Target: Minecraft 1.21 / NeoForge 21.0.160
echo ============================================
echo.

REM ---- 检查 Java 21 ----
java -version 2>&1 | findstr /C:"version \"21" >nul
if errorlevel 1 (
    echo [WARN] Java 21 not detected on PATH.
    echo        请用 JDK 21。可从 https://adoptium.net 下载安装，
    echo        或设置 JAVA_HOME 指向 JDK 21 后重新运行。
    if defined JAVA_HOME (
        echo        JAVA_HOME=%JAVA_HOME%
        set PATH=%JAVA_HOME%\bin;%PATH%
    )
)

echo [1/2] Building with Gradle ...
call gradlew.bat build --no-daemon
if errorlevel 1 goto FAIL

echo.
echo [2/2] Done. Jar located at:
echo   build\libs\fission-m1-0.1.0.jar
echo.
echo 把上面的 jar 放进游戏 mods\ 文件夹即可测试。
pause
exit /b 0

:FAIL
echo.
echo [ERROR] Build failed. 常见原因：
echo   1. 无法访问 maven.neoforged.net（需要能连 NeoForge 仓库的网络）
echo   2. JDK 版本不是 21
echo   3. 首次构建需联网下载 Gradle 与 NeoForge 依赖，请保持网络畅通
echo.
echo 本机若网络受限，可换用可访问 NeoForge 仓库的网络环境重试。
pause
exit /b 1
