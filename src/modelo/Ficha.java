package modelo;

/**
 * Representa una ficha del juego de damas.
 * 
 * Una ficha puede ser de dos colores (BLANCA o NEGRA) y puede
 * estar en estado de peon o dama.
 * 
 * Estados posibles:
 * - BLANCA: Peon blanco
 * - NEGRA: Peon negro
 * - VACIA: Casilla sin ficha
 * - DAMA_BLANCA: Dama blanca (peon que ha coronado)
 * - DAMA_NEGRA: Dama negra (peon que ha coronado)
 */
public enum Ficha {
    BLANCA, NEGRA, VACIA, DAMA_BLANCA, DAMA_NEGRA;
    
    /**
     * Verifica si la ficha es de color blanco.
     * Incluye tanto peones blancos como damas blancas.
     * 
     * @return true si es BLANCA o DAMA_BLANCA, false en caso contrario
     */
    public boolean esBlanco() {
        return this == BLANCA || this == DAMA_BLANCA;
    }
    
    /**
     * Verifica si la ficha es de color negro.
     * Incluye tanto peones negros como damas negras.
     * 
     * @return true si es NEGRA o DAMA_NEGRA, false en caso contrario
     */
    public boolean esNegro() {
        return this == NEGRA || this == DAMA_NEGRA;
    }
    
    /**
     * Verifica si la casilla esta vacia.
     * 
     * @return true si es VACIA, false en caso contrario
     */
    public boolean esVacia() {
        return this == VACIA;
    }
    
    /**
     * Verifica si la ficha es una dama (coronada).
     * 
     * @return true si es DAMA_BLANCA o DAMA_NEGRA, false en caso contrario
     */
    public boolean esDama() {
        return this == DAMA_BLANCA || this == DAMA_NEGRA;
    }
    
    /**
     * Verifica si la ficha es un peon (no coronado).
     * 
     * @return true si es BLANCA o NEGRA, false en caso contrario
     */
    public boolean esPeon() {
        return this == BLANCA || this == NEGRA;
    }
    
    /**
     * Convierte un peon en dama del mismo color.
     * 
     * @return DAMA_BLANCA si era BLANCA, DAMA_NEGRA si era NEGRA,
     *         o la misma ficha si no es un peon
     */
    public Ficha coronar() {
        if (this == BLANCA) return DAMA_BLANCA;
        if (this == NEGRA) return DAMA_NEGRA;
        return this;
    }
    
    /**
     * Obtiene el color base de la ficha, independientemente de si es peon o dama.
     * 
     * @return BLANCA si es blanca (peon o dama),
     *         NEGRA si es negra (peon o dama),
     *         VACIA si la casilla esta vacia
     */
    public Ficha getColorBase() {
        if (this == BLANCA || this == DAMA_BLANCA) return BLANCA;
        if (this == NEGRA || this == DAMA_NEGRA) return NEGRA;
        return VACIA;
    }
}