package red;

import java.io.*;
import java.net.*;
import java.util.*;
import modelo.Juego;
import modelo.Tablero;

/**
 * Servidor del juego de damas en red.
 * 
 * Responsabilidades:
 * - Esperar a que 2 jugadores se conecten
 * - Asignar colores (BLANCO al primero, NEGRO al segundo)
 * - Mantener el estado del juego usando la clase Juego
 * - Procesar movimientos enviados por los clientes
 * - Notificar a ambos clientes sobre cambios en el tablero
 * - Detectar y anunciar al ganador
 * 
 * Flujo de trabajo:
 * 1. Iniciar servidor en un puerto (ej: 5000)
 * 2. Esperar 2 conexiones de clientes
 * 3. Asignar colores y enviar mensaje de inicio
 * 4. Enviar el estado inicial del tablero
 * 5. Crear un hilo por cada cliente para escuchar sus mensajes
 * 6. Procesar movimientos validos e invalidar los incorrectos
 * 7. Notificar a ambos clientes sobre cambios
 * 8. Detectar victoria y cerrar la partida
 */
public class Servidor {
    
    // ============================================================
    // ATRIBUTOS
    // ============================================================
    
    private ServerSocket serverSocket;           // Socket del servidor para aceptar conexiones
    private Juego juego;                         // Instancia del juego (logica y estado)
    private List<PrintWriter> salidas;           // Canales para enviar mensajes a los clientes
    private List<BufferedReader> entradas;       // Canales para leer mensajes de los clientes
    private List<String> colores;                // Colores asignados a cada cliente (BLANCO/NEGRO)
    private boolean partidaActiva;               // Indica si la partida sigue activa
    private int puerto;                          // Puerto donde escucha el servidor
    
    // ============================================================
    // CONSTRUCTOR
    // ============================================================
    
    /**
     * Constructor del servidor.
     * 
     * @param puerto Puerto donde el servidor escuchara conexiones (ej: 5000)
     */
    public Servidor(int puerto) {
        this.puerto = puerto;
        this.juego = new Juego();                // Crear la logica del juego
        this.salidas = new ArrayList<>();        // Lista para los canales de salida
        this.entradas = new ArrayList<>();       // Lista para los canales de entrada
        this.colores = new ArrayList<>();        // Lista para los colores de los jugadores
        this.partidaActiva = true;               // La partida comienza activa
    }
    
    // ============================================================
    // INICIO DEL SERVIDOR
    // ============================================================
    
    /**
     * Inicia el servidor y espera conexiones de jugadores.
     * Este es el metodo principal que ejecuta toda la logica del servidor.
     */
    public void iniciar() {
        try {
            // Crear el socket del servidor en el puerto especificado
            serverSocket = new ServerSocket(puerto);
            
            // Mostrar informacion de inicio
            System.out.println("==========================================");
            System.out.println("   SERVIDOR DE DAMAS EN RED");
            System.out.println("==========================================");
            System.out.println("Servidor iniciado en puerto: " + puerto);
            System.out.println("Esperando 2 jugadores...");
            System.out.println();
            
            // ============================================================
            // ACEPTAR 2 JUGADORES
            // ============================================================
            for (int i = 0; i < 2; i++) {
                // Esperar a que un cliente se conecte (bloqueante)
                Socket socket = serverSocket.accept();
                
                // Asignar color segun el orden de conexion
                // El primero es BLANCO, el segundo es NEGRO
                String color = (i == 0) ? "BLANCO" : "NEGRO";
                
                System.out.println("Jugador " + (i+1) + " conectado desde: " + 
                                  socket.getInetAddress().getHostAddress());
                System.out.println("Asignado color: " + color);
                
                // Crear canales de comunicacion con el cliente
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                
                // Guardar los canales y el color del cliente
                salidas.add(out);
                entradas.add(in);
                colores.add(color);
                
                // Enviar el color asignado al cliente
                out.println(Protocolo.INICIO + " " + color);
            }
            
            System.out.println();
            System.out.println("Ambos jugadores conectados. La partida comienza!");
            System.out.println("==========================================");
            System.out.println();
            
            // ============================================================
            // ENVIAR ESTADO INICIAL
            // ============================================================
            // Obtener el tablero inicial y enviarlo a ambos jugadores
            Tablero tableroInicial = juego.getTablero();
            enviarATodos(Protocolo.TABLERO + " " + Protocolo.serializarTablero(tableroInicial));
            
            // Enviar el turno inicial (siempre comienzan las BLANCAS)
            enviarATodos(Protocolo.TURNO + " " + juego.getTurno());
            
            // ============================================================
            // CREAR HILOS PARA ESCUCHAR A CADA CLIENTE
            // ============================================================
            // Cada cliente tiene su propio hilo para escuchar sus mensajes
            for (int i = 0; i < 2; i++) {
                final int indice = i;
                new Thread(() -> escucharCliente(indice)).start();
            }
            
            // ============================================================
            // BUCLE PRINCIPAL - MONITOREO DE LA PARTIDA
            // ============================================================
            while (partidaActiva) {
                // Verificar si la partida termino (hay ganador)
                if (juego.isPartidaTerminada()) {
                    String ganador = juego.getGanador();
                    if (ganador != null) {
                        System.out.println("Jugador " + ganador + " se ha llevado la victoria");
                        enviarATodos(Protocolo.VICTORIA + " " + ganador);
                    }
                    partidaActiva = false;
                    break;
                }
                
                // Verificar si todos los clientes siguen conectados
                boolean todosActivos = true;
                for (int i = 0; i < salidas.size(); i++) {
                    if (salidas.get(i) == null) {
                        todosActivos = false;
                        break;
                    }
                }
                
                // Si un cliente se desconecto, terminar la partida
                if (!todosActivos) {
                    System.out.println("Un jugador se ha desconectado. Terminando partida...");
                    partidaActiva = false;
                    break;
                }
                
                // Pequeña pausa para no saturar el CPU
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
            }
            
            System.out.println("Partida finalizada. Cerrando servidor...");
            cerrarServidor();
            
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ============================================================
    // ESCUCHAR A UN CLIENTE
    // ============================================================
    
    /**
     * Escucha los mensajes de un cliente especifico.
     * Este metodo se ejecuta en un hilo separado para cada cliente.
     * 
     * @param indice Indice del cliente en las listas (0 o 1)
     */
    private void escucharCliente(int indice) {
        try {
            BufferedReader in = entradas.get(indice);
            String linea;
            
            // Bucle mientras la partida este activa y el cliente envie mensajes
            while (partidaActiva && (linea = in.readLine()) != null) {
                System.out.println("Recibido de " + colores.get(indice) + ": " + linea);
                
                // ============================================================
                // PROCESAR MENSAJE DE MOVIMIENTO
                // ============================================================
                if (linea.startsWith(Protocolo.MOVER)) {
                    // Extraer las coordenadas del mensaje
                    int[] coords = Protocolo.parsearMovimiento(linea);
                    
                    if (coords != null) {
                        // Procesar el movimiento
                        procesarMovimiento(indice, coords[0], coords[1], coords[2], coords[3]);
                    } else {
                        // El formato del mensaje es invalido
                        enviarError(indice, "Formato de movimiento invalido");
                    }
                    
                // ============================================================
                // PROCESAR MENSAJE DE SALIDA
                // ============================================================
                } else if (linea.startsWith(Protocolo.SALIR)) {
                    System.out.println("Cliente " + colores.get(indice) + " ha solicitado salir");
                    break;
                    
                // ============================================================
                // PROCESAR MENSAJE DESCONOCIDO
                // ============================================================
                } else {
                    enviarError(indice, "Comando desconocido: " + linea);
                }
            }
            
        } catch (IOException e) {
            System.out.println("Cliente " + colores.get(indice) + " desconectado");
        } finally {
            // Marcar al cliente como desconectado
            if (indice < salidas.size()) {
                salidas.set(indice, null);
            }
        }
    }
    
    // ============================================================
    // PROCESAR MOVIMIENTO
    // ============================================================
    
    /**
     * Procesa un movimiento enviado por un cliente.
     * Este metodo valida el movimiento y actualiza el estado del juego.
     * 
     * @param indice Indice del cliente que envio el movimiento
     * @param ox Fila de origen
     * @param oy Columna de origen
     * @param dx Fila de destino
     * @param dy Columna de destino
     */
    private synchronized void procesarMovimiento(int indice, int ox, int oy, int dx, int dy) {
        System.out.println("----------------------------------------");
        System.out.println("PROCESANDO MOVIMIENTO:");
        System.out.println("  Jugador: " + colores.get(indice));
        System.out.println("  Movimiento: (" + ox + "," + oy + ") -> (" + dx + "," + dy + ")");
        System.out.println("  Turno actual en servidor: " + juego.getTurno());
        
        // ============================================================
        // VALIDAR QUE LA PARTIDA ESTE ACTIVA
        // ============================================================
        if (!partidaActiva || juego.isPartidaTerminada()) {
            System.out.println("  Partida no activa o terminada");
            enviarError(indice, "La partida ya termino");
            return;
        }
        
        // ============================================================
        // VALIDAR QUE SEA EL TURNO DEL JUGADOR
        // ============================================================
        boolean esTurnoBlanco = juego.isTurnoBlanco();
        boolean jugadorEsBlanco = colores.get(indice).equals("BLANCO");
        
        if ((esTurnoBlanco && !jugadorEsBlanco) || (!esTurnoBlanco && jugadorEsBlanco)) {
            System.out.println("  No es tu turno. Turno actual: " + juego.getTurno());
            enviarError(indice, "No es tu turno");
            
            // Recordar al cliente cual es el turno actual
            enviarACliente(indice, Protocolo.TURNO + " " + juego.getTurno());
            return;
        }
        
        // ============================================================
        // INTENTAR EL MOVIMIENTO EN EL JUEGO
        // ============================================================
        boolean exito = juego.intentarMovimiento(ox, oy, dx, dy);
        
        if (exito) {
            // ============================================================
            // MOVIMIENTO VALIDO
            // ============================================================
            System.out.println("  Movimiento VALIDO");
            System.out.println("  Nuevo turno: " + juego.getTurno());
            
            // ============================================================
            // OBTENER EL TABLERO ACTUALIZADO (INCLUYE CORONACION)
            // ============================================================
            Tablero tableroActual = juego.getTablero();
            String tableroMsg = Protocolo.TABLERO + " " + Protocolo.serializarTablero(tableroActual);
            
            // Enviar el tablero actualizado a AMBOS jugadores
            enviarATodos(tableroMsg);
            System.out.println("  Tablero enviado a ambos clientes");
            
            // Verificar si hay un ganador
            if (juego.isPartidaTerminada() && juego.getGanador() != null) {
                String ganador = juego.getGanador();
                System.out.println("  Ganador: " + ganador);
                enviarATodos(Protocolo.VICTORIA + " " + ganador);
                partidaActiva = false;
            } else {
                // Enviar el nuevo turno a AMBOS jugadores
                enviarATodos(Protocolo.TURNO + " " + juego.getTurno());
            }
            
        } else {
            // ============================================================
            // MOVIMIENTO INVALIDO
            // ============================================================
            System.out.println("  Movimiento INVALIDO");
            
            // 1. Enviar mensaje de error al jugador que intento mover
            enviarError(indice, "Movimiento invalido. Intenta de nuevo.");
            
            // 2. Enviar el tablero actual para sincronizar (por si acaso)
            Tablero tableroActual = juego.getTablero();
            String tableroMsg = Protocolo.TABLERO + " " + Protocolo.serializarTablero(tableroActual);
            enviarACliente(indice, tableroMsg);
            
            // 3. Enviar el turno actual (el jugador sigue teniendo el turno)
            String turnoMsg = Protocolo.TURNO + " " + juego.getTurno();
            enviarACliente(indice, turnoMsg);
            System.out.println("  Enviado TURNO " + juego.getTurno() + " al cliente " + colores.get(indice));
            
            // 4. Notificar al otro jugador que el oponente cometio un error
            for (int i = 0; i < colores.size(); i++) {
                if (i != indice && salidas.get(i) != null) {
                    enviarACliente(i, "El oponente cometio un error. Esperando...");
                }
            }
        }
        
        System.out.println("----------------------------------------");
    }
    
    // ============================================================
    // METODOS DE ENVIO
    // ============================================================
    
    /**
     * Envia un mensaje a TODOS los clientes conectados.
     * 
     * @param mensaje Mensaje a enviar
     */
    private void enviarATodos(String mensaje) {
        System.out.println("Enviando a TODOS: " + mensaje);
        for (int i = 0; i < salidas.size(); i++) {
            if (salidas.get(i) != null) {
                salidas.get(i).println(mensaje);
            }
        }
    }
    
    /**
     * Envia un mensaje a un cliente especifico.
     * 
     * @param indice Indice del cliente
     * @param mensaje Mensaje a enviar
     */
    private void enviarACliente(int indice, String mensaje) {
        if (indice < salidas.size() && salidas.get(indice) != null) {
            System.out.println("Enviando a " + colores.get(indice) + ": " + mensaje);
            salidas.get(indice).println(mensaje);
        }
    }
    
    /**
     * Envia un mensaje de error a un cliente.
     * 
     * @param indice Indice del cliente
     * @param mensaje Mensaje de error
     */
    private void enviarError(int indice, String mensaje) {
        enviarACliente(indice, Protocolo.ERROR + " " + mensaje);
    }
    
    // ============================================================
    // CIERRE DEL SERVIDOR
    // ============================================================
    
    /**
     * Cierra el servidor y todas las conexiones con los clientes.
     */
    private void cerrarServidor() {
        partidaActiva = false;
        
        // Cerrar todas las conexiones de los clientes
        for (int i = 0; i < salidas.size(); i++) {
            try {
                if (salidas.get(i) != null) {
                    salidas.get(i).close();
                }
                if (entradas.get(i) != null) {
                    entradas.get(i).close();
                }
            } catch (IOException e) {
                // Ignorar errores al cerrar (ya estamos terminando)
            }
        }
        
        // Cerrar el socket del servidor
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            System.out.println("Servidor cerrado correctamente");
        } catch (IOException e) {
            System.err.println("Error al cerrar el servidor: " + e.getMessage());
        }
    }
    
    // ============================================================
    // METODO PRINCIPAL (PUNTO DE ENTRADA)
    // ============================================================
    
    /**
     * Metodo principal para iniciar el servidor.
     * 
     * Modo de uso:
     *   java red.Servidor [puerto]
     * 
     * Ejemplos:
     *   java red.Servidor           (puerto por defecto: 5000)
     *   java red.Servidor 5000
     *   java red.Servidor 8080
     * 
     * @param args Argumentos de linea de comandos
     */
    public static void main(String[] args) {
        int puerto = 5000; // Puerto por defecto
        
        // Leer el puerto de los argumentos si se proporciona
        if (args.length > 0) {
            try {
                puerto = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Puerto invalido, usando 5000");
            }
        }
        
        // Crear e iniciar el servidor
        Servidor servidor = new Servidor(puerto);
        servidor.iniciar();
    }
}