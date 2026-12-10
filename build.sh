#!/usr/bin/env bash
# M1 Fission Mod 一键构建脚本（Linux / macOS / WSL）
set -euo pipefail
cd "$(dirname "$0")"

echo "============================================"
echo "  M1 Fission Mod - Gradle Build"
echo "  Target: Minecraft 1.21 / NeoForge 21.0.160"
echo "============================================"
echo

# 检测 Java 21
if ! java -version 2>&1 | grep -q 'version "21'; then
    echo "[WARN] Java 21 not detected. 当前：$(java -version 2>&1 | head -1)"
    if [ -n "${JAVA_HOME:-}" ]; then
        export PATH="$JAVA_HOME/bin:$PATH"
        echo "       使用 JAVA_HOME=$JAVA_HOME"
    else
        echo "       请安装 JDK 21 (https://adoptium.net) 或设置 JAVA_HOME。"
    fi
fi

echo "[1/2] Building with Gradle wrapper ..."
if [ -x ./gradlew ]; then
    ./gradlew build --no-daemon
else
    gradle build --no-daemon
fi

echo
echo "[2/2] Done. Jar:"
ls -lh build/libs/fission-m1-0.1.0.jar
echo
echo "把 jar 放进游戏 mods/ 文件夹即可测试。"
