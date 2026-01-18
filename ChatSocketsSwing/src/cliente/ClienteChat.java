package cliente;

import java.io.*;
import java.net.Socket;
import util.FechaHoraUtil;

public class ClienteChat {

    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;
    private StringBuilder historial;
    private GuardarConversacionCliente guardador;
    private boolean conectado;
    
    // Referencia a la ventana para actualizar el chat visualmente
    private VentanaCliente ventana; 

    public ClienteChat(VentanaCliente ventana) {
        this.ventana = ventana;
        this.historial = new StringBuilder();
        this.guardador = new GuardarConversacionCliente();
        this.conectado = false;
    }

    public void conectar(String host, int puerto) throws IOException {
        socket = new Socket(host, puerto);
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        salida = new PrintWriter(socket.getOutputStream(), true);
        conectado = true;
        
        // Iniciamos el hilo para escuchar mensajes sin congelar la ventana
        new Thread(this::escucharMensajes).start();
    }

    public void enviarMensaje(String mensaje) {
        if (conectado && mensaje != null && !mensaje.isEmpty()) {
            salida.println(mensaje);
            
            // 1. Mostrar en pantalla (Visual)
            String hora = FechaHoraUtil.obtenerHoraVisual();
            ventana.mostrarMensaje(hora + "Cliente: " + mensaje);
            
            // 2. Guardar en historial (Formato solicitado)
            registrarEnHistorial("Cliente", mensaje);
        }
    }

    private void escucharMensajes() {
        try {
            String mensaje;
            while (conectado && (mensaje = entrada.readLine()) != null) {
                // 1. Mostrar en pantalla
                String hora = FechaHoraUtil.obtenerHoraVisual();
                ventana.mostrarMensaje(hora + "Servidor: " + mensaje);
                
                // 2. Guardar en historial
                registrarEnHistorial("Servidor", mensaje);
            }
        } catch (IOException e) {
            if(conectado) ventana.mostrarMensaje("Error en la conexión: " + e.getMessage());
        }
    }

    private void registrarEnHistorial(String emisor, String mensaje) {
        // APLICANDO EL FORMATO SOLICITADO:
        // Linea 1: [FECHA HORA]
        // Linea 2: Emisor: Mensaje
        historial.append(FechaHoraUtil.obtenerFechaHoraLog()).append("\n");
        historial.append(emisor).append(": ").append(mensaje).append("\n");
        historial.append("--------------------------------------------------\n");
    }

    public void guardarConversacion() {
        guardador.guardar(historial.toString());
    }

    public void cerrar() {
        try {
            conectado = false;
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}