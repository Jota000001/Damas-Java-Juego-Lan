package red;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import modelo.Tablero;

/**
 * Cliente del juego de damas.
 * 
 * Responsabilidades:
 * - Conectarse al servidor
 * - Enviar movimientos del jugador
 * - Recibir actualizaciones del servidor
 * - Notificar a la GUI mediante callbacks
 * 
 * Esta clase funciona tanto en modo consola como con interfaz grafica.
 */
public class Cliente {
    
    // ============================================================
    // ATRIBUTOS
    // ============================================================
    
    private Socket socket;                  // Conexion con el servidor
    private PrintWriter out;                // Canal de salida (envio de mensajes)
    private BufferedReader in;              // Canal de entrada (recepcion de mensajes)
    
    private String color;                   // Color del jugador ("BLANCO" o "NEGRO")
    private Tablero tablero;                // Estado actual del tablero
    private boolean miTurno;                // true si es el turno del jugador
    private boolean partidaActiva;          // true si la partida esta activa
    
    private IGUICallback callback;          // Referencia a la GUI para notificaciones
    
    // ============================================================
    // INTERFACE PARA LA GUI
    // ============================================================
    
    /**
     * Interfaz que la GUI debe implementar para recibir actualizaciones.
     * El Cliente llama a estos metodos cuando recibe mensajes del servidor.
     */
    public interface IGUICallback {
        /**
         * Se llama cuando el servidor envia un nuevo estado del tablero.
         * 
         * @param tablero El tablero actualizado
         */
        void actualizarTablero(Tablero tablero);
        
        /**
         * Se llama cuando el servidor indica el turno actual.
         * 
         * @param color "BLANCO" o "NEGRO"
         */
        void indicarTurno(String color);
        
        /**
         * Se llama cuando hay un ganador.
         * 
         * @param color "BLANCO" o "NEGRO"
         */
        void mostrarVictoria(String color);
        
        /**
         * Se llama cuando ocurre un error.
         * 
         * @param mensaje Descripcion del error
         */
        void mostrarError(String mensaje);
        
        /**
         * Se llama para mostrar un mensaje informativo.
         * 
         * @param mensaje El mensaje a mostrar
         */
        void mostrarMensaje(String mensaje);
        
        /**
         * Se llama cuando se recibe el color asignado al jugador.
         * 
         * @param color "BLANCO" o "NEGRO"
         */
        void setMiColor(String color);
    }
    
    // ============================================================
    // CONSTRUCTORES
    // ============================================================
    
    /**
     * Constructor para uso en consola (sin GUI).
     * 
     * @param host Direccion del servidor (ej: "localhost")
     * @param puerto Puerto del servidor (ej: 5000)
     */
    public Cliente(String host, int puerto) {
        this(host, puerto, null);
    }
    
    /**
     * Constructor principal con callback para GUI.
     * 
     * @param host Direccion del servidor (ej: "localhost")
     * @param puerto Puerto del servidor (ej: 5000)
     * @param callback La GUI que implementa IGUICallback (puede ser null)
     */
    public Cliente(String host, int puerto, IGUICallback callback) {
        this.callback = callback;
        this.tablero = new Tablero();
        this.partidaActiva = true;
        this.miTurno = false;
        this.color = null;
        
        conectar(host, puerto);
    }
    
    // ============================================================
    // CONEXION
    // ============================================================
    
    /**
     * Conecta al servidor y inicia los hilos de comunicacion.
     * 
     * @param host Direccion del servidor
     * @param puerto Puerto del servidor
     */
    private void conectar(String host, int puerto) {
        try {
            socket = new Socket(host, puerto);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            System.out.println("Conectado al servidor " + host + ":" + puerto);
            mostrarMensaje("Conectado al servidor");
            
            // Iniciar hilo para escuchar mensajes del servidor
            new Thread(this::escucharServidor).start();
            
        } catch (Exception e) {
            String error = "Error al conectar: " + e.getMessage();
            System.err.println(error);
            mostrarError(error);
            partidaActiva = false;
        }
    }
    
    // ============================================================
    // RECEPCION DE MENSAJES
    // ============================================================
    
    /**
     * Hilo que escucha los mensajes del servidor.
     * Este metodo se ejecuta en un hilo separado.
     */
    private void escucharServidor() {
        try {
            String linea;
            while (partidaActiva && (linea = in.readLine()) != null) {
                System.out.println("CLIENTE RECIBIO: " + linea);
                procesarMensaje(linea);
            }
        } catch (IOException e) {
            if (partidaActiva) {
                System.err.println("Conexion perdida: " + e.getMessage());
                mostrarError("Conexion perdida con el servidor");
            }
        } finally {
            partidaActiva = false;
            cerrarConexion();
        }
    }
    
    /**
     * Procesa un mensaje recibido del servidor.
     * 
     * @param mensaje El mensaje completo (ej: "TURNO BLANCO")
     */
    private void procesarMensaje(String mensaje) {
        // ============================================================
        // MENSAJE: INICIO
        // ============================================================
        if (mensaje.startsWith(Protocolo.INICIO)) {
            String[] partes = mensaje.split(" ");
            if (partes.length >= 2) {
                color = partes[1];
                System.out.println("Eres " + color);
                mostrarMensaje("Eres " + color);
                
                if (callback != null) {
                    callback.setMiColor(color);
                }
            }
            
        // ============================================================
        // MENSAJE: TURNO
        // ============================================================
        } else if (mensaje.startsWith(Protocolo.TURNO)) {
            String turno = Protocolo.parsearTurno(mensaje);
            if (turno != null) {
                System.out.println("TURNO RECIBIDO: " + turno);
                System.out.println("   Mi color: " + color);
                System.out.println("   miTurno ANTES: " + miTurno);
                
                miTurno = turno.equals(color);
                
                System.out.println("   miTurno DESPUES: " + miTurno);
                System.out.println("   " + (miTurno ? "ES MI TURNO" : "NO ES MI TURNO"));
                
                if (callback != null) {
                    System.out.println("   Llamando a callback.indicarTurno(" + turno + ")");
                    callback.indicarTurno(turno);
                }
                
                if (miTurno) {
                    mostrarMensaje("Es tu turno. Selecciona una ficha.");
                } else {
                    mostrarMensaje("Turno del oponente. Esperando...");
                }
            }
            
        // ============================================================
        // MENSAJE: TABLERO
        // ============================================================
        } else if (mensaje.startsWith(Protocolo.TABLERO)) {
            String data = mensaje.substring(Protocolo.TABLERO.length()).trim();
            Protocolo.deserializarTablero(data, tablero);
            
            System.out.println("Tablero actualizado");
            
            if (callback != null) {
                callback.actualizarTablero(tablero);
            }
            
        // ============================================================
        // MENSAJE: VICTORIA
        // ============================================================
        } else if (mensaje.startsWith(Protocolo.VICTORIA)) {
            String ganador = Protocolo.parsearVictoria(mensaje);
            if (ganador != null) {
                String msg = "Jugador " + ganador + " se ha llevado la victoria";
                System.out.println(msg);
                mostrarMensaje(msg);
                
                if (callback != null) {
                    callback.mostrarVictoria(ganador);
                }
                
                partidaActiva = false;
            }
            
        // ============================================================
        // MENSAJE: ERROR
        // ============================================================
        } else if (mensaje.startsWith(Protocolo.ERROR)) {
            String error = mensaje.substring(Protocolo.ERROR.length()).trim();
            System.err.println("Error: " + error);
            mostrarError(error);
            
            if (callback != null) {
                callback.mostrarError(error);
            }
            
            System.out.println("   Esperando TURNO del servidor...");
            
        // ============================================================
        // MENSAJE: DESCONOCIDO
        // ============================================================
        } else {
            System.out.println("Mensaje desconocido: " + mensaje);
            mostrarMensaje("Mensaje: " + mensaje);
        }
    }
    
    // ============================================================
    // ENVIO DE MENSAJES
    // ============================================================
    
    /**
     * Envia un movimiento al servidor.
     * 
     * @param origenX Fila de origen (0-7)
     * @param origenY Columna de origen (0-7)
     * @param destinoX Fila de destino (0-7)
     * @param destinoY Columna de destino (0-7)
     * @return true si se envio correctamente, false en caso contrario
     */
    public boolean enviarMovimiento(int origenX, int origenY, 
                                   int destinoX, int destinoY) {
        System.out.println("----------------------------------------");
        System.out.println("ENVIANDO MOVIMIENTO:");
        System.out.println("  Mi color: " + color);
        System.out.println("  miTurno: " + miTurno);
        System.out.println("  Movimiento: (" + origenX + "," + origenY + ") -> (" + destinoX + "," + destinoY + ")");
        System.out.println("  Partida activa: " + partidaActiva);
        
        // Verificar que la partida este activa
        if (!partidaActiva) {
            System.out.println("  Partida no activa");
            mostrarError("La partida ya termino");
            return false;
        }
        
        // Verificar que sea mi turno
        if (!miTurno) {
            System.out.println("  No es tu turno");
            mostrarError("No es tu turno");
            return false;
        }
        
        // Construir y enviar el mensaje
        String mensaje = Protocolo.construirMovimiento(origenX, origenY, destinoX, destinoY);
        out.println(mensaje);
        System.out.println("  Movimiento enviado: " + mensaje);
        System.out.println("----------------------------------------");
        
        mostrarMensaje("Movimiento enviado al servidor...");
        
        return true;
    }
    
    // ============================================================
    // GESTION DE CONEXION
    // ============================================================
    
    /**
     * Cierra la conexion con el servidor.
     */
    public void cerrarConexion() {
        partidaActiva = false;
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
            System.out.println("Conexion cerrada");
            mostrarMensaje("Conexion cerrada");
        } catch (IOException e) {
            // Ignorar errores al cerrar
        }
    }
    
    // ============================================================
    // METODOS DE CONSULTA
    // ============================================================
    
    /**
     * Verifica si la partida sigue activa.
     * 
     * @return true si la partida esta activa, false en caso contrario
     */
    public boolean isPartidaActiva() {
        return partidaActiva;
    }
    
    /**
     * Obtiene el color del jugador ("BLANCO" o "NEGRO").
     * 
     * @return Color del jugador
     */
    public String getColor() {
        return color;
    }
    
    /**
     * Verifica si es el turno del jugador.
     * 
     * @return true si es el turno del jugador, false en caso contrario
     */
    public boolean isMiTurno() {
        return miTurno;
    }
    
    /**
     * Obtiene el tablero actual.
     * 
     * @return El tablero actual
     */
    public Tablero getTablero() {
        return tablero;
    }
    
    // ============================================================
    // METODOS DE UTILIDAD PARA MENSAJES
    // ============================================================
    
    /**
     * Muestra un mensaje en consola y en la GUI (si existe).
     * 
     * @param mensaje Mensaje a mostrar
     */
    private void mostrarMensaje(String mensaje) {
        System.out.println("[INFO] " + mensaje);
        if (callback != null) {
            callback.mostrarMensaje(mensaje);
        }
    }
    
    /**
     * Muestra un error en consola y en la GUI (si existe).
     * 
     * @param mensaje Mensaje de error
     */
    private void mostrarError(String mensaje) {
        System.err.println("[ERROR] " + mensaje);
        if (callback != null) {
            callback.mostrarError(mensaje);
        }
    }
    
    // ============================================================
    // MODO CONSOLA (main para pruebas)
    // ============================================================
    
    /**
     * Metodo principal para probar el cliente en consola.
     * 
     * Modo de uso:
     *   java red.Cliente [host] [puerto]
     * 
     * Ejemplos:
     *   java red.Cliente
     *   java red.Cliente localhost 5000
     *   java red.Cliente 192.168.1.10
     * 
     * @param args Argumentos de linea de comandos
     */
    public static void main(String[] args) {
        System.out.println("=== CLIENTE DE DAMAS (MODO CONSOLA) ===\n");
        
        // Configurar conexion
        String host = "localhost";
        int puerto = 5000;
        
        // Leer argumentos de linea de comandos
        if (args.length > 0) {
            host = args[0];
        }
        if (args.length > 1) {
            try {
                puerto = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println("Puerto invalido, usando 5000");
            }
        }
        
        // Crear cliente (sin GUI)
        Cliente cliente = new Cliente(host, puerto);
        
        // Si no hay conexion, salir
        if (!cliente.isPartidaActiva()) {
            System.out.println("No se pudo conectar al servidor");
            return;
        }
        
        System.out.println("Conectado al servidor. Esperando inicio de partida...");
        System.out.println("\nComandos disponibles:");
        System.out.println("  mover X1,Y1 X2,Y2  - Ejemplo: mover 2,1 3,2");
        System.out.println("  salir              - Terminar partida");
        System.out.println();
        
        // Bucle principal para leer comandos del usuario
        try (BufferedReader consola = new BufferedReader(new InputStreamReader(System.in))) {
            String linea;
            while (cliente.isPartidaActiva()) {
                System.out.print("> ");
                linea = consola.readLine();
                
                if (linea == null) break;
                linea = linea.trim().toLowerCase();
                
                // Comando: salir
                if (linea.equals("salir") || linea.equals("exit")) {
                    cliente.cerrarConexion();
                    break;
                }
                
                // Comando: mover
                if (linea.startsWith("mover ")) {
                    String datos = linea.substring(6).trim();
                    String[] partes = datos.split(" ");
                    
                    if (partes.length == 2) {
                        String[] origen = partes[0].split(",");
                        String[] destino = partes[1].split(",");
                        
                        if (origen.length == 2 && destino.length == 2) {
                            try {
                                int ox = Integer.parseInt(origen[0].trim());
                                int oy = Integer.parseInt(origen[1].trim());
                                int dx = Integer.parseInt(destino[0].trim());
                                int dy = Integer.parseInt(destino[1].trim());
                                
                                // Validar coordenadas
                                if (ox < 0 || ox > 7 || oy < 0 || oy > 7 ||
                                    dx < 0 || dx > 7 || dy < 0 || dy > 7) {
                                    System.out.println("Error: Las coordenadas deben estar entre 0 y 7");
                                    continue;
                                }
                                
                                cliente.enviarMovimiento(ox, oy, dx, dy);
                            } catch (NumberFormatException e) {
                                System.out.println("Error: Las coordenadas deben ser numeros");
                            }
                        } else {
                            System.out.println("Formato: mover X1,Y1 X2,Y2");
                            System.out.println("Ejemplo: mover 2,1 3,2");
                        }
                    } else {
                        System.out.println("Formato: mover X1,Y1 X2,Y2");
                        System.out.println("Ejemplo: mover 2,1 3,2");
                    }
                } else if (!linea.isEmpty()) {
                    System.out.println("Comando desconocido. Usa: mover, salir");
                }
            }
        } catch (IOException e) {
            System.err.println("Error en la consola: " + e.getMessage());
        }
        
        System.out.println("Cliente finalizado");
    }
}