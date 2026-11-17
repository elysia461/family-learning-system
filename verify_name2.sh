#!/usr/bin/env bash
set -u
ADB="/c/Users/ASUS/AppData/Local/Android/Sdk/platform-tools/adb.exe"
EMU="/c/Users/ASUS/AppData/Local/Android/Sdk/emulator/emulator.exe"
cd /d/AndroidProjects/_ref/backend
node src/index.js > /tmp/backend.log 2>&1 &
BH=$!
sleep 2
export ANDROID_AVD_HOME="$USERPROFILE/.android/avd"
"$EMU" -avd Medium_Phone_API_37.0 -no-snapshot-load -no-boot-anim -no-audio > /tmp/emu.log 2>&1 &
EH=$!
"$ADB" wait-for-device
for i in $(seq 1 60); do
  b=$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
  [ "$b" = "1" ] && break
  sleep 3
done
"$ADB" reverse tcp:8080 tcp:8080 > /dev/null
"$ADB" shell pm clear com.familylearning.mobile > /dev/null
"$ADB" shell am start -n com.familylearning.mobile/.MainActivity > /dev/null
sleep 35
"$ADB" exec-out screencap -p > /d/AndroidProjects/n4_login.png
"$ADB" shell input tap 540 867
sleep 14
"$ADB" shell input tap 945 2290
sleep 3
"$ADB" shell input swipe 540 1600 540 700 300
sleep 2
"$ADB" exec-out screencap -p > /d/AndroidProjects/n5_mine_bottom.png
kill $BH $EH 2>/dev/null
sleep 1
"$ADB" emu kill > /dev/null 2>&1
ls -l /d/AndroidProjects/n4_login.png /d/AndroidProjects/n5_mine_bottom.png | awk '{print $5, $9}'
