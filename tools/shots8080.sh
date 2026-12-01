#!/usr/bin/env bash
set -u
# 用法：先起后端（cd _ref/backend && npm start），再 bash tools/shots8080.sh
# 输出到 docs/screenshots/
EDGE="/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"
BASE="http://127.0.0.1:8080"
shot () {
  local url="$1"; local file="$2"
  rm -f "D:/AndroidProjects/docs/screenshots/$file"
  local prof="C:\\Users\\ASUS\\AppData\\Local\\Temp\\ep_${file%.png}"
  rm -rf "$prof"
  timeout 90 "$EDGE" --headless --disable-gpu --no-sandbox --hide-scrollbars \
    --user-data-dir="$prof" --window-size=1440,960 --virtual-time-budget=12000 \
    --screenshot="D:\\AndroidProjects\\docs\\screenshots\\$file" "$url" > /dev/null 2>&1
  ls -l "/d/AndroidProjects/docs/screenshots/$file" 2>/dev/null | awk '{print $5, $9}'
}
shot "$BASE/login" "w1_login.png"
shot "$BASE/preview.html?to=/dashboard" "w2_dash.png"
shot "$BASE/preview.html?to=/tasks" "w3_task.png"
shot "$BASE/preview.html?to=/grades" "w4_grade.png"
shot "$BASE/preview.html?to=/analysis" "w5_analysis.png"
shot "$BASE/preview.html?to=/awards" "w6_awards.png"
shot "$BASE/preview.html?to=/platform" "w7_platform.png"
echo done
