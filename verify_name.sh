#!/usr/bin/env bash
set -u
ADB="/c/Users/ASUS/AppData/Local/Android/Sdk/platform-tools/adb.exe"
EMU="/c/Users/ASUS/AppData/Local/Android/Sdk/emulator/emulator.exe"
cd /d/AndroidProjects/_ref/backend
node src/index.js > /tmp/backend.log 2>&1 &
BH=$!
sleep 2
curl -s -o /dev/null -w "health=%{http_code}\n" http://127.0.0.1:8080/api/health
export ANDROID_AVD_HOME="$USERPROFILE/.android/avd"
"$EMU" -avd Medium_Phone_API_37.0 -no-snapshot-load -no-boot-anim -no-audio > /tmp/emu.log 2>&1 &
EH=$!
"$ADB" wait-for-device
for i in $(seq 1 60); do
  b=$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
  [ "$b" = "1" ] && break
  sleep 3
done
echo "booted=$b"
"$ADB" reverse tcp:8080 tcp:8080
"$ADB" install -r /d/AndroidProjects/学习管理系统-debug.apk 2>&1 | tail -1
"$ADB" shell am force-stop com.familylearning.mobile
"$ADB" shell am start -n com.familylearning.mobile/.MainActivity > /dev/null
sleep 35
"$ADB" exec-out screencap -p > /d/AndroidProjects/n1_start.png
"$ADB" shell input tap 540 867
sleep 14
"$ADB" exec-out screencap -p > /d/AndroidProjects/n2_home.png
"$ADB" shell input tap 945 2290
sleep 4
"$ADB" exec-out screencap -p > /d/AndroidProjects/n3_mine.png
echo "kill backend/emu"
kill $BH $EH 2>/dev/null
sleep 1
"$ADB" emu kill > /dev/null 2>&1
ls -l /d/AndroidProjects/n1_start.png /d/AndroidProjects/n2_home.png /d/AndroidProjects/n3_mine.png | awk '{print $5, $9}'
