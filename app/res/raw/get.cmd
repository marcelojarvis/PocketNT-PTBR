@echo off
rem Installs a program that was downloaded beside this file.   get.cmd NAME   (see Programs.java)
rem Many installers are 32-bit programs, which do not run here; what they carry for ARM is unpacked instead.
setlocal
cd /d "%~dp0"
set Z="%ProgramFiles%\7-Zip\7z.exe"
title Installing...
echo.
echo   Installing. This window closes by itself when it is done.
echo.
goto %1

:7zip
7zip.exe /S
if not exist %Z% goto failed
call :icon "7-Zip" "%ProgramFiles%\7-Zip\7zFM.exe"
del 7zip.exe
goto done

:notepadpp
%Z% x -y -bso0 -bsp1 notepadpp.zip -o"%ProgramFiles%\Notepad++" || goto failed
call :icon "Notepad++" "%ProgramFiles%\Notepad++\notepad++.exe"
del notepadpp.zip
goto done

:vlc
rd /s /q vlc 2>nul
%Z% x -y -bso0 -bsp1 vlc.7z -ovlc || goto failed
md "%ProgramFiles%\VideoLAN" 2>nul
rd /s /q "%ProgramFiles%\VideoLAN\VLC" 2>nul
for /d %%d in (vlc\*) do move "%%d" "%ProgramFiles%\VideoLAN\VLC" >nul
if not exist "%ProgramFiles%\VideoLAN\VLC\vlc.exe" goto failed
rem Its question about the network at the first start is answered with no.
md "%APPDATA%\vlc" 2>nul
if not exist "%APPDATA%\vlc\vlcrc" (echo [qt]& echo qt-privacy-ask=0& echo [core]& echo metadata-network-access=0) >"%APPDATA%\vlc\vlcrc"
call :icon "VLC" "%ProgramFiles%\VideoLAN\VLC\vlc.exe"
rd /s /q vlc
del vlc.7z
goto done

:winrar
rem The x64 installer, silent. If it cannot run, 7-Zip takes the files out.
start /wait winrar.exe /S
if exist "%ProgramFiles%\WinRAR\WinRAR.exe" goto winrar_icons
if not exist %Z% goto failed
%Z% x -y -bso0 -bsp1 winrar.exe -o"%ProgramFiles%\WinRAR" || goto failed
if not exist "%ProgramFiles%\WinRAR\WinRAR.exe" goto failed
:winrar_icons
call :icon "WinRAR" "%ProgramFiles%\WinRAR\WinRAR.exe"
del winrar.exe
goto done

:chrome
rem An MSI with an installer, with an archive, with another installer, with the browser.
rd /s /q chrome 2>nul
echo   1 of 4
%Z% e -y -bso0 -bsp1 chrome.msi Binary.GoogleChromeInstaller -ochrome || goto failed
del chrome.msi
echo   2 of 4
%Z% e -y -bso0 -bsp1 -r chrome\Binary.GoogleChromeInstaller updater.7z -ochrome
if not exist chrome\updater.7z goto failed
del chrome\Binary.GoogleChromeInstaller
echo   3 of 4
%Z% e -y -bso0 -bsp1 -r chrome\updater.7z *_chrome_installer.exe -ochrome || goto failed
del chrome\updater.7z
for %%f in (chrome\*_chrome_installer.exe) do %Z% e -y -bso0 -bsp1 -r "%%f" chrome.7z -ochrome
if not exist chrome\chrome.7z goto failed
del chrome\*_chrome_installer.exe
echo   4 of 4
%Z% x -y -bso0 -bsp1 chrome\chrome.7z -ochrome || goto failed
del chrome\chrome.7z
md "%ProgramFiles%\Google\Chrome" 2>nul
rd /s /q "%ProgramFiles%\Google\Chrome\Application" 2>nul
move chrome\Chrome-bin "%ProgramFiles%\Google\Chrome\Application" >nul
if not exist "%ProgramFiles%\Google\Chrome\Application\chrome.exe" goto failed
rem Its first window is the browser, not the page that asks to sign in.
call :icon "Google Chrome" "%ProgramFiles%\Google\Chrome\Application\chrome.exe" "--no-first-run --no-default-browser-check"
rd /s /q chrome
goto done

:icon
rem On the desktop and in the Start menu.
powershell -NoProfile -Command "$s = New-Object -ComObject WScript.Shell; foreach ($d in 'Desktop', 'Programs') { $l = $s.CreateShortcut((Join-Path ([Environment]::GetFolderPath($d)) '%~1.lnk')); $l.TargetPath = '%~2'; $l.Arguments = '%~3'; $l.WorkingDirectory = Split-Path '%~2'; $l.Save() }"
exit /b

:failed
echo.
echo   This did not work. Is there enough free space on the phone? Please try again.
pause
exit /b 1

:done
echo ok>%1.done
