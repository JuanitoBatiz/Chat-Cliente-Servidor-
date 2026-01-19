//Encargado: Curiel García Juan Jesús 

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
        
        new Thread(this::escucharMensajes).start();
    }

    public void enviarMensaje(String mensaje) {
        if (conectado && mensaje != null && !mensaje.isEmpty()) {
            salida.println(mensaje);
            
            String hora = FechaHoraUtil.obtenerHoraVisual();
            ventana.mostrarMensaje(hora + "Cliente: " + mensaje);
            
            registrarEnHistorial("Cliente", mensaje);
        }
    }

    private void escucharMensajes() {
        try {
            String mensaje;
            while (conectado && (mensaje = entrada.readLine()) != null) {
                String hora = FechaHoraUtil.obtenerHoraVisual();
                ventana.mostrarMensaje(hora + "Servidor: " + mensaje);
                
                registrarEnHistorial("Servidor", mensaje);
            }
        } catch (IOException e) {
            if(conectado) ventana.mostrarMensaje("Error en la conexión: " + e.getMessage());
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
            conectado = false;
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}