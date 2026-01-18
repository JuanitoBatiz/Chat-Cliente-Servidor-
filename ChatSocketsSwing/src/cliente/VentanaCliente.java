package cliente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class VentanaCliente extends JFrame {

    private JTextArea areaChat;
    private JTextField campoMensaje;
    private JButton btnEnviar;
    private JButton btnGuardar; // Botón nuevo
    private ClienteChat cliente;

    public VentanaCliente() {
        configurarVentana();
        // Inicializamos la lógica pasando "this" (la ventana)
        cliente = new ClienteChat(this);
        conectarServidor();
    }

    private void configurarVentana() {
        setTitle("Chat Cliente - Conectado a localhost");
        setSize(450, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Layout principal
        setLayout(new BorderLayout(10, 10)); // Espaciado entre componentes

        // --- AREA CENTRAL (Chat) ---
        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaChat.setMargin(new Insets(10, 10, 10, 10));
        add(new JScrollPane(areaChat), BorderLayout.CENTER);

        // --- AREA INFERIOR (Contenedor de Controles y Botón Guardar) ---
        JPanel panelInferior = new JPanel();
        panelInferior.setLayout(new BorderLayout(5, 5));
        panelInferior.setBorder(new EmptyBorder(5, 10, 10, 10)); // Márgenes externos

        // Panel para Texto y Botón Enviar
        JPanel panelInput = new JPanel(new BorderLayout(5, 0));
        campoMensaje = new JTextField();
        btnEnviar = new JButton("Enviar");
        
        panelInput.add(campoMensaje, BorderLayout.CENTER);
        panelInput.add(btnEnviar, BorderLayout.EAST);

        // Botón Guardar (Ocupa todo el ancho abajo)
        btnGuardar = new JButton("Guardar Conversación");

        // Agregamos al panel inferior
        panelInferior.add(panelInput, BorderLayout.CENTER); // Arriba
        panelInferior.add(btnGuardar, BorderLayout.SOUTH);  // Abajo

        add(panelInferior, BorderLayout.SOUTH);

        // --- EVENTOS ---
        btnEnviar.addActionListener(e -> enviarMensaje());
        campoMensaje.addActionListener(e -> enviarMensaje());
        
        btnGuardar.addActionListener(e -> {
            cliente.guardarConversacion();
            JOptionPane.showMessageDialog(this, "Conversación guardada correctamente.");
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cliente.cerrar();
            }
        });
    }

    private void conectarServidor() {
        // Hacemos la conexión en un hilo aparte para no congelar la ventana al inicio
        new Thread(() -> {
            try {
                // Pequeña pausa para asegurar que el servidor arranque primero si se ejecutan a la vez
                Thread.sleep(1000); 
                cliente.conectar("localhost", 5000);
                mostrarMensaje(">>> Conectado al servidor correctamente.");
            } catch (Exception e) {
                mostrarMensaje(">>> Error: No se encuentra el servidor. Inícialo primero.");
            }
        }).start();
    }

    private void enviarMensaje() {
        String mensaje = campoMensaje.getText();
        cliente.enviarMensaje(mensaje);
        campoMensaje.setText("");
        campoMensaje.requestFocus();
    }

    // Método seguro para actualizar la GUI desde otros hilos
    public void mostrarMensaje(String texto) {
        SwingUtilities.invokeLater(() -> {
            areaChat.append(texto + "\n");
            // Auto-scroll hacia abajo
            areaChat.setCaretPosition(areaChat.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        // Ejecutar en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            new VentanaCliente().setVisible(true);
        });
    }
}