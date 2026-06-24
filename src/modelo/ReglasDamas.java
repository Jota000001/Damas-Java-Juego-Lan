package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase que contiene todas las reglas de validacion del juego de damas.
 * 
 * Responsabilidades:
 * - Validar movimientos legales para peones y damas
 * - Validar capturas validas
 * - Detectar capturas disponibles (para captura obligatoria)
 * - Verificar si un peon debe coronar
 * - Verificar si un jugador tiene movimientos legales (para victoria)
 * 
 * Todos los metodos son estaticos porque solo validan, no guardan estado.
 */
public class ReglasDamas {
    
    // ============================================================
    // MOVIMIENTO LEGAL (PRINCIPAL)
    // ============================================================
    
    /**
     * Verifica si un movimiento es legal segun las reglas de damas.
     * 
     * @param tablero   Estado actual del tablero
     * @param origenX   Fila de origen (0-7)
     * @param origenY   Columna de origen (0-7)
     * @param destinoX  Fila de destino (0-7)
     * @param destinoY  Columna de destino (0-7)
     * @param esBlanco  true si el jugador que mueve es BLANCO, false si es NEGRO
     * @return true si el movimiento es legal, false en caso contrario
     */
    public static boolean esMovimientoLegal(Tablero tablero, 
                                            int origenX, int origenY,
                                            int destinoX, int destinoY,
                                            boolean esBlanco) {
        
        // ============================================================
        // VALIDACIONES BASICAS
        // ============================================================
        
        // Verificar que las coordenadas esten dentro del tablero
        if (!tablero.estaDentroDelTablero(origenX, origenY) ||
            !tablero.estaDentroDelTablero(destinoX, destinoY)) {
            return false;
        }
        
        // Verificar que la casilla origen tenga una ficha
        Ficha fichaOrigen = tablero.obtenerFicha(origenX, origenY);
        if (fichaOrigen.esVacia()) return false;
        
        // Verificar que la ficha sea del color correcto
        if (esBlanco && !fichaOrigen.esBlanco()) return false;
        if (!esBlanco && !fichaOrigen.esNegro()) return false;
        
        // Verificar que la casilla destino este vacia
        if (!tablero.obtenerFicha(destinoX, destinoY).esVacia()) return false;
        
        // Verificar que el destino sea una casilla oscura (valida para jugar)
        if ((destinoX + destinoY) % 2 == 0) return false;
        
        // Calcular diferencias de fila y columna
        int deltaFila = Math.abs(destinoX - origenX);
        int deltaCol = Math.abs(destinoY - origenY);
        
        // Verificar que sea un movimiento diagonal
        if (deltaFila != deltaCol) return false;
        
        // ============================================================
        // MOVIMIENTO DE PEON
        // ============================================================
        if (fichaOrigen.esPeon()) {
            // Los peones solo se mueven 1 o 2 casillas
            if (deltaFila < 1 || deltaFila > 2) return false;
            
            // Los peones solo se mueven hacia adelante
            if (esBlanco && destinoX <= origenX) return false;
            if (!esBlanco && destinoX >= origenX) return false;
            
            // Movimiento simple (1 casilla) es valido
            if (deltaFila == 1) return true;
            
            // Movimiento de captura (2 casillas) debe validarse
            if (deltaFila == 2) {
                return esCapturaValida(tablero, origenX, origenY, destinoX, destinoY, esBlanco);
            }
        }
        
        // ============================================================
        // MOVIMIENTO DE DAMA
        // ============================================================
        if (fichaOrigen.esDama()) {
            // Las damas se mueven al menos 1 casilla
            if (deltaFila < 1) return false;
            
            // Calcular la direccion del movimiento
            int pasoX = (destinoX - origenX) / deltaFila;
            int pasoY = (destinoY - origenY) / deltaCol;
            
            // Verificar que el camino este despejado
            int x = origenX + pasoX;
            int y = origenY + pasoY;
            boolean hayFichaEnCamino = false;
            Ficha fichaEnCamino = null;
            int filaFicha = -1, colFicha = -1;
            
            while (x != destinoX || y != destinoY) {
                Ficha f = tablero.obtenerFicha(x, y);
                if (!f.esVacia()) {
                    // Si ya habia una ficha en el camino, no es valido
                    if (hayFichaEnCamino) return false;
                    hayFichaEnCamino = true;
                    fichaEnCamino = f;
                    filaFicha = x;
                    colFicha = y;
                }
                x += pasoX;
                y += pasoY;
            }
            
            // Si no hay ficha en el camino, es movimiento simple
            if (!hayFichaEnCamino) return true;
            
            // Si hay una ficha, debe ser enemiga (captura)
            if (esBlanco && !fichaEnCamino.esNegro()) return false;
            if (!esBlanco && !fichaEnCamino.esBlanco()) return false;
            
            // Verificar que la casilla despues de la ficha enemiga este vacia
            int despuesX = filaFicha + pasoX;
            int despuesY = colFicha + pasoY;
            if (!tablero.estaDentroDelTablero(despuesX, despuesY)) return false;
            if (!tablero.obtenerFicha(despuesX, despuesY).esVacia()) return false;
            
            return true;
        }
        
        return false;
    }
    
    // ============================================================
    // VALIDAR CAPTURA
    // ============================================================
    
    /**
     * Verifica si una captura es valida.
     * 
     * @param tablero   Estado actual del tablero
     * @param origenX   Fila de origen
     * @param origenY   Columna de origen
     * @param destinoX  Fila de destino
     * @param destinoY  Columna de destino
     * @param esBlanco  true si el jugador que captura es BLANCO
     * @return true si la captura es valida, false en caso contrario
     */
    public static boolean esCapturaValida(Tablero tablero, int origenX, int origenY,
                                          int destinoX, int destinoY, boolean esBlanco) {
        
        int deltaFila = Math.abs(destinoX - origenX);
        int deltaCol = Math.abs(destinoY - origenY);
        
        // Debe ser diagonal
        if (deltaFila != deltaCol) return false;
        if (deltaFila < 1) return false;
        
        Ficha fichaOrigen = tablero.obtenerFicha(origenX, origenY);
        
        // ============================================================
        // CAPTURA DE PEON (SOLO HACIA ADELANTE)
        // ============================================================
        if (fichaOrigen.esPeon()) {
            // Los peones solo capturan a 2 casillas
            if (deltaFila != 2) return false;
            
            // Los peones solo capturan hacia adelante
            if (esBlanco && destinoX <= origenX) return false;
            if (!esBlanco && destinoX >= origenX) return false;
            
            // El destino debe estar vacio
            if (!tablero.obtenerFicha(destinoX, destinoY).esVacia()) return false;
            
            // Debe haber una ficha enemiga en el medio
            int medioX = (origenX + destinoX) / 2;
            int medioY = (origenY + destinoY) / 2;
            Ficha fichaMedio = tablero.obtenerFicha(medioX, medioY);
            
            if (esBlanco && !fichaMedio.esNegro()) return false;
            if (!esBlanco && !fichaMedio.esBlanco()) return false;
            
            return true;
        }
        
        // ============================================================
        // CAPTURA DE DAMA (CUALQUIER DIRECCION)
        // ============================================================
        if (fichaOrigen.esDama()) {
            // Las damas pueden capturar en cualquier direccion
            int pasoX = (destinoX - origenX) / deltaFila;
            int pasoY = (destinoY - origenY) / deltaCol;
            
            int x = origenX + pasoX;
            int y = origenY + pasoY;
            boolean encontroEnemigo = false;
            
            // Verificar el camino
            while (x != destinoX || y != destinoY) {
                Ficha f = tablero.obtenerFicha(x, y);
                if (!f.esVacia()) {
                    // Si ya habia una ficha enemiga, no es valido
                    if (encontroEnemigo) return false;
                    
                    // Debe ser una ficha enemiga
                    if (esBlanco && !f.esNegro()) return false;
                    if (!esBlanco && !f.esBlanco()) return false;
                    
                    encontroEnemigo = true;
                }
                x += pasoX;
                y += pasoY;
            }
            
            // Debe haber encontrado una ficha enemiga
            if (!encontroEnemigo) return false;
            
            // El destino debe estar vacio
            if (!tablero.obtenerFicha(destinoX, destinoY).esVacia()) return false;
            
            return true;
        }
        
        return false;
    }
    
    // ============================================================
    // OBTENER CAPTURAS DISPONIBLES
    // ============================================================
    
    /**
     * Obtiene todas las capturas disponibles para un jugador.
     * 
     * @param tablero   Estado actual del tablero
     * @param esBlanco  true para BLANCO, false para NEGRO
     * @return Lista de movimientos de captura [origenX, origenY, destinoX, destinoY]
     */
    public static List<int[]> obtenerCapturasDisponibles(Tablero tablero, boolean esBlanco) {
        List<int[]> capturas = new ArrayList<>();
        
        // Recorrer todo el tablero
        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                Ficha ficha = tablero.obtenerFicha(fila, col);
                
                // Verificar que sea una ficha del color correcto
                if (esBlanco && !ficha.esBlanco()) continue;
                if (!esBlanco && !ficha.esNegro()) continue;
                
                // ============================================================
                // CAPTURAS DE PEON (SOLO HACIA ADELANTE)
                // ============================================================
                if (ficha.esPeon()) {
                    int[][] direcciones;
                    if (esBlanco) {
                        direcciones = new int[][]{{2, -2}, {2, 2}}; // Hacia abajo
                    } else {
                        direcciones = new int[][]{{-2, -2}, {-2, 2}}; // Hacia arriba
                    }
                    
                    for (int[] dir : direcciones) {
                        int destinoX = fila + dir[0];
                        int destinoY = col + dir[1];
                        
                        if (tablero.estaDentroDelTablero(destinoX, destinoY)) {
                            if (esCapturaValida(tablero, fila, col, destinoX, destinoY, esBlanco)) {
                                capturas.add(new int[]{fila, col, destinoX, destinoY});
                            }
                        }
                    }
                }
                
                // ============================================================
                // CAPTURAS DE DAMA (CUALQUIER DIRECCION)
                // ============================================================
                if (ficha.esDama()) {
                    int[][] direcciones = {{-1,-1}, {-1,1}, {1,-1}, {1,1}};
                    
                    for (int[] dir : direcciones) {
                        int distancia = 1;
                        while (true) {
                            int destinoX = fila + dir[0] * distancia;
                            int destinoY = col + dir[1] * distancia;
                            
                            if (!tablero.estaDentroDelTablero(destinoX, destinoY)) break;
                            
                            if (esCapturaValida(tablero, fila, col, destinoX, destinoY, esBlanco)) {
                                capturas.add(new int[]{fila, col, destinoX, destinoY});
                            }
                            
                            // Si hay una ficha en el camino, no seguir mas alla
                            Ficha f = tablero.obtenerFicha(destinoX, destinoY);
                            if (!f.esVacia()) break;
                            
                            distancia++;
                        }
                    }
                }
            }
        }
        return capturas;
    }
    
    // ============================================================
    // METODOS AUXILIARES
    // ============================================================
    
    /**
     * Verifica si un jugador tiene al menos una captura disponible.
     * Las capturas son obligatorias en damas.
     * 
     * @param tablero   Estado actual del tablero
     * @param esBlanco  true para BLANCO, false para NEGRO
     * @return true si hay al menos una captura disponible
     */
    public static boolean hayCapturasDisponibles(Tablero tablero, boolean esBlanco) {
        return !obtenerCapturasDisponibles(tablero, esBlanco).isEmpty();
    }
    
    /**
     * Verifica si un peon debe coronar a dama.
     * 
     * @param tablero  Estado actual del tablero
     * @param fila     Fila donde se encuentra la ficha
     * @param col      Columna donde se encuentra la ficha
     * @return true si el peon debe coronar, false en caso contrario
     */
    public static boolean debeCoronar(Tablero tablero, int fila, int col) {
        Ficha ficha = tablero.obtenerFicha(fila, col);
        
        // Si ya es dama, no coronar de nuevo
        if (ficha.esDama()) {
            return false;
        }
        
        // BLANCO corona al llegar a la fila 7
        if (ficha == Ficha.BLANCA && fila == 7) {
            return true;
        }
        
        // NEGRO corona al llegar a la fila 0
        if (ficha == Ficha.NEGRA && fila == 0) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Verifica si un jugador tiene al menos un movimiento legal disponible.
     * Se usa para determinar si el jugador ha perdido.
     * 
     * @param tablero   Estado actual del tablero
     * @param esBlanco  true para BLANCO, false para NEGRO
     * @return true si hay al menos un movimiento legal
     */
    public static boolean hayMovimientosLegales(Tablero tablero, boolean esBlanco) {
        // Primero verificar capturas obligatorias
        if (hayCapturasDisponibles(tablero, esBlanco)) {
            return true;
        }
        
        // Si no hay capturas, verificar movimientos simples
        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                Ficha ficha = tablero.obtenerFicha(fila, col);
                
                if (esBlanco && !ficha.esBlanco()) continue;
                if (!esBlanco && !ficha.esNegro()) continue;
                
                // Verificar las 4 direcciones diagonales
                int[][] direcciones = {{-1,-1}, {-1,1}, {1,-1}, {1,1}};
                
                for (int[] dir : direcciones) {
                    // Para peones: solo 1 casilla hacia adelante
                    if (ficha.esPeon()) {
                        int destinoX = fila + dir[0];
                        int destinoY = col + dir[1];
                        
                        if (tablero.estaDentroDelTablero(destinoX, destinoY)) {
                            if (esMovimientoLegal(tablero, fila, col, destinoX, destinoY, esBlanco)) {
                                return true;
                            }
                        }
                    }
                    
                    // Para damas: cualquier distancia en cualquier direccion
                    if (ficha.esDama()) {
                        int distancia = 1;
                        while (true) {
                            int destinoX = fila + dir[0] * distancia;
                            int destinoY = col + dir[1] * distancia;
                            
                            if (!tablero.estaDentroDelTablero(destinoX, destinoY)) break;
                            
                            if (esMovimientoLegal(tablero, fila, col, destinoX, destinoY, esBlanco)) {
                                return true;
                            }
                            
                            Ficha f = tablero.obtenerFicha(destinoX, destinoY);
                            if (!f.esVacia()) break;
                            
                            distancia++;
                        }
                    }
                }
            }
        }
        return false;
    }
}