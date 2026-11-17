#!/bin/bash
# 一次性：起后端 + 起模拟器 + 装包 + 登录 + 截图
set -u
ADB="/c/Users/ASUS/AppData/Local/Android/Sdk/platform-tools/adb.exe"
EMU="/c/Users/ASUS/AppData/Local/Android/Sdk/emulator/emulator.exe"
APK="/d/AndroidProjects/FamilyLearningAndroid/app/build/outputs/apk/debug/app-debug.apk"
OUT="/d/AndroidProjects"

echo "== 1. 启动后端"
cd /d/AndroidProjects/_ref/backend || exit 1
node src/index.js > "$OUT/backend.log" 2>&1 &
sleep 5
curl -s -m 5 -o /dev/null -w "health=%{http_code}\n" http://127.0.0.1:8080/api/health

echo "== 2. 启动模拟器"
export ANDROID_AVD_HOME="$USERPROFILE/.android/avd"
"$EMU" -avd Medium_Phone_API_37.0 -no-snapshot-load -no-boot-anim > "$OUT/emulator.log" 2>&1 &
timeout 300 "$ADB" wait-for-device
for i in $(seq 1 45); do
  b=$(timeout 20 "$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r\n')
  [ "$b" = "1" ] && { echo "booted"; break; }
  sleep 8
done
sleep 5

echo "== 3. 安装"
timeout 180 "$ADB" install -r "$APK" 2>&1 | tail -1

echo "== 4. 启动应用"
timeout 30 "$ADB" shell am force-stop com.familylearning.mobile
timeout 30 "$ADB" shell am start -n com.familylearning.mobile/.MainActivity | tail -1
sleep 25
timeout 60 "$ADB" exec-out screencap -p > "$OUT/s1_login.png"

echo "== 5. 点登录"
timeout 20 "$ADB" shell input tap 540 867
sleep 12
timeout 60 "$ADB" exec-out screencap -p > "$OUT/s2_home.png"

echo "== 6. 日志"
timeout 40 "$ADB" logcat -d 2>/dev/null | tr -d '\r' | grep -iE "okhttp|CLEARTEXT|Exception|FATAL|familylearning.*E " | tail -15 > "$OUT/app.log"
tail -8 "$OUT/app.log"

ls -l "$OUT"/s1_login.png "$OUT"/s2_home.png | awk '{print $5, $9}'
echo "== done"
