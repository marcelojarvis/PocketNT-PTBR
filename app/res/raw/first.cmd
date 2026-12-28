@echo off
rem First start of this Windows: Grok on the desktop and in Start, and WinRAR if its installer is here.
rem Nothing here may stop the desktop: a missing browser or a failed install is left for the next start.
setlocal
cd /d "%~dp0"
set Z="%ProgramFiles%\7-Zip\7z.exe"

if exist "%USERPROFILE%\Desktop\Grok.lnk" goto winrar
set EDGE=%ProgramFiles(x86)%\Microsoft\Edge\Application\msedge.exe
if not exist "%EDGE%" set EDGE=%ProgramFiles%\Microsoft\Edge\Application\msedge.exe
set CHROME=%ProgramFiles%\Google\Chrome\Application\chrome.exe
set TARGET=
set ARGS=
if exist "%EDGE%" (
  set "TARGET=%EDGE%"
  set "ARGS=--app=https://grok.com --no-first-run"
) else if exist "%CHROME%" (
  set "TARGET=%CHROME%"
  set "ARGS=--app=https://grok.com --no-first-run --no-default-browser-check"
)
if not defined TARGET goto winrar
powershell -NoProfile -Command "$s = New-Object -ComObject WScript.Shell; foreach ($d in 'Desktop', 'Programs') { $l = $s.CreateShortcut((Join-Path ([Environment]::GetFolderPath($d)) 'Grok.lnk')); $l.TargetPath = '%TARGET%'; $l.Arguments = '%ARGS%'; $l.WorkingDirectory = Split-Path '%TARGET%'; $l.IconLocation = '%~dp0grok.ico'; $l.Save() }"

:winrar
if exist "%ProgramFiles%\WinRAR\WinRAR.exe" goto done
if not exist winrar.exe goto done
start /wait winrar.exe /S
if exist "%ProgramFiles%\WinRAR\WinRAR.exe" goto winrar_icons
if not exist %Z% goto done
%Z% x -y -bso0 -bsp1 winrar.exe -o"%ProgramFiles%\WinRAR"
if not exist "%ProgramFiles%\WinRAR\WinRAR.exe" goto done
:winrar_icons
powershell -NoProfile -Command "$s = New-Object -ComObject WScript.Shell; foreach ($d in 'Desktop', 'Programs') { $l = $s.CreateShortcut((Join-Path ([Environment]::GetFolderPath($d)) 'WinRAR.lnk')); $l.TargetPath = '%ProgramFiles%\WinRAR\WinRAR.exe'; $l.WorkingDirectory = '%ProgramFiles%\WinRAR'; $l.Save() }"
del winrar.exe 2>nul

:done
echo ok>first.done
