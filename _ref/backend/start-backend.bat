@echo off
cd /d D:\AndroidProjects\_ref\backend
start "family-backend" /min cmd /c "node src\index.js > server.log 2>&1"
