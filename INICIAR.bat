@echo off
setlocal EnableExtensions
title CORPALIV - Iniciar proyecto

echo.
echo ============================================
echo   CORPALIV - Iniciar proyecto
echo ============================================
echo.

set "APP=%~dp0"
set "RAIZ=%~dp0.."
set "BACKEND=%RAIZ%\CORPALIV-Backend"
set "SEMILLA=%APP%semilla.sql"
set "JAVA_HOME_ORIG=%JAVA_HOME%"
set "ANDROID_HOME_ORIG=%ANDROID_HOME%"

set "GITEXE=git"
where git >nul 2>nul
if errorlevel 1 set "GITEXE=C:\Program Files\Git\cmd\git.exe"

docker --version >nul 2>nul
if errorlevel 1 (
    echo Docker Desktop no esta abierto o no esta instalado.
    goto :error
)

echo [1/7] Detectando Java...
set "JAVA_HOME="
if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not defined JAVA_HOME if exist "%LOCALAPPDATA%\Programs\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%LOCALAPPDATA%\Programs\Android Studio\jbr"
if not defined JAVA_HOME if defined JAVA_HOME_ORIG set "JAVA_HOME=%JAVA_HOME_ORIG%"
if not defined JAVA_HOME (
    echo No se encontro el JBR de Android Studio. Instala Android Studio.
    goto :error
)
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo JAVA_HOME no es valido: %JAVA_HOME%
    goto :error
)
echo   Java: %JAVA_HOME%

echo.
echo [2/7] Detectando Android SDK...
set "ANDROID_HOME="
if defined ANDROID_HOME_ORIG set "ANDROID_HOME=%ANDROID_HOME_ORIG%"
if not defined ANDROID_HOME if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
if not defined ANDROID_HOME if exist "%USERPROFILE%\AppData\Local\Android\Sdk\platform-tools\adb.exe" set "ANDROID_HOME=%USERPROFILE%\AppData\Local\Android\Sdk"
if not defined ANDROID_HOME (
    echo No se encontro el SDK de Android. Instala Android Studio y abre un emulador una vez.
    goto :error
)
set "ANDROID_SDK_ROOT=%ANDROID_HOME%"
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
set "PATH=%ANDROID_HOME%\platform-tools;%PATH%"
if not exist "%ADB%" (
    echo No se encontro adb en: %ADB%
    goto :error
)
echo   SDK: %ANDROID_HOME%

echo.
echo [3/7] Verificando backend...
if not exist "%BACKEND%\docker-compose.yml" (
    echo   Clonando CORPALIV-Backend...
    "%GITEXE%" clone https://github.com/valeitt/CORPALIV-Backend.git "%BACKEND%"
    if errorlevel 1 goto :error
) else (
    echo   Backend ya presente.
)

echo.
echo [4/7] Verificando MySQL...
docker ps --filter "name=corpaliv-mysql" --filter "status=running" --format "{{.Names}}" | findstr "corpaliv-mysql" >nul
if errorlevel 1 (
    docker ps -a --filter "name=corpaliv-mysql" --format "{{.Names}}" | findstr "corpaliv-mysql" >nul
    if errorlevel 1 (
        echo   Creando corpaliv-mysql...
        docker run -d --name corpaliv-mysql -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 mysql:8.0
        if errorlevel 1 goto :error
    ) else (
        echo   Encendiendo corpaliv-mysql...
        docker start corpaliv-mysql
        if errorlevel 1 goto :error
    )
    echo   Esperando a MySQL...
    set /a MYSQL_INTENTOS=0
:mysql_esperar
    docker exec corpaliv-mysql mysqladmin -uroot -proot ping >nul 2>nul
    if not errorlevel 1 goto :mysql_listo
    set /a MYSQL_INTENTOS+=1
    if %MYSQL_INTENTOS% GEQ 40 (
        echo   MySQL no respondio. Revisa Docker Desktop.
        goto :error
    )
    timeout /t 2 >nul
    goto :mysql_esperar
) else (
    echo   MySQL ya esta encendido.
)
:mysql_listo
docker exec corpaliv-mysql mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS bd_users; CREATE DATABASE IF NOT EXISTS bd_cliente; CREATE DATABASE IF NOT EXISTS bd_compra;"
if errorlevel 1 goto :error

echo.
echo [5/7] Levantando backend...
pushd "%BACKEND%"
docker compose up -d --build
if errorlevel 1 goto :error
popd

echo   Esperando a la API...
set /a API_INTENTOS=0
:api_esperar
curl.exe -s -o nul http://localhost:8080/api/programas
if not errorlevel 1 goto :api_listo
set /a API_INTENTOS+=1
if %API_INTENTOS% GEQ 60 (
    echo   La API no respondio. Revisa: docker compose logs -f api-gateway
    goto :error
)
timeout /t 2 >nul
goto :api_esperar
:api_listo
echo   Backend listo.

echo.
echo [6/7] Cargando datos iniciales...
set "ADMIN_COUNT=0"
for /f "delims=" %%c in ('docker exec corpaliv-mysql mysql -uroot -proot -N -e "SELECT COUNT(*) FROM bd_users.users WHERE email='admin@corpaliv.cl'" 2^>nul') do set "ADMIN_COUNT=%%c"
if not "%ADMIN_COUNT%"=="0" (
    echo   Los datos ya existen. Se omiten.
    goto :seed_listo
)
if not exist "%SEMILLA%" (
    echo   Falta semilla.sql junto a este script.
    goto :error
)
docker exec -i corpaliv-mysql mysql -uroot -proot < "%SEMILLA%"
if errorlevel 1 goto :error
echo   Datos cargados.
:seed_listo

echo.
echo [7/7] Compilando e instalando la app...
"%ADB%" devices | findstr /r /c:"device$" >nul
if errorlevel 1 (
    echo   No hay emulador conectado. Enciendelo desde Android Studio y vuelve a hacer doble clic.
    goto :error
)
echo   Redirigiendo localhost:8080 al emulador...
"%ADB%" reverse tcp:8080 tcp:8080
if errorlevel 1 goto :error
pushd "%APP%"
call gradlew.bat assembleDebug --no-daemon
if errorlevel 1 goto :error
"%ADB%" install -r app\build\outputs\apk\debug\app-debug.apk
if errorlevel 1 goto :error
popd

echo.
echo ============================================
echo   LISTO. Abre CORPALIV en el emulador.
echo   Usuario: admin@corpaliv.cl
echo   Clave:   Admin123!
echo ============================================
goto :fin

:error
echo.
echo Ha ocurrido un problema. Revisa el mensaje de arriba.

:fin
echo.
pause
endlocal
