package modelo;

/**
 * Tablero de damas de 8x8 casillas.
 * 
 * Coordenadas: fila 0 = arriba, fila 7 = abajo
 *              col 0 = izquierda, col 7 = derecha
 * 
 * Las casillas validas para jugar son las oscuras:
 * donde (fila + columna) es IMPAR.
 */
public class Tablero {
    
    // Matriz que almacena el estado de cada casilla
    private Ficha[][] casillas;
    
    /**
     * Constructor: crea un tablero vacio.
     * Despues hay que llamar a inicializar() para colocar las fichas.
     */
    public Tablero() {
        casillas = new Ficha[8][8];
        
        // Todas las casillas comienzan vacias
        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                casillas[fila][col] = Ficha.VACIA;
            }
        }
    }
    
    /**
     * Coloca las fichas en su posicion inicial.
     * Blancas en filas 0,1,2 (arriba)
     * Negras en filas 5,6,7 (abajo)
     * Solo en casillas oscuras (suma impar)
     */
    public void inicializar() {
        // Blancas: filas 0, 1 y 2
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 8; col++) {
                if ((fila + col) % 2 != 0) {
                    casillas[fila][col] = Ficha.BLANCA;
                }
            }
        }
        
        // Negras: filas 5, 6 y 7
        for (int fila = 5; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                if ((fila + col) % 2 != 0) {
                    casillas[fila][col] = Ficha.NEGRA;
                }
            }
        }
    }
    
    /**
     * Obtiene la ficha en una posicion.
     * 
     * @param fila 0-7
     * @param col 0-7
     * @return Ficha en esa posicion (BLANCA, NEGRA o VACIA)
     */
    public Ficha obtenerFicha(int fila, int col) {
        validarCoordenadas(fila, col);
        return casillas[fila][col];
    }
    
    /**
     * Coloca una ficha en una posicion.
     * 
     * @param fila 0-7
     * @param col 0-7
     * @param ficha BLANCA, NEGRA o VACIA
     */
    public void colocarFicha(int fila, int col, Ficha ficha) {
        validarCoordenadas(fila, col);
        casillas[fila][col] = ficha;
    }
    
    /**
     * Mueve una ficha de origen a destino.
     * El origen se vacia y el destino recibe la ficha.
     * 
     * @param filaOrigen Fila de origen
     * @param colOrigen Columna de origen
     * @param filaDestino Fila de destino
     * @param colDestino Columna de destino
     * @throws IllegalStateException si el origen esta vacio
     */
    public void moverFicha(int filaOrigen, int colOrigen, 
                           int filaDestino, int colDestino) {
        validarCoordenadas(filaOrigen, colOrigen);
        validarCoordenadas(filaDestino, colDestino);
        
        Ficha ficha = casillas[filaOrigen][colOrigen];
        
        if (ficha.esVacia()) {
            throw new IllegalStateException("No se puede mover una casilla vacia");
        }
        
        // Realizar el movimiento
        casillas[filaDestino][colDestino] = ficha;
        casillas[filaOrigen][colOrigen] = Ficha.VACIA;
    }
    
    /**
     * Elimina (vacia) una casilla.
     * Util para eliminar fichas capturadas.
     */
    public void eliminarFicha(int fila, int col) {
        validarCoordenadas(fila, col);
        casillas[fila][col] = Ficha.VACIA;
    }
    
    /**
     * Verifica si una posicion esta dentro del tablero.
     * 
     * @return true si esta dentro, false si no
     */
    public boolean estaDentroDelTablero(int fila, int col) {
        return fila >= 0 && fila < 8 && col >= 0 && col < 8;
    }
    
    /**
     * Valida que las coordenadas esten entre 0 y 7.
     * Lanza excepcion si no es asi.
     */
    private void validarCoordenadas(int fila, int col) {
        if (!estaDentroDelTablero(fila, col)) {
            throw new IllegalArgumentException(
                "Coordenadas invalidas: (" + fila + ", " + col + ")"
            );
        }
    }
    
    /**
     * Representacion en texto del tablero para depuracion.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  a b c d e f g h\n");
        
        for (int fila = 0; fila < 8; fila++) {
            sb.append((8 - fila)).append(" ");
            
            for (int col = 0; col < 8; col++) {
                Ficha f = casillas[fila][col];
                
                if (f.esBlanco()) {
                    sb.append("B ");
                } else if (f.esNegro()) {
                    sb.append("N ");
                } else {
                    // Casilla oscura vacia o casilla clara (no jugable)
                    if ((fila + col) % 2 != 0) {
                        sb.append(". ");
                    } else {
                        sb.append("  ");
                    }
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
