package servidor;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.*;
import util.FechaHoraUtil;

public class ServidorChat {

    private ServerSocket serverSocket;
    private Socket socketCliente;
    private BufferedReader entrada;
    private PrintWriter salida;
    private StringBuilder historial;
    private GuardarConversacionServidor guardador;
    private VentanaServidor ventana;
    private boolean corriendo;

    public ServidorChat(VentanaServidor ventana) {
        this.ventana = ventana;
        this.historial = new StringBuilder();
        this.guardador = new GuardarConversacionServidor();
    }

    public void iniciarServidor(int puerto) {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(puerto);
                ventana.mostrarMensaje(">>> Servidor iniciado. Esperando cliente en puerto " + puerto + "...");

                socketCliente = serverSocket.accept();
                ventana.mostrarMensaje(">>> Cliente conectado desde: " + socketCliente.getInetAddress());
                
                // Configurar streams
                entrada = new BufferedReader(new InputStreamReader(socketCliente.getInputStream()));
                salida = new PrintWriter(socketCliente.getOutputStream(), true);
                corriendo = true;

                // Bucle de lectura
                String mensaje;
                while (corriendo && (mensaje = entrada.readLine()) != null) {
                    // Mostrar en GUI
                    String hora = FechaHoraUtil.obtenerHoraVisual();
                    ventana.mostrarMensaje(hora + "Cliente: " + mensaje);
                    
                    // Guardar en historial
                    registrarEnHistorial("Cliente", mensaje);
                }

            } catch (IOException e) {
                ventana.mostrarMensaje(">>> Conexión finalizada o error: " + e.getMessage());
            }
        }).start();
    }

    public void enviarMensaje(String mensaje) {
        if (socketCliente != null && !socketCliente.isClosed() && mensaje != null) {
            salida.println(mensaje);
            
            // Mostrar y guardar
            String hora = FechaHoraUtil.obtenerHoraVisual();
            ventana.mostrarMensaje(hora + "Servidor: " + mensaje);
            registrarEnHistorial("Servidor", mensaje);
        }
    }

    private void registrarEnHistorial(String emisor, String mensaje) {
        historial.append(FechaHoraUtil.obtenerFechaHoraLog()).append("\n");
        historial.append(emisor).append(": ").append(mensaje).append("\n");
        historial.append("--------------------------------------------------\n");
    }

    public void guardarConversacion() {
        guardador.guardar(historial.toString());
    }
    
    public void cerrar() {
        try {
            corriendo = false;
            if (serverSocket != null) serverSocket.close();
            if (socketCliente != null) socketCliente.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}