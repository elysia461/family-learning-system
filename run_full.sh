#!/bin/bash
# 一次性流程：构建 -> 起后端 -> 起模拟器 -> adb reverse -> 装包 -> 登录 -> 各页面截图
set -u
ADB="/c/Users/ASUS/AppData/Local/Android/Sdk/platform-tools/adb.exe"
EMU="/c/Users/ASUS/AppData/Local/Android/Sdk/emulator/emulator.exe"
APK="/d/AndroidProjects/FamilyLearningAndroid/app/build/outputs/apk/debug/app-debug.apk"
OUT="/d/AndroidProjects"

echo "== 1. 构建"
cd /d/AndroidProjects/FamilyLearningAndroid || exit 1
export JAVA_HOME="D:/android studio/jbr"
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew :app:assembleDebug --console=plain > "$OUT/build.log" 2>&1
tail -3 "$OUT/build.log" | tr -d '\r'
if [ ! -f "$APK" ]; then echo "APK 不存在"; exit 1; fi

echo "== 2. 后端"
cd /d/AndroidProjects/_ref/backend || exit 1
node src/index.js > "$OUT/backend.log" 2>&1 &
sleep 5
curl -s -m 5 -o /dev/null -w "health=%{http_code}\n" http://127.0.0.1:8080/api/health

echo "== 3. 模拟器"
export ANDROID_AVD_HOME="$USERPROFILE/.android/avd"
"$EMU" -avd Medium_Phone_API_37.0 -no-snapshot-load -no-boot-anim > "$OUT/emulator.log" 2>&1 &
timeout 300 "$ADB" wait-for-device
for i in $(seq 1 45); do
  b=$(timeout 20 "$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r\n')
  [ "$b" = "1" ] && { echo "booted"; break; }
  sleep 8
done
sleep 5

echo "== 4. adb reverse"
timeout 20 "$ADB" reverse tcp:8080 tcp:8080
timeout 20 "$ADB" reverse --list

echo "== 5. 安装启动"
timeout 180 "$ADB" install -r "$APK" 2>&1 | tail -1
timeout 30 "$ADB" shell pm clear com.familylearning.mobile
timeout 30 "$ADB" shell am force-stop com.familylearning.mobile
timeout 30 "$ADB" shell am start -n com.familylearning.mobile/.MainActivity | tail -1
sleep 35
timeout 60 "$ADB" exec-out screencap -p > "$OUT/p1_login.png"

echo "== 6. 登录"
timeout 20 "$ADB" shell input tap 540 867
sleep 12
timeout 60 "$ADB" exec-out screencap -p > "$OUT/p2_home.png"

echo "== 7. 其它页面"
# 底部导航四个 tab：x = 135 / 405 / 675 / 945, y = 2290
timeout 20 "$ADB" shell input tap 405 2290
sleep 3
timeout 60 "$ADB" exec-out screencap -p > "$OUT/p3_task.png"
timeout 20 "$ADB" shell input tap 675 2290
sleep 3
timeout 60 "$ADB" exec-out screencap -p > "$OUT/p4_grade.png"
timeout 20 "$ADB" shell input tap 945 2290
sleep 3
timeout 60 "$ADB" exec-out screencap -p > "$OUT/p5_mine.png"

echo "== 8. 日志"
timeout 40 "$ADB" logcat -d 2>/dev/null | tr -d '\r' | grep -iE "okhttp|Exception|FATAL" | tail -10 > "$OUT/app.log"
tail -5 "$OUT/app.log"
ls -l "$OUT"/p*.png | awk '{print $5, $9}'
echo "== done"
