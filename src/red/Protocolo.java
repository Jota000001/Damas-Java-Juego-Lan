package red;

import modelo.Ficha;
import modelo.Tablero;

/**
 * Define el protocolo de comunicacion entre el servidor y los clientes.
 * 
 * Este protocolo utiliza mensajes de texto plano con comandos y parametros.
 * Todos los mensajes terminan con un salto de linea.
 * 
 * CODIFICACION DEL TABLERO:
 * - B = Peon BLANCO
 * - b = DAMA_BLANCA (minuscula)
 * - N = Peon NEGRO
 * - n = DAMA_NEGRA (minuscula)
 * - V = VACIA
 * 
 * EJEMPLOS DE MENSAJES:
 * - INICIO BLANCO        → El servidor asigna el color BLANCO al cliente
 * - TURNO NEGRO          → Es el turno de las NEGRAS
 * - TABLERO B,N,V,b,n,V  → Estado del tablero serializado
 * - VICTORIA BLANCO      → Las BLANCAS han ganado
 * - ERROR Movimiento invalido → Error en el movimiento
 * - MOVER 2,1 4,3        → El cliente mueve de (2,1) a (4,3)
 * - SALIR                → El cliente solicita salir
 */
public class Protocolo {
    
    // ============================================================
    // COMANDOS
    // ============================================================
    
    // Comandos que el servidor envia a los clientes
    public static final String INICIO = "INICIO";       // Asignar color al jugador
    public static final String TURNO = "TURNO";         // Indicar el turno actual
    public static final String TABLERO = "TABLERO";     // Enviar estado del tablero
    public static final String VICTORIA = "VICTORIA";   // Anunciar al ganador
    public static final String ERROR = "ERROR";         // Enviar mensaje de error
    
    // Comandos que el cliente envia al servidor
    public static final String MOVER = "MOVER";         // Enviar un movimiento
    public static final String SALIR = "SALIR";         // Solicitar salir
    
    /**
     * Constructor privado para evitar instanciacion.
     * Todos los metodos son estaticos, no se necesita crear objetos.
     */
    private Protocolo() {
        // No se puede instanciar
    }
    
    // ============================================================
    // CONSTRUCCION DE MENSAJES
    // ============================================================
    
    /**
     * Construye el mensaje de inicio para un cliente.
     * 
     * @param color "BLANCO" o "NEGRO"
     * @return Mensaje formateado: "INICIO BLANCO"
     */
    public static String construirInicio(String color) {
        return INICIO + " " + color;
    }
    
    /**
     * Construye el mensaje de turno.
     * 
     * @param color "BLANCO" o "NEGRO"
     * @return Mensaje formateado: "TURNO BLANCO"
     */
    public static String construirTurno(String color) {
        return TURNO + " " + color;
    }
    
    /**
     * Construye el mensaje de victoria.
     * 
     * @param color "BLANCO" o "NEGRO"
     * @return Mensaje formateado: "VICTORIA BLANCO"
     */
    public static String construirVictoria(String color) {
        return VICTORIA + " " + color;
    }
    
    /**
     * Construye el mensaje de error.
     * 
     * @param mensaje Descripcion del error
     * @return Mensaje formateado: "ERROR Movimiento invalido"
     */
    public static String construirError(String mensaje) {
        return ERROR + " " + mensaje;
    }
    
    /**
     * Construye el mensaje de movimiento que el cliente envia al servidor.
     * 
     * @param origenX Fila de origen (0-7)
     * @param origenY Columna de origen (0-7)
     * @param destinoX Fila de destino (0-7)
     * @param destinoY Columna de destino (0-7)
     * @return Mensaje formateado: "MOVER 2,1 4,3"
     */
    public static String construirMovimiento(int origenX, int origenY, 
                                             int destinoX, int destinoY) {
        return MOVER + " " + origenX + "," + origenY + " " + destinoX + "," + destinoY;
    }
    
    // ============================================================
    // SERIALIZACION DEL TABLERO
    // ============================================================
    
    /**
     * Convierte el tablero en un string para enviar por red.
     * 
     * CODIFICACION:
     * - B = Peon BLANCO (mayuscula)
     * - b = DAMA_BLANCA (minuscula)
     * - N = Peon NEGRO (mayuscula)
     * - n = DAMA_NEGRA (minuscula)
     * - V = VACIA
     * 
     * Esta codificacion permite distinguir entre peones y damas
     * en la comunicacion cliente-servidor.
     * 
     * @param tablero El tablero a serializar
     * @return String con 64 caracteres separados por comas
     */
    public static String serializarTablero(Tablero tablero) {
        StringBuilder sb = new StringBuilder();
        
        // Recorrer todas las casillas del tablero (8x8)
        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                Ficha f = tablero.obtenerFicha(fila, col);
                
                // Asignar el caracter segun el tipo de ficha
                if (f == Ficha.BLANCA) {
                    sb.append("B");      // Peon blanco (mayuscula)
                } else if (f == Ficha.DAMA_BLANCA) {
                    sb.append("b");      // Dama blanca (minuscula)
                } else if (f == Ficha.NEGRA) {
                    sb.append("N");      // Peon negro (mayuscula)
                } else if (f == Ficha.DAMA_NEGRA) {
                    sb.append("n");      // Dama negra (minuscula)
                } else {
                    sb.append("V");      // Casilla vacia
                }
                
                // Agregar separador de coma, excepto al final
                if (!(fila == 7 && col == 7)) {
                    sb.append(",");
                }
            }
        }
        return sb.toString();
    }
    
    /**
     * Reconstruye un tablero a partir de un string serializado.
     * 
     * @param data String serializado: "B,N,V,b,n,V, ..."
     * @param tablero El tablero donde se colocaran las fichas
     */
    public static void deserializarTablero(String data, Tablero tablero) {
        // Dividir el string por comas
        String[] fichas = data.split(",");
        int index = 0;
        
        // Recorrer todas las casillas del tablero (8x8)
        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                if (index < fichas.length) {
                    String f = fichas[index];
                    
                    // Asignar la ficha segun el caracter
                    if (f.equals("B")) {
                        tablero.colocarFicha(fila, col, Ficha.BLANCA);
                    } else if (f.equals("b")) {
                        tablero.colocarFicha(fila, col, Ficha.DAMA_BLANCA);
                    } else if (f.equals("N")) {
                        tablero.colocarFicha(fila, col, Ficha.NEGRA);
                    } else if (f.equals("n")) {
                        tablero.colocarFicha(fila, col, Ficha.DAMA_NEGRA);
                    } else {
                        tablero.colocarFicha(fila, col, Ficha.VACIA);
                    }
                    index++;
                }
            }
        }
    }
    
    // ============================================================
    // PARSEO DE MENSAJES
    // ============================================================
    
    /**
     * Parsea un mensaje de movimiento enviado por el cliente.
     * 
     * @param mensaje Mensaje formateado: "MOVER 2,1 4,3"
     * @return Array de 4 enteros: [origenX, origenY, destinoX, destinoY]
     *         o null si el mensaje no es valido
     */
    public static int[] parsearMovimiento(String mensaje) {
        // Verificar que comience con MOVER
        if (mensaje == null || !mensaje.startsWith(MOVER)) {
            return null;
        }
        
        try {
            // Eliminar el comando y dividir los parametros
            String datos = mensaje.substring(MOVER.length()).trim();
            String[] partes = datos.split(" ");
            
            // Debe tener dos partes: origen y destino
            if (partes.length != 2) {
                return null;
            }
            
            // Parsear origen (2,1)
            String[] origen = partes[0].split(",");
            String[] destino = partes[1].split(",");
            
            // Cada parte debe tener dos coordenadas
            if (origen.length != 2 || destino.length != 2) {
                return null;
            }
            
            // Convertir a enteros
            int origenX = Integer.parseInt(origen[0].trim());
            int origenY = Integer.parseInt(origen[1].trim());
            int destinoX = Integer.parseInt(destino[0].trim());
            int destinoY = Integer.parseInt(destino[1].trim());
            
            // Validar que las coordenadas esten dentro del tablero (0-7)
            if (origenX < 0 || origenX > 7 || origenY < 0 || origenY > 7 ||
                destinoX < 0 || destinoX > 7 || destinoY < 0 || destinoY > 7) {
                return null;
            }
            
            return new int[]{origenX, origenY, destinoX, destinoY};
            
        } catch (NumberFormatException e) {
            // Error al convertir a numero
            return null;
        }
    }
    
    /**
     * Parsea un mensaje de turno.
     * 
     * @param mensaje Mensaje formateado: "TURNO BLANCO"
     * @return "BLANCO" o "NEGRO", o null si no es valido
     */
    public static String parsearTurno(String mensaje) {
        if (mensaje == null || !mensaje.startsWith(TURNO)) {
            return null;
        }
        String[] partes = mensaje.split(" ");
        if (partes.length < 2) {
            return null;
        }
        String color = partes[1];
        // Validar que sea un color valido
        if (!color.equals("BLANCO") && !color.equals("NEGRO")) {
            return null;
        }
        return color;
    }
    
    /**
     * Parsea un mensaje de victoria.
     * 
     * @param mensaje Mensaje formateado: "VICTORIA BLANCO"
     * @return "BLANCO" o "NEGRO", o null si no es valido
     */
    public static String parsearVictoria(String mensaje) {
        if (mensaje == null || !mensaje.startsWith(VICTORIA)) {
            return null;
        }
        String[] partes = mensaje.split(" ");
        if (partes.length < 2) {
            return null;
        }
        String color = partes[1];
        if (!color.equals("BLANCO") && !color.equals("NEGRO")) {
            return null;
        }
        return color;
    }
    
    /**
     * Parsea un mensaje de error.
     * 
     * @param mensaje Mensaje formateado: "ERROR Movimiento invalido"
     * @return El mensaje de error, o null si no es valido
     */
    public static String parsearError(String mensaje) {
        if (mensaje == null || !mensaje.startsWith(ERROR)) {
            return null;
        }
        String error = mensaje.substring(ERROR.length()).trim();
        if (error.isEmpty()) {
            return null;
        }
        return error;
    }
    
    // ============================================================
    // DETECTORES DE COMANDOS
    // ============================================================
    
    /**
     * Verifica si un mensaje es un comando de movimiento.
     * 
     * @param mensaje El mensaje a verificar
     * @return true si es un mensaje de movimiento
     */
    public static boolean esMovimiento(String mensaje) {
        return mensaje != null && mensaje.startsWith(MOVER);
    }
    
    /**
     * Verifica si un mensaje es un comando de salida.
     * 
     * @param mensaje El mensaje a verificar
     * @return true si es un mensaje de salida
     */
    public static boolean esSalir(String mensaje) {
        return mensaje != null && mensaje.startsWith(SALIR);
    }
    
    /**
     * Verifica si un mensaje es un comando de inicio.
     * 
     * @param mensaje El mensaje a verificar
     * @return true si es un mensaje de inicio
     */
    public static boolean esInicio(String mensaje) {
        return mensaje != null && mensaje.startsWith(INICIO);
    }
    
    /**
     * Verifica si un mensaje es un comando de turno.
     * 
     * @param mensaje El mensaje a verificar
     * @return true si es un mensaje de turno
     */
    public static boolean esTurno(String mensaje) {
        return mensaje != null && mensaje.startsWith(TURNO);
    }
    
    /**
     * Verifica si un mensaje es un comando de tablero.
     * 
     * @param mensaje El mensaje a verificar
     * @return true si es un mensaje de tablero
     */
    public static boolean esTablero(String mensaje) {
        return mensaje != null && mensaje.startsWith(TABLERO);
    }
    
    /**
     * Verifica si un mensaje es un comando de victoria.
     * 
     * @param mensaje El mensaje a verificar
     * @return true si es un mensaje de victoria
     */
    public static boolean esVictoria(String mensaje) {
        return mensaje != null && mensaje.startsWith(VICTORIA);
    }
    
    /**
     * Verifica si un mensaje es un comando de error.
     * 
     * @param mensaje El mensaje a verificar
     * @return true si es un mensaje de error
     */
    public static boolean esError(String mensaje) {
        return mensaje != null && mensaje.startsWith(ERROR);
    }
}