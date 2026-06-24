@echo off
echo ==========================================
echo   DAMAS EN RED - Inicio Rapido
echo ==========================================
echo.

echo Compilando...
javac -d bin src/modelo/*.java src/red/*.java src/presentacion/*.java

if errorlevel 1 (
    echo Error de compilacion
    pause
    exit /b
)

echo.
echo Compilacion exitosa.
echo.

echo Iniciando servidor (consola visible)...
start "Servidor" java -cp bin red.Servidor

timeout /t 2

echo Iniciando Jugador 1 (GUI - sin consola)...
start "Jugador 1 - BLANCO" javaw -cp bin presentacion.InterfazGraficaSwing localhost 5000

timeout /t 1

echo Iniciando Jugador 2 (GUI - sin consola)...
start "Jugador 2 - NEGRO" javaw -cp bin presentacion.InterfazGraficaSwing localhost 5000

echo.
echo Partida iniciada!
echo Puedes cerrar esta ventana.
pause

// Este archivo .bat compila el proyecto
// inicia el servidor en una consola separada 
// y luego lanza dos instancias de la interfaz gráfica para los jugadores.

// Para iniciar el juego, simplemente haz doble clic en este archivo 
// Asegúrate de tener Java instalado y configurado en tu sistema.

