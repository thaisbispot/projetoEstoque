@echo off
setlocal
cd /d "%~dp0"
docker compose -p projeto -f docker-compose.windows.yml down -v --rmi local --remove-orphans
pause
