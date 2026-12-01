#!/usr/bin/env bash
set -u
FE="D:/AndroidProjects/_ref/frontend"
BE="D:/AndroidProjects/_ref/backend"
OUTW='D:\AndroidProjects'
EDGE="/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"
NPM="D:/Node/node_modules/npm/bin/npm-cli.js"

taskkill //F //IM node.exe //T > /dev/null 2>&1
sleep 1

(cd "$BE" && node src/index.js > /tmp/be.log 2>&1 &)
sleep 2
curl -s -o /dev/null -w "backend=%{http_code}\n" http://127.0.0.1:8080/api/health

(cd "$FE" && node "$NPM" run dev > /tmp/fe.log 2>&1 &)
for i in $(seq 1 30); do
  code=$(curl -s -o /dev/null -w "%{http_code}" http://127.0.0.1:5173/ 2>/dev/null)
  [ "$code" = "200" ] && break
  sleep 2
done
echo "vite=$code"

shot () {
  local url="$1"; local file="$2"
  rm -f "$OUTW\\$file"
  local prof="C:\\Users\\ASUS\\AppData\\Local\\Temp\\edgeprof_$file"
  rm -rf "$prof"
  "$EDGE" --headless --disable-gpu --no-sandbox --hide-scrollbars \
    --user-data-dir="$prof" \
    --window-size=1440,960 --virtual-time-budget=15000 \
    --screenshot="$OUTW\\$file" "$url" > /dev/null 2>&1
  ls -l "/d/AndroidProjects/$file" 2>/dev/null | awk '{print $5, $9}'
}

shot "http://127.0.0.1:5173/login" "w1_login.png"
shot "http://127.0.0.1:5173/preview.html?to=/dashboard" "w2_dash.png"
shot "http://127.0.0.1:5173/preview.html?to=/tasks" "w3_task.png"
shot "http://127.0.0.1:5173/preview.html?to=/grades" "w4_grade.png"
shot "http://127.0.0.1:5173/preview.html?to=/analysis" "w5_analysis.png"

taskkill //F //IM node.exe //T > /dev/null 2>&1
echo done
