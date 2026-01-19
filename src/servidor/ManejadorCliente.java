// Encargada: Villalobos Díaz Emely Yoselyn
package servidor;

import java.net.Socket;
import java.io.*;

public class ManejadorCliente extends Thread {

    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;
    private ServidorChat servidor;
    private boolean activo;
    
    // NUEVO: Guardamos el ID simple (1, 2, 3...)
    private int numeroCliente;

    public ManejadorCliente(Socket socket, ServidorChat servidor, int numeroCliente) {
        this.socket = socket;
        this.servidor = servidor;
        this.numeroCliente = numeroCliente;
        this.activo = true;
    }

    @Override
    public void run() {
        try {
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);

            String mensaje;
            while (activo && (mensaje = entrada.readLine()) != null) {
                // FORMATEO BONITO: "Cliente 01: Hola"
                // %02d significa: número de 2 dígitos, si es 1 pone 01.
                String nombreBonito = String.format("Cliente %02d", numeroCliente);
                
                // Mandamos el mensaje ya formateado al servidor
                servidor.broadcast(nombreBonito + ": " + mensaje);
            }

        } catch (IOException e) {
            System.out.println("Cliente desconectado.");
        } finally {
            cerrar();
            servidor.removerCliente(this);
        }
    }

    public void enviarMensajeIndividual(String mensaje) {
        if (salida != null) {
            salida.println(mensaje);
        }
    }

    public void cerrar() {
        try {
            activo = false;
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}