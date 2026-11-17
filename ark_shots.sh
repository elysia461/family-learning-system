#!/usr/bin/env bash
# 构建 + 起后端/模拟器 + 登录后四个 tab 截图
set -u
ADB="/c/Users/ASUS/AppData/Local/Android/Sdk/platform-tools/adb.exe"
EMU="/c/Users/ASUS/AppData/Local/Android/Sdk/emulator/emulator.exe"
APK="/d/AndroidProjects/FamilyLearningAndroid/app/build/outputs/apk/debug/app-debug.apk"
OUT="/d/AndroidProjects"

cd /d/AndroidProjects/FamilyLearningAndroid
export JAVA_HOME="D:/android studio/jbr"
./gradlew :app:assembleDebug --console=plain > /tmp/build_ark.log 2>&1 || { echo "BUILD FAILED"; grep -E "^e: " /tmp/build_ark.log | head -20; exit 1; }
echo "build ok"

if ! curl -s -m 2 http://127.0.0.1:8080/api/health | grep -q '"code":0'; then
  powershell -NoProfile -Command "Start-Process -FilePath 'node' -ArgumentList 'src/index.js' -WorkingDirectory 'D:\AndroidProjects\_ref\backend' -WindowStyle Hidden"
  sleep 3
fi
echo "health=$(curl -s -m 3 http://127.0.0.1:8080/api/health | head -c 40)"

if ! "$ADB" devices | grep -q emulator-; then
  export ANDROID_AVD_HOME="$USERPROFILE/.android/avd"
  "$EMU" -avd Medium_Phone_API_37.0 -no-snapshot-load -no-boot-anim -no-audio > /tmp/emu_ark.log 2>&1 &
fi
"$ADB" wait-for-device
for i in $(seq 1 70); do
  [ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break
  sleep 3
done
echo booted

"$ADB" install -r "$APK" | tail -1
"$ADB" reverse tcp:8080 tcp:8080 > /dev/null
"$ADB" shell pm clear com.familylearning.mobile > /dev/null
"$ADB" reverse tcp:8080 tcp:8080 > /dev/null
"$ADB" shell am start -n com.familylearning.mobile/.MainActivity > /dev/null
for i in $(seq 1 12); do
  cur=$("$ADB" shell dumpsys window 2>/dev/null | grep -c "mCurrentFocus.*MainActivity")
  [ "$cur" -ge 1 ] && break
  sleep 4
done
sleep 8
"$ADB" exec-out screencap -p > "$OUT/a1_login.png"

"$ADB" shell input keyevent 111
"$ADB" shell input keyevent 111; sleep 1; "$ADB" shell input tap 540 1146
sleep 20
"$ADB" exec-out screencap -p > "$OUT/a2_home.png"

"$ADB" shell input tap 405 2290; sleep 4; "$ADB" exec-out screencap -p > "$OUT/a3_task.png"
"$ADB" shell input tap 675 2290; sleep 4; "$ADB" exec-out screencap -p > "$OUT/a4_grade.png"
"$ADB" shell input tap 945 2290; sleep 4; "$ADB" exec-out screencap -p > "$OUT/a5_mine.png"

ls -l "$OUT"/a[1-5]_*.png | awk '{print $5, $9}'
