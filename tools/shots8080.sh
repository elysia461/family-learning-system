#!/usr/bin/env bash
# 重新生成 docs/screenshots 里的网页端截图。
# 前置：先起后端（cd _ref/backend && npm start），确认 http://127.0.0.1:8080/login 可访问。
# 用法：bash tools/shots8080.sh
set -u
EDGE="/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"
BASE="http://127.0.0.1:8080"
OUT="D:/AndroidProjects/docs/screenshots"
PROF_ROOT="C:/Users/ASUS/AppData/Local/Temp"

SHOTS="w1_login.png:/login
w2_dash.png:/preview.html?to=/dashboard
w3_task.png:/preview.html?to=/tasks
w4_grade.png:/preview.html?to=/grades
w5_analysis.png:/preview.html?to=/analysis
w6_awards.png:/preview.html?to=/awards
w7_platform.png:/preview.html?to=/platform"

shot () {
  local file="$1" path="$2"
  local tmp="$OUT/.tmp_$file"
  local prof="$PROF_ROOT/ep_${file%.png}"
  rm -rf "$prof" "$tmp"
  timeout 90 "$EDGE" --headless --disable-gpu --no-sandbox --hide-scrollbars \
    --user-data-dir="$prof" --window-size=1440,960 --virtual-time-budget=12000 \
    --screenshot="$tmp" "$BASE$path" > /dev/null 2>&1
  if [ -s "$tmp" ]; then
    mv -f "$tmp" "$OUT/$file"
    ls -l "$OUT/$file" | awk '{print $5, $9}'
  else
    rm -f "$tmp"
    echo "!! $file 截图失败（后端没起？）已保留原图"
  fi
}

for entry in $SHOTS; do
  shot "${entry%%:*}" "${entry#*:}"
done
echo done
