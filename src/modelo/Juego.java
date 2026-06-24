package modelo;

/**
 * Orquestador principal del juego de damas.
 * 
 * Responsabilidades:
 * - Mantener el estado del juego (tablero, turno, ganador)
 * - Validar y ejecutar movimientos
 * - Gestionar la coronacion de peones a damas
 * - Cambiar turnos
 * - Detectar cuando hay un ganador
 * 
 * Esta clase es el puente entre la logica (Tablero, ReglasDamas)
 * y la red (Servidor, Cliente).
 */
public class Juego {
    
    // ============================================================
    // ATRIBUTOS
    // ============================================================
    
    private Tablero tablero;           // Estado actual del tablero
    private boolean turnoBlanco;       // true = turno de BLANCO, false = turno de NEGRO
    private String ganador;            // "BLANCO", "NEGRO" o null si no hay ganador
    private boolean partidaTerminada;  // true si la partida ha finalizado
    
    // ============================================================
    // CONSTRUCTOR
    // ============================================================
    
    /**
     * Constructor: crea un nuevo juego con el tablero inicializado.
     * Las blancas siempre empiezan.
     */
    public Juego() {
        this.tablero = new Tablero();
        this.tablero.inicializar();
        this.turnoBlanco = true;
        this.ganador = null;
        this.partidaTerminada = false;
        
        System.out.println("Juego creado. Turno inicial: BLANCO");
    }
    
    // ============================================================
    // METODO PRINCIPAL: INTENTAR MOVIMIENTO
    // ============================================================
    
    /**
     * Intenta realizar un movimiento en el tablero.
     * 
     * @param origenX  Fila de origen (0-7)
     * @param origenY  Columna de origen (0-7)
     * @param destinoX Fila de destino (0-7)
     * @param destinoY Columna de destino (0-7)
     * @return true si el movimiento se realizo con exito, false en caso contrario
     */
    public boolean intentarMovimiento(int origenX, int origenY, 
                                      int destinoX, int destinoY) {
        
        System.out.println("  ===== Juego.intentarMovimiento() =====");
        System.out.println("    Origen: (" + origenX + "," + origenY + ")");
        System.out.println("    Destino: (" + destinoX + "," + destinoY + ")");
        System.out.println("    Turno actual: " + (turnoBlanco ? "BLANCO" : "NEGRO"));
        System.out.println("    Partida terminada: " + partidaTerminada);
        
        // ============================================================
        // VALIDACIONES PREVIAS
        // ============================================================
        
        // Si la partida ya termino, no se puede mover
        if (partidaTerminada) {
            System.out.println("    Partida terminada");
            return false;
        }
        
        // Obtener la ficha en la posicion de origen
        Ficha fichaOrigen = tablero.obtenerFicha(origenX, origenY);
        System.out.println("    Ficha en origen: " + fichaOrigen);
        
        // Verificar que la ficha sea del color que tiene el turno
        if (turnoBlanco && !fichaOrigen.esBlanco()) {
            System.out.println("    No es BLANCO");
            return false;
        }
        if (!turnoBlanco && !fichaOrigen.esNegro()) {
            System.out.println("    No es NEGRO");
            return false;
        }
        
        // Verificar si hay capturas obligatorias
        boolean hayCapturas = ReglasDamas.hayCapturasDisponibles(tablero, turnoBlanco);
        System.out.println("    Hay capturas: " + hayCapturas);
        
        // Si hay capturas, el movimiento debe ser una captura (2 casillas)
        if (hayCapturas) {
            int deltaFila = Math.abs(destinoX - origenX);
            if (deltaFila < 2) {
                System.out.println("    Captura obligatoria y no es captura");
                return false;
            }
        }
        
        // Validar el movimiento con las reglas del juego
        boolean movimientoValido = ReglasDamas.esMovimientoLegal(
            tablero, origenX, origenY, destinoX, destinoY, turnoBlanco
        );
        System.out.println("    Movimiento valido: " + movimientoValido);
        
        if (!movimientoValido) {
            System.out.println("    Movimiento invalido");
            return false;
        }
        
        // ============================================================
        // EJECUTAR MOVIMIENTO
        // ============================================================
        
        int deltaFila = Math.abs(destinoX - origenX);
        int deltaCol = Math.abs(destinoY - origenY);
        
        // Verificar si es una captura
        boolean esCaptura = false;
        Ficha fichaCapturada = null;
        int medioX = -1, medioY = -1;
        
        if (deltaFila >= 2 && deltaFila == deltaCol) {
            int pasoX = (destinoX - origenX) / deltaFila;
            int pasoY = (destinoY - origenY) / deltaCol;
            
            int x = origenX + pasoX;
            int y = origenY + pasoY;
            
            // Buscar la ficha en el camino (para captura)
            while (x != destinoX || y != destinoY) {
                Ficha f = tablero.obtenerFicha(x, y);
                if (!f.esVacia()) {
                    esCaptura = true;
                    fichaCapturada = f;
                    medioX = x;
                    medioY = y;
                    break;
                }
                x += pasoX;
                y += pasoY;
            }
        }
        
        // Realizar el movimiento
        tablero.moverFicha(origenX, origenY, destinoX, destinoY);
        System.out.println("    Movimiento realizado");
        
        // Si es captura, eliminar la ficha capturada
        if (esCaptura && fichaCapturada != null) {
            tablero.eliminarFicha(medioX, medioY);
            System.out.println("    Captura en (" + medioX + "," + medioY + ")");
        }
        
        // ============================================================
        // CORONACION
        // ============================================================
        System.out.println("  ===== CORONACION =====");
        
        // Obtener la ficha que se movio
        Ficha fichaMovida = tablero.obtenerFicha(destinoX, destinoY);
        System.out.println("    Ficha en destino: " + fichaMovida);
        System.out.println("    Posicion: (" + destinoX + "," + destinoY + ")");
        
        // Verificar si la ficha debe coronar
        // BLANCO corona si llega a fila 7 y es un peon
        // NEGRO corona si llega a fila 0 y es un peon
        boolean coronar = false;
        Ficha nuevaFicha = null;
        
        if (fichaMovida == Ficha.BLANCA && destinoX == 7) {
            coronar = true;
            nuevaFicha = Ficha.DAMA_BLANCA;
            System.out.println("    BLANCO CORONA en fila 7!");
        } else if (fichaMovida == Ficha.NEGRA && destinoX == 0) {
            coronar = true;
            nuevaFicha = Ficha.DAMA_NEGRA;
            System.out.println("    NEGRO CORONA en fila 0!");
        }
        
        if (coronar) {
            // Realizar la coronacion
            tablero.colocarFicha(destinoX, destinoY, nuevaFicha);
            System.out.println("    CORONACION EXITOSA! " + fichaMovida + " -> " + nuevaFicha);
            
            // Verificar que se guardo correctamente
            Ficha verificacion = tablero.obtenerFicha(destinoX, destinoY);
            System.out.println("    Verificacion: " + verificacion);
        } else {
            System.out.println("    No hay coronacion");
        }
        System.out.println("  ===== FIN CORONACION =====");
        
        // ============================================================
        // CAMBIAR TURNO
        // ============================================================
        turnoBlanco = !turnoBlanco;
        System.out.println("    Nuevo turno: " + (turnoBlanco ? "BLANCO" : "NEGRO"));
        
        // ============================================================
        // VERIFICAR GANADOR
        // ============================================================
        verificarGanador();
        System.out.println("    Ganador: " + ganador);
        System.out.println("  ===== FIN =====\n");
        
        return true;
    }
    
    // ============================================================
    // METODOS PRIVADOS
    // ============================================================
    
    /**
     * Verifica si el jugador actual tiene movimientos legales.
     * Si no tiene, el otro jugador gana.
     */
    private void verificarGanador() {
        // Verificar si el jugador actual tiene movimientos legales
        boolean tieneMovimientos = ReglasDamas.hayMovimientosLegales(tablero, turnoBlanco);
        
        if (!tieneMovimientos) {
            // El jugador que debe mover no puede mover, asi que pierde
            if (turnoBlanco) {
                ganador = "NEGRO";
            } else {
                ganador = "BLANCO";
            }
            partidaTerminada = true;
            System.out.println("  GANADOR: " + ganador + " (sin movimientos)");
            return;
        }
        
        // Verificar si algun jugador se quedo sin fichas
        int blancas = 0, negras = 0;
        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                Ficha f = tablero.obtenerFicha(fila, col);
                if (f.esBlanco()) blancas++;
                if (f.esNegro()) negras++;
            }
        }
        
        if (blancas == 0) {
            ganador = "NEGRO";
            partidaTerminada = true;
            System.out.println("  GANADOR: NEGRO (sin fichas blancas)");
        } else if (negras == 0) {
            ganador = "BLANCO";
            partidaTerminada = true;
            System.out.println("  GANADOR: BLANCO (sin fichas negras)");
        }
    }
    
    // ============================================================
    // GETTERS
    // ============================================================
    
    /**
     * Obtiene el estado actual del tablero.
     * 
     * @return El tablero actual
     */
    public Tablero getTablero() {
        return tablero;
    }
    
    /**
     * Verifica si es el turno de las blancas.
     * 
     * @return true si es turno de BLANCO, false si es turno de NEGRO
     */
    public boolean isTurnoBlanco() {
        return turnoBlanco;
    }
    
    /**
     * Obtiene el ganador de la partida.
     * 
     * @return "BLANCO", "NEGRO" o null si no hay ganador
     */
    public String getGanador() {
        return ganador;
    }
    
    /**
     * Verifica si la partida ha terminado.
     * 
     * @return true si la partida termino, false en caso contrario
     */
    public boolean isPartidaTerminada() {
        return partidaTerminada;
    }
    
    /**
     * Obtiene el color del jugador que debe mover.
     * 
     * @return "BLANCO" o "NEGRO"
     */
    public String getTurno() {
        return turnoBlanco ? "BLANCO" : "NEGRO";
    }
}