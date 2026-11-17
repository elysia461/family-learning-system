#!/bin/bash
# 检查新构建：APK 里是否还有原生库 + 打开任务页新建表单
set -u
ADB="/c/Users/ASUS/AppData/Local/Android/Sdk/platform-tools/adb.exe"
EMU="/c/Users/ASUS/AppData/Local/Android/Sdk/emulator/emulator.exe"
APK="/d/AndroidProjects/FamilyLearningAndroid/app/build/outputs/apk/debug/app-debug.apk"
OUT="/d/AndroidProjects"

echo "== APK 里的 native 库"
unzip -l "$APK" | grep -E "lib/.*\.so" || echo "（没有 .so，符合预期）"

echo "== 后端"
cd /d/AndroidProjects/_ref/backend || exit 1
node src/index.js > "$OUT/backend.log" 2>&1 &
sleep 5
curl -s -m 5 -o /dev/null -w "health=%{http_code}\n" http://127.0.0.1:8080/api/health

echo "== 模拟器"
export ANDROID_AVD_HOME="$USERPROFILE/.android/avd"
"$EMU" -avd Medium_Phone_API_37.0 -no-snapshot-load -no-boot-anim > "$OUT/emulator.log" 2>&1 &
timeout 300 "$ADB" wait-for-device
for i in $(seq 1 45); do
  b=$(timeout 20 "$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r\n')
  [ "$b" = "1" ] && { echo "booted"; break; }
  sleep 8
done
sleep 5

timeout 20 "$ADB" reverse tcp:8080 tcp:8080
timeout 20 "$ADB" reverse --list

echo "== 安装启动"
timeout 180 "$ADB" install -r "$APK" 2>&1 | tail -1
timeout 30 "$ADB" shell am force-stop com.familylearning.mobile
timeout 30 "$ADB" shell am start -n com.familylearning.mobile/.MainActivity | tail -1
sleep 35

echo "== 登录"
timeout 20 "$ADB" shell input tap 540 867
sleep 12

echo "== 任务页 + 新建表单"
timeout 20 "$ADB" shell input tap 405 2290
sleep 3
timeout 20 "$ADB" shell input tap 540 507
sleep 3
timeout 60 "$ADB" exec-out screencap -p > "$OUT/s_form.png"
ls -l "$OUT"/s_form.png | awk '{print $5, $9}'
echo "== done"
