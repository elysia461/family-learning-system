#!/usr/bin/env bash
# 启动后端 + 模拟器 + 安装新皮肤版本，并截首屏
set -u
ADB="/c/Users/ASUS/AppData/Local/Android/Sdk/platform-tools/adb.exe"
EMU="/c/Users/ASUS/AppData/Local/Android/Sdk/emulator/emulator.exe"
APK="/d/AndroidProjects/FamilyLearningAndroid/app/build/outputs/apk/debug/app-debug.apk"

# 后端：如果没起就起一个
if ! curl -s -m 2 http://127.0.0.1:8080/api/health | grep -q '"code":0'; then
  powershell -NoProfile -Command "Start-Process -FilePath 'node' -ArgumentList 'src/index.js' -WorkingDirectory 'D:\AndroidProjects\_ref\backend' -WindowStyle Hidden"
  sleep 3
fi
echo "health=$(curl -s -m 3 http://127.0.0.1:8080/api/health | head -c 60)"

# 模拟器
if ! "$ADB" devices | grep -q emulator-; then
  export ANDROID_AVD_HOME="$USERPROFILE/.android/avd"
  "$EMU" -avd Medium_Phone_API_37.0 -no-snapshot-load -no-boot-anim -no-audio > /tmp/emu_ark.log 2>&1 &
fi
"$ADB" wait-for-device
for i in $(seq 1 70); do
  [ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break
  sleep 3
done
echo "booted"

"$ADB" install -r "$APK" | tail -1
"$ADB" reverse tcp:8080 tcp:8080 > /dev/null
"$ADB" shell am force-stop com.familylearning.mobile
"$ADB" shell pm clear com.familylearning.mobile > /dev/null
"$ADB" reverse tcp:8080 tcp:8080 > /dev/null
"$ADB" shell am start -n com.familylearning.mobile/.MainActivity > /dev/null
sleep 32
"$ADB" exec-out screencap -p > /d/AndroidProjects/a1_login.png
ls -l /d/AndroidProjects/a1_login.png | awk '{print $5, $9}'
