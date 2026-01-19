//Encargado: Curiel García Juan Jesús 

package cliente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaCliente extends JFrame {

    private JTextArea areaChat;
    private JTextField campoMensaje;
    private JButton btnEnviar;
    private JButton btnGuardar;
    private ClienteChat cliente;

    public VentanaCliente() {
        configurarVentana();
        cliente = new ClienteChat(this);
        conectarServidor();
    }

    private void configurarVentana() {
        setTitle("Chat Cliente - Conectado a localhost");
        setSize(450, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(10, 10)); 

        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaChat.setMargin(new Insets(10, 10, 10, 10));
        add(new JScrollPane(areaChat), BorderLayout.CENTER);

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

        btnEnviar.addActionListener(e -> enviarMensaje());
        campoMensaje.addActionListener(e -> enviarMensaje());

        btnGuardar.addActionListener(e -> {
            try {
                cliente.guardarConversacion();
                JOptionPane.showMessageDialog(this, "Conversación guardada correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar la conversación: " + ex.getMessage());
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    cliente.guardarConversacion();
                    
                } catch (Exception ex) {
                    
                    System.out.println("No se pudo guardar al salir: " + ex.getMessage());
                } finally {
                    try {
                        cliente.cerrar();
                    } catch (Exception ex) {
                        System.out.println("Error al cerrar conexión: " + ex.getMessage());
                    }
                }
            }
        });
    }

    private void conectarServidor() {
        new Thread(() -> {
            try {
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
        if (mensaje == null || mensaje.trim().isEmpty()) {
            return; 
        }
        cliente.enviarMensaje(mensaje);
        campoMensaje.setText("");
        campoMensaje.requestFocus();
    }

    public void mostrarMensaje(String texto) {
        SwingUtilities.invokeLater(() -> {
            areaChat.append(texto + "\n");
            areaChat.setCaretPosition(areaChat.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaCliente().setVisible(true));
    }
}
