package presentacion;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.net.InetAddress;
import java.util.List;
import javax.swing.*;
import modelo.Ficha;
import modelo.ReglasDamas;
import modelo.Tablero;
import red.Cliente;

/**
 * Interfaz grafica del juego de damas.
 * 
 * Responsabilidades:
 * - Mostrar el tablero de juego
 * - Manejar la seleccion de fichas mediante clics
 * - Enviar movimientos al servidor a traves del Cliente
 * - Actualizar la interfaz cuando el servidor notifica cambios
 * - Mostrar mensajes de turno, errores y victoria
 * 
 * Implementa IGUICallback para recibir actualizaciones del Cliente.
 */
public class InterfazGraficaSwing extends JFrame implements Cliente.IGUICallback {

    // ============================================================
    // ATRIBUTOS
    // ============================================================
    
    private Tablero tablero;                // Modelo del tablero
    private Cliente cliente;                // Conexion con el servidor
    private String miColor;                 // "BLANCO" o "NEGRO"
    private boolean miTurno;                // true si es mi turno
    private boolean partidaActiva;          // true si la partida esta en curso
    
    private int filaSeleccionada = -1;      // Fila de la ficha seleccionada (-1 = ninguna)
    private int colSeleccionada = -1;       // Columna de la ficha seleccionada (-1 = ninguna)
    
    // Colores del tablero y efectos visuales
    private static final Color COLOR_CLARO = new Color(240, 217, 181);
    private static final Color COLOR_OSCURO = new Color(181, 136, 99);
    private static final Color COLOR_SELECCION = new Color(41, 128, 185, 150);
    private static final Color COLOR_CAPTURA = new Color(231, 76, 60, 100);
    private static final Color COLOR_MOVIMIENTO = new Color(46, 204, 113, 100);
    private static final Color COLOR_CAPTURA_DISPONIBLE = new Color(255, 215, 0, 200);
    
    // Componentes de la interfaz
    private JPanel tableroPanel;
    private CasillaVisual[][] casillas;
    private JLabel lblEstado;
    private JLabel lblTurno;
    private JLabel lblColorJugador;

    // ============================================================
    // CONSTRUCTOR
    // ============================================================
    
    /**
     * Constructor: crea la ventana principal y muestra el menu de inicio.
     */
    public InterfazGraficaSwing() {
        super("Damas - Interfaz Grafica");
        
        this.tablero = new Tablero();
        this.tablero.inicializar();
        this.miColor = null;
        this.miTurno = false;
        this.partidaActiva = false;
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 850);
        setLocationRelativeTo(null);
        
        mostrarMenuInicio();
    }

    // ============================================================
    // METODOS DE CONSTRUCCION DE BOTONES
    // ============================================================
    
    /**
     * Crea un boton con estilo para el menu principal.
     * 
     * @param texto Texto del boton
     * @param fondo Color de fondo del boton
     * @return JButton configurado
     */
    private JButton crearBotonMenu(String texto, Color fondo) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(getBackground().darker());
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(fondo);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(350, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(fondo.brighter());
                btn.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(fondo);
                btn.repaint();
            }
        });
        
        return btn;
    }
    
    /**
     * Crea un boton con estilo para los controles del tablero.
     * 
     * @param texto Texto del boton
     * @param fondo Color de fondo del boton
     * @return JButton configurado
     */
    private JButton crearBotonControl(String texto, Color fondo) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(getBackground().darker());
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(fondo);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(fondo.brighter());
                btn.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(fondo);
                btn.repaint();
            }
        });
        
        return btn;
    }

    // ============================================================
    // MENU DE INICIO
    // ============================================================
    
    /**
     * Muestra el menu principal con las opciones del juego.
     */
    private void mostrarMenuInicio() {
        getContentPane().removeAll();
        setSize(450, 500);
        setLocationRelativeTo(null);

        JPanel panelMenu = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(80, 40, 15), 
                                                     0, getHeight(), new Color(40, 20, 5));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel lblTitulo = new JLabel("♛¡DAMAS!♛");
        lblTitulo.setFont(new Font("Serif", Font.BOLD, 38));
        lblTitulo.setForeground(new Color(240, 217, 181));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubTitulo = new JLabel("Juego multijugador en red local", SwingConstants.CENTER);
        lblSubTitulo.setFont(new Font("SansSerif", Font.ITALIC, 13));
        lblSubTitulo.setForeground(Color.LIGHT_GRAY);
        lblSubTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnCrear = crearBotonMenu("Crear Partida (Servidor)", new Color(46, 111, 122));
        JButton btnUnirse = crearBotonMenu("Unirse a Partida (Cliente)", new Color(130, 90, 50));
        JButton btnSalir = crearBotonMenu("Salir", new Color(140, 40, 40));

        btnCrear.addActionListener(e -> mostrarPantallaEspera(true));
        btnUnirse.addActionListener(e -> mostrarPantallaEspera(false));
        btnSalir.addActionListener(e -> System.exit(0));

        panelMenu.add(Box.createVerticalStrut(30));
        panelMenu.add(lblTitulo);
        panelMenu.add(Box.createVerticalStrut(10));
        panelMenu.add(lblSubTitulo);
        panelMenu.add(Box.createVerticalStrut(50));
        panelMenu.add(btnCrear);
        panelMenu.add(Box.createVerticalStrut(15));
        panelMenu.add(btnUnirse);
        panelMenu.add(Box.createVerticalStrut(15));
        panelMenu.add(btnSalir);
        panelMenu.add(Box.createVerticalStrut(30));

        add(panelMenu);
        revalidate();
        repaint();
    }

    // ============================================================
    // PANTALLA DE ESPERA (CONEXION)
    // ============================================================
    
    /**
     * Muestra la pantalla de espera para conexion al servidor.
     * 
     * @param esServidor true si se va a crear un servidor, false si se va a conectar como cliente
     */
    private void mostrarPantallaEspera(boolean esServidor) {
        getContentPane().removeAll();
        setSize(500, 450);
        setLocationRelativeTo(null);

        JPanel panelEspera = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(80, 40, 15), 
                                                     0, getHeight(), new Color(40, 20, 5));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelEspera.setLayout(new BoxLayout(panelEspera, BoxLayout.Y_AXIS));
        panelEspera.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        String titulo = esServidor ? "CREAR PARTIDA" : "UNIRSE A PARTIDA";
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Serif", Font.BOLD, 28));
        lblTitulo.setForeground(new Color(240, 217, 181));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelEspera.add(lblTitulo);
        panelEspera.add(Box.createVerticalStrut(30));

        JTextField txtIP = new JTextField("localhost");
        txtIP.setFont(new Font("Monospaced", Font.BOLD, 16));
        txtIP.setHorizontalAlignment(JTextField.CENTER);
        txtIP.setMaximumSize(new Dimension(250, 35));
        txtIP.setAlignmentX(Component.CENTER_ALIGNMENT);

        if (esServidor) {
            JLabel lblInfo = new JLabel("Iniciando servidor en puerto 5000...");
            lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 14));
            lblInfo.setForeground(Color.LIGHT_GRAY);
            lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblEstado = new JLabel("Esperando contrincante...");
            lblEstado.setFont(new Font("SansSerif", Font.ITALIC, 16));
            lblEstado.setForeground(new Color(255, 215, 0));
            lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

            panelEspera.add(lblInfo);
            panelEspera.add(Box.createVerticalStrut(10));
            panelEspera.add(lblEstado);
            
            try {
                String ip = InetAddress.getLocalHost().getHostAddress();
                JLabel lblIP = new JLabel("Tu IP: " + ip);
                lblIP.setFont(new Font("Monospaced", Font.BOLD, 16));
                lblIP.setForeground(Color.WHITE);
                lblIP.setAlignmentX(Component.CENTER_ALIGNMENT);
                panelEspera.add(Box.createVerticalStrut(20));
                panelEspera.add(lblIP);
            } catch (Exception e) {}
            
        } else {
            JLabel lblPedirIP = new JLabel("Introduce la IP del Servidor:");
            lblPedirIP.setFont(new Font("SansSerif", Font.PLAIN, 14));
            lblPedirIP.setForeground(Color.LIGHT_GRAY);
            lblPedirIP.setAlignmentX(Component.CENTER_ALIGNMENT);

            panelEspera.add(lblPedirIP);
            panelEspera.add(Box.createVerticalStrut(15));
            panelEspera.add(txtIP);
            panelEspera.add(Box.createVerticalStrut(35));
        }

        JButton btnConectar = crearBotonMenu(
            esServidor ? "Iniciar Servidor" : "Conectar", 
            new Color(46, 111, 122)
        );
        
        final JTextField ipField = txtIP;
        
        btnConectar.addActionListener(e -> {
            if (esServidor) {
                iniciarServidorYConectar();
            } else {
                String host = ipField.getText().trim();
                if (host.isEmpty()) host = "localhost";
                conectarAlServidor(host, 5000);
            }
        });
        panelEspera.add(btnConectar);

        panelEspera.add(Box.createVerticalStrut(15));

        JButton btnCancelar = crearBotonMenu("Cancelar", new Color(130, 90, 50));
        btnCancelar.addActionListener(e -> mostrarMenuInicio());
        panelEspera.add(btnCancelar);

        add(panelEspera);
        revalidate();
        repaint();
    }

    // ============================================================
    // CONEXION AL SERVIDOR
    // ============================================================
    
    /**
     * Inicia el servidor en un hilo separado y luego se conecta como cliente.
     */
    private void iniciarServidorYConectar() {
        new Thread(() -> {
            try {
                red.Servidor.main(new String[]{"5000"});
            } catch (Exception e) {
                System.err.println("Error al iniciar servidor: " + e.getMessage());
            }
        }).start();
        
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        
        conectarAlServidor("localhost", 5000);
    }

    /**
     * Conecta al servidor en el host y puerto especificados.
     * 
     * @param host Direccion IP del servidor
     * @param puerto Puerto del servidor
     */
    private void conectarAlServidor(String host, int puerto) {
        try {
            this.cliente = new Cliente(host, puerto, this);
            
            if (cliente.isPartidaActiva()) {
                this.partidaActiva = true;
                System.out.println("Conectado al servidor en " + host + ":" + puerto);
                iniciarTableroVisual();
                mostrarMensaje("Conectado al servidor. Esperando inicio de partida...");
            } else {
                JOptionPane.showMessageDialog(this,
                    "No se pudo conectar al servidor en " + host + ":" + puerto,
                    "Error de Conexion",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al conectar: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================================
    // TABLERO DE JUEGO
    // ============================================================
    
    /**
     * Inicializa la interfaz del tablero de juego.
     */
    private void iniciarTableroVisual() {
        getContentPane().removeAll();
        setTitle("Damas - Partida Activa");
        setSize(750, 850);
        setLocationRelativeTo(null);

        filaSeleccionada = -1;
        colSeleccionada = -1;

        JPanel panelContenedor = new JPanel(new BorderLayout(10, 10));
        panelContenedor.setBackground(new Color(60, 30, 15));
        
        // Panel superior: informacion del jugador y turno
        JPanel panelInfo = new JPanel(new GridLayout(2, 1, 10, 5));
        panelInfo.setBackground(new Color(60, 30, 15));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 20));
        
        lblColorJugador = new JLabel("Jugador: Esperando...", SwingConstants.CENTER);
        lblColorJugador.setFont(new Font("Arial", Font.BOLD, 14));
        lblColorJugador.setForeground(Color.WHITE);
        lblColorJugador.setOpaque(true);
        lblColorJugador.setBackground(new Color(80, 40, 20));
        
        lblTurno = new JLabel("Esperando inicio...", SwingConstants.CENTER);
        lblTurno.setFont(new Font("Arial", Font.BOLD, 16));
        lblTurno.setForeground(new Color(255, 215, 0));
        lblTurno.setOpaque(true);
        lblTurno.setBackground(new Color(80, 40, 20));
        
        panelInfo.add(lblColorJugador);
        panelInfo.add(lblTurno);
        
        panelContenedor.add(panelInfo, BorderLayout.NORTH);
        
        // Tablero
        tableroPanel = new JPanel(new GridLayout(8, 8));
        tableroPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        tableroPanel.setBackground(new Color(101, 67, 33));
        
        casillas = new CasillaVisual[8][8];
        
        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                CasillaVisual cv = new CasillaVisual(fila, col);
                tableroPanel.add(cv);
                casillas[fila][col] = cv;
            }
        }
        
        panelContenedor.add(tableroPanel, BorderLayout.CENTER);
        
        // Panel inferior: estado y botones de control
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        panelInferior.setBackground(new Color(60, 30, 15));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(5, 20, 15, 20));
        
        lblEstado = new JLabel("Conectado. Esperando inicio...", SwingConstants.CENTER);
        lblEstado.setFont(new Font("Arial", Font.PLAIN, 13));
        lblEstado.setForeground(Color.LIGHT_GRAY);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelBotones.setBackground(new Color(60, 30, 15));
        
        JButton btnReiniciar = crearBotonControl("Reiniciar Partida", new Color(46, 111, 122));
        btnReiniciar.addActionListener(e -> reiniciarPartida());
        
        JButton btnSalir = crearBotonControl("Salir", new Color(140, 40, 40));
        btnSalir.addActionListener(e -> salirPartida());
        
        JButton btnAyuda = crearBotonControl("Ayuda", new Color(130, 90, 50));
        btnAyuda.addActionListener(e -> mostrarAyuda());
        
        panelBotones.add(btnReiniciar);
        panelBotones.add(btnAyuda);
        panelBotones.add(btnSalir);
        
        panelInferior.add(lblEstado, BorderLayout.CENTER);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);
        
        panelContenedor.add(panelInferior, BorderLayout.SOUTH);

        add(panelContenedor);
        
        actualizarTablero(this.tablero);
        
        revalidate();
        repaint();
    }

    // ============================================================
    // REINICIAR PARTIDA
    // ============================================================
    
    /**
     * Reinicia la partida actual.
     */
    private void reiniciarPartida() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Seguro que quieres reiniciar la partida?",
            "Confirmar Reinicio",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            tablero = new Tablero();
            tablero.inicializar();
            miTurno = false;
            partidaActiva = true;
            filaSeleccionada = -1;
            colSeleccionada = -1;
            
            actualizarTablero(tablero);
            mostrarMensaje("Partida reiniciada");
        }
    }

    // ============================================================
    // RESALTAR CAPTURAS DISPONIBLES
    // ============================================================
    
    /**
     * Resalta las fichas que tienen capturas disponibles.
     * Las capturas son obligatorias en damas.
     */
    private void resaltarCapturasDisponibles() {
        if (tablero == null || miColor == null || !miTurno) return;
        
        boolean esBlanco = miColor.equals("BLANCO");
        List<int[]> capturas = ReglasDamas.obtenerCapturasDisponibles(tablero, esBlanco);
        
        // Limpiar resaltados anteriores
        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                if (casillas[fila][col] != null) {
                    casillas[fila][col].setBackground(
                        (fila + col) % 2 != 0 ? COLOR_OSCURO : COLOR_CLARO
                    );
                }
            }
        }
        
        // Resaltar fichas que pueden capturar
        if (!capturas.isEmpty()) {
            for (int[] captura : capturas) {
                int fila = captura[0];
                int col = captura[1];
                if (casillas[fila][col] != null) {
                    casillas[fila][col].setBackground(COLOR_CAPTURA_DISPONIBLE);
                    casillas[fila][col].repaint();
                }
            }
            
            mostrarMensaje("Captura obligatoria! Haz clic en una ficha AMARILLA.");
            lblTurno.setText("Debes capturar! (Fichas AMARILLAS)");
            lblTurno.setForeground(Color.RED);
        } else {
            if (miTurno) {
                lblTurno.setText("Es tu turno. Selecciona una ficha.");
                lblTurno.setForeground(new Color(0, 255, 100));
                mostrarMensaje("Es tu turno. Selecciona una ficha.");
            }
        }
    }

    // ============================================================
    // IMPLEMENTACION DE IGUICallback
    // ============================================================
    
    @Override
    public void actualizarTablero(Tablero tablero) {
        this.tablero = tablero;
        
        SwingUtilities.invokeLater(() -> {
            for (int fila = 0; fila < 8; fila++) {
                for (int col = 0; col < 8; col++) {
                    if (casillas[fila][col] != null) {
                        casillas[fila][col].repaint();
                    }
                }
            }
            filaSeleccionada = -1;
            colSeleccionada = -1;
            
            resaltarCapturasDisponibles();
        });
    }

    @Override
    public void indicarTurno(String color) {
        this.miTurno = color.equals(miColor);
        
        SwingUtilities.invokeLater(() -> {
            String mensajeTurno;
            Color colorFondo;
            Color colorTexto;
            
            if (color.equals("BLANCO")) {
                mensajeTurno = "Turno: BLANCAS";
                colorFondo = new Color(60, 60, 60);
                colorTexto = Color.WHITE;
            } else {
                mensajeTurno = "Turno: NEGRAS";
                colorFondo = new Color(200, 200, 200);
                colorTexto = Color.BLACK;
            }
            
            if (miTurno) {
                mensajeTurno = "Es tu turno! - " + mensajeTurno;
                colorTexto = new Color(0, 255, 100);
                lblTurno.setFont(new Font("Arial", Font.BOLD, 18));
                mostrarMensaje("Es tu turno. Selecciona una ficha.");
            } else {
                lblTurno.setFont(new Font("Arial", Font.BOLD, 16));
                mostrarMensaje("Turno del oponente. Esperando...");
            }
            
            lblTurno.setText(mensajeTurno);
            lblTurno.setBackground(colorFondo);
            lblTurno.setForeground(colorTexto);
            
            if (!miTurno) {
                filaSeleccionada = -1;
                colSeleccionada = -1;
                repaint();
            }
            
            if (miTurno) {
                resaltarCapturasDisponibles();
            }
            
            repaint();
        });
    }

    @Override
    public void setMiColor(String color) {
        this.miColor = color;
        
        SwingUtilities.invokeLater(() -> {
            String texto = "Jugador: " + color;
            if (color.equals("BLANCO")) {
                lblColorJugador.setForeground(Color.WHITE);
                lblColorJugador.setBackground(new Color(60, 60, 60));
            } else {
                lblColorJugador.setForeground(Color.BLACK);
                lblColorJugador.setBackground(new Color(200, 200, 200));
            }
            lblColorJugador.setText(texto);
            lblColorJugador.setOpaque(true);
        });
    }

    @Override
    public void mostrarVictoria(String color) {
        SwingUtilities.invokeLater(() -> {
            boolean gane = color.equals(miColor);
            
            if (gane) {
                lblTurno.setText("VICTORIA MAGNIFICA");
                lblTurno.setForeground(new Color(0, 255, 0));
                mostrarMensaje("¡Felicidades! Tu oponente ya no está con nosotros.");
            } else {
                lblTurno.setText("HAS SIDO DERROTADO");
                lblTurno.setForeground(Color.RED);
                mostrarMensaje("El oponente se ha llevado la victoria.");
            }
            
            this.partidaActiva = false;
            this.miTurno = false;
            
            String titulo = gane ? "Victoria!" : "Derrota!";
            String mensaje = "Jugador " + color + " se ha llevado la victoria";
            
            JOptionPane.showMessageDialog(this, 
                mensaje,
                titulo, 
                gane ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        });
    }

    @Override
    public void mostrarError(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            lblEstado.setText("ERROR: " + mensaje);
            lblEstado.setForeground(Color.RED);
            
            mostrarMensaje("Error: " + mensaje);
            
            if (mensaje.contains("invalido") && miTurno) {
                lblTurno.setText("Es tu turno. Intenta de nuevo.");
                lblTurno.setForeground(new Color(0, 255, 100));
                mostrarMensaje("Movimiento invalido. Intenta de nuevo.");
                resaltarCapturasDisponibles();
            }
            
            if (mensaje.contains("conexion") || mensaje.contains("servidor")) {
                JOptionPane.showMessageDialog(this, 
                    mensaje, 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
            
            repaint();
        });
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            if (lblEstado != null) {
                lblEstado.setText(mensaje);
                lblEstado.setForeground(Color.LIGHT_GRAY);
            }
            System.out.println("[GUI] " + mensaje);
        });
    }

    // ============================================================
    // CLASE INTERNA: CasillaVisual (Casilla del tablero)
    // ============================================================
    
    /**
     * Representa una casilla individual del tablero.
     * Maneja el dibujo de la casilla, la ficha y los efectos visuales.
     */
    class CasillaVisual extends JPanel {
        private int fila, col;
        private boolean mouseEncima = false;

        public CasillaVisual(int fila, int col) {
            this.fila = fila;
            this.col = col;
            
            boolean esOscura = (fila + col) % 2 != 0;
            setBackground(esOscura ? COLOR_OSCURO : COLOR_CLARO);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    mouseEncima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    mouseEncima = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    manejarClic(fila, col);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                               RenderingHints.VALUE_ANTIALIAS_ON);

            // Borde de seleccion
            if (fila == filaSeleccionada && col == colSeleccionada) {
                g2.setColor(COLOR_SELECCION);
                g2.setStroke(new BasicStroke(5.0f));
                g2.drawRect(3, 3, getWidth() - 6, getHeight() - 6);
            }

            // Dibujar ficha (peon o dama)
            if (tablero != null) {
                Ficha ficha = tablero.obtenerFicha(fila, col);
                if (!ficha.esVacia()) {
                    Color colorFicha = ficha.esBlanco() ? Color.WHITE : Color.BLACK;
                    boolean esDama = ficha.esDama();
                    dibujarFicha(g2, colorFicha, ficha.esBlanco(), esDama);
                }
            }

            // Efectos de hover
            if (mouseEncima && miTurno) {
                Ficha ficha = tablero.obtenerFicha(fila, col);
                boolean esMiFicha = (miColor != null && 
                    ((miColor.equals("BLANCO") && ficha.esBlanco()) ||
                     (miColor.equals("NEGRO") && ficha.esNegro())));
                
                if (esMiFicha && !ficha.esVacia()) {
                    g2.setColor(COLOR_MOVIMIENTO);
                    g2.setStroke(new BasicStroke(4.0f));
                    g2.drawRect(2, 2, getWidth() - 4, getHeight() - 4);
                } else if (!ficha.esVacia() && !esMiFicha) {
                    g2.setColor(COLOR_CAPTURA);
                    g2.setStroke(new BasicStroke(3.0f));
                    g2.drawRect(2, 2, getWidth() - 4, getHeight() - 4);
                }
            }
        }

        /**
         * Dibuja una ficha con o sin corona (dama).
         * Las damas muestran una "D" dorada y borde dorado.
         * 
         * @param g2       Contexto grafico
         * @param color    Color de la ficha (blanco o negro)
         * @param esBlanco true si es blanca, false si es negra
         * @param esDama   true si es una dama, false si es un peon
         */
        private void dibujarFicha(Graphics2D g2, Color color, boolean esBlanco, boolean esDama) {
            int x = 8, y = 8;
            int w = getWidth() - 16, h = getHeight() - 16;
            int centroX = x + w / 2;
            int centroY = y + h / 2;
            
            // Sombra
            g2.setColor(new Color(0, 0, 0, 60));
            g2.fillOval(x + 3, y + 4, w, h);
            
            // Borde exterior
            g2.setColor(Color.DARK_GRAY);
            g2.fillOval(x, y, w, h);
            
            // Cuerpo de la ficha (gradiente)
            RadialGradientPaint rgp = new RadialGradientPaint(
                new Point2D.Double(getWidth()/2 - 8, getHeight()/2 - 8),
                (float)(w/2 + 10),
                new float[]{0.0f, 1.0f},
                esBlanco ? 
                    new Color[]{new Color(255, 255, 255), new Color(200, 200, 200)} :
                    new Color[]{new Color(80, 80, 80), new Color(20, 20, 20)}
            );
            g2.setPaint(rgp);
            g2.fillOval(x + 2, y + 2, w - 4, h - 4);
            
            // Brillo (efecto 3D)
            if (esBlanco) {
                g2.setColor(new Color(255, 255, 255, 100));
            } else {
                g2.setColor(new Color(150, 150, 150, 80));
            }
            g2.fillOval(x + w/4, y + h/5, w/3, h/4);
            
            // Reflejo inferior
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillOval(x + w/4, y + h*3/4, w/3, h/6);
            
            // ============================================================
            // MARCA PARA DAMA: "D" dorada y borde dorado
            // ============================================================
            if (esDama) {
                // Circulo dorado alrededor
                g2.setColor(new Color(255, 215, 0, 200));
                g2.setStroke(new BasicStroke(4.0f));
                g2.drawOval(x + 4, y + 4, w - 8, h - 8);
                
                // Circulo interior dorado
                g2.setColor(new Color(255, 215, 0, 100));
                g2.fillOval(x + w/4, y + h/4, w/2, h/2);
                
                // Letra "D" dorada (DAMA)
                g2.setColor(new Color(255, 215, 0));
                g2.setFont(new Font("Arial", Font.BOLD, 18));
                String texto = "D";
                FontMetrics fm = g2.getFontMetrics();
                int textoX = centroX - fm.stringWidth(texto) / 2;
                int textoY = centroY + fm.getAscent() / 2 - 2;
                g2.drawString(texto, textoX, textoY);
                
                // Borde dorado exterior
                g2.setColor(new Color(255, 215, 0, 150));
                g2.setStroke(new BasicStroke(3.0f));
                g2.drawOval(x + 2, y + 2, w - 4, h - 4);
            }
        }
    }

    // ============================================================
    // MANEJO DE CLICS
    // ============================================================
    
    /**
     * Maneja un clic en una casilla del tablero.
     * 
     * @param fila Fila de la casilla
     * @param col  Columna de la casilla
     */
    private void manejarClic(int fila, int col) {
        if (cliente == null || !cliente.isPartidaActiva()) {
            mostrarMensaje("No conectado al servidor");
            return;
        }
        
        if (!partidaActiva) {
            mostrarMensaje("La partida ya termino");
            return;
        }
        
        if (!miTurno) {
            mostrarMensaje("No es tu turno. Espera tu turno.");
            lblTurno.setText("NO ES TU TURNO");
            lblTurno.setForeground(Color.RED);
            return;
        }

        Ficha ficha = tablero.obtenerFicha(fila, col);
        
        // SELECCIONAR FICHA
        if (filaSeleccionada == -1) {
            boolean esMiFicha = (miColor.equals("BLANCO") && ficha.esBlanco()) ||
                               (miColor.equals("NEGRO") && ficha.esNegro());
            
            if (esMiFicha && !ficha.esVacia()) {
                filaSeleccionada = fila;
                colSeleccionada = col;
                repaint();
                mostrarMensaje("Ficha seleccionada en (" + fila + "," + col + ")");
                lblTurno.setText("Ficha seleccionada. Elige destino.");
                lblTurno.setForeground(new Color(255, 200, 0));
            } else if (!ficha.esVacia()) {
                mostrarMensaje("Esa no es tu ficha. Selecciona una ficha " + miColor);
            } else {
                mostrarMensaje("Casilla vacia. Selecciona una ficha propia.");
            }
            return;
        }
        
        // MOVER FICHA
        int ox = filaSeleccionada;
        int oy = colSeleccionada;
        
        // Deseleccionar si clic en la misma casilla
        if (ox == fila && oy == col) {
            filaSeleccionada = -1;
            colSeleccionada = -1;
            repaint();
            mostrarMensaje("Ficha deseleccionada");
            lblTurno.setText("Es tu turno. Selecciona una ficha.");
            lblTurno.setForeground(new Color(0, 255, 100));
            resaltarCapturasDisponibles();
            return;
        }
        
        // Cambiar seleccion si clic en otra ficha propia
        Ficha fichaDestino = tablero.obtenerFicha(fila, col);
        boolean esMiFichaDestino = (miColor.equals("BLANCO") && fichaDestino.esBlanco()) ||
                                  (miColor.equals("NEGRO") && fichaDestino.esNegro());
        
        if (esMiFichaDestino && !fichaDestino.esVacia()) {
            filaSeleccionada = fila;
            colSeleccionada = col;
            repaint();
            mostrarMensaje("Ficha seleccionada en (" + fila + "," + col + ")");
            return;
        }
        
        // ENVIAR MOVIMIENTO
        mostrarMensaje("Enviando movimiento de (" + ox + "," + oy + ") a (" + fila + "," + col + ")...");
        
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        boolean exito = cliente.enviarMovimiento(ox, oy, fila, col);
        
        setCursor(Cursor.getDefaultCursor());
        
        if (exito) {
            filaSeleccionada = -1;
            colSeleccionada = -1;
            mostrarMensaje("Movimiento enviado. Esperando respuesta...");
            lblTurno.setText("Movimiento enviado. Esperando...");
            lblTurno.setForeground(new Color(255, 200, 50));
            repaint();
        } else {
            mostrarMensaje("Error al enviar el movimiento");
        }
    }

    // ============================================================
    // AYUDA
    // ============================================================
    
    /**
     * Muestra una ventana de ayuda con las instrucciones del juego.
     */
    private void mostrarAyuda() {
        String mensaje = """
            INSTRUCCIONES DEL JUEGO
            =======================
            
            COMO JUGAR:
            1. Haz clic en una ficha propia para seleccionarla
            2. Haz clic en el destino para moverla
            3. Las capturas son OBLIGATORIAS
            
            REGLAS:
            - Peones: se mueven en diagonal (1 casilla) SOLO hacia adelante
            - Captura: salta sobre ficha enemiga (2 casillas) hacia adelante
            - DAMA: se mueve y captura en CUALQUIER direccion
            - Si puedes capturar, DEBES hacerlo
            - Gana quien capture todas las fichas enemigas
            
            CORONACION:
            - Un peon que llega al ultimo bando se convierte en DAMA
            - BLANCO -> fila 7, NEGRO -> fila 0
            - La DAMA se muestra con una "D" dorada
            
            CONSEJO:
            - Las fichas AMARILLAS indican captura obligatoria
            - Las DAMAS tienen una "D" dorada
            """;
        
        JOptionPane.showMessageDialog(this, 
            mensaje, 
            "Ayuda del Juego", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    // ============================================================
    // SALIR DE LA PARTIDA
    // ============================================================
    
    /**
     * Sale de la partida actual y vuelve al menu de inicio.
     */
    private void salirPartida() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Seguro que quieres salir de la partida?",
            "Confirmar Salida",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            partidaActiva = false;
            miTurno = false;
            if (cliente != null) {
                cliente.cerrarConexion();
            }
            mostrarMenuInicio();
        }
    }

    // ============================================================
    // MAIN
    // ============================================================
    
    /**
     * Punto de entrada principal de la aplicacion.
     * 
     * @param args Argumentos de linea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            InterfazGraficaSwing juego = new InterfazGraficaSwing();
            juego.setVisible(true);
        });
    }
}