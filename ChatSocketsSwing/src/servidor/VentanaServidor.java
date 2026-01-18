package servidor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaServidor extends JFrame {

    private JTextArea areaChat;
    private JTextField campoMensaje;
    private JButton btnEnviar;
    private JButton btnGuardar;
    private ServidorChat servidor;

    public VentanaServidor() {
        configurarVentana();
        // Inicializar lógica servidor
        servidor = new ServidorChat(this);
        // Iniciar en puerto 5000
        servidor.iniciarServidor(5000); 
    }

    private void configurarVentana() {
        setTitle("Administrador - Servidor de Chat");
        setSize(450, 500);
        setLocationRelativeTo(null);
        // Movemos un poco la ventana para que no salga encima de la del cliente
        setLocation(getX() + 50, getY()); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        setLayout(new BorderLayout(10, 10));

        // Area Chat
        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaChat.setMargin(new Insets(10, 10, 10, 10));
        add(new JScrollPane(areaChat), BorderLayout.CENTER);

        // Panel Inferior
        JPanel panelInferior = new JPanel();
        panelInferior.setLayout(new BorderLayout(5, 5));
        panelInferior.setBorder(new EmptyBorder(5, 10, 10, 10));

        JPanel panelInput = new JPanel(new BorderLayout(5, 0));
        campoMensaje = new JTextField();
        btnEnviar = new JButton("Enviar");
        
        panelInput.add(campoMensaje, BorderLayout.CENTER);
        panelInput.add(btnEnviar, BorderLayout.EAST);

        btnGuardar = new JButton("Guardar Conversación");

        panelInferior.add(panelInput, BorderLayout.CENTER);
        panelInferior.add(btnGuardar, BorderLayout.SOUTH);

        add(panelInferior, BorderLayout.SOUTH);

        // Eventos
        btnEnviar.addActionListener(e -> enviarMensaje());
        campoMensaje.addActionListener(e -> enviarMensaje());
        
        btnGuardar.addActionListener(e -> {
            servidor.guardarConversacion();
            JOptionPane.showMessageDialog(this, "Registro del servidor guardado.");
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                servidor.cerrar();
            }
        });
    }

    private void enviarMensaje() {
        String mensaje = campoMensaje.getText();
        if (!mensaje.isEmpty()) {
            servidor.enviarMensaje(mensaje);
            campoMensaje.setText("");
            campoMensaje.requestFocus();
        }
    }

    public void mostrarMensaje(String texto) {
        SwingUtilities.invokeLater(() -> {
            areaChat.append(texto + "\n");
            areaChat.setCaretPosition(areaChat.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaServidor().setVisible(true);
        });
    }
}