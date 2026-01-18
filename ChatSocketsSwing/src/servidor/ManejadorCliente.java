package servidor;

import java.net.Socket;
import java.io.*;
import util.FechaHoraUtil;

public class ManejadorCliente {

    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;
    private StringBuilder historial;
    private GuardarConversacionServidor guardador;
    private boolean activo;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
        this.historial = new StringBuilder();
        this.guardador = new GuardarConversacionServidor();
        this.activo = true;
    }

    public void iniciar() {
        try {
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);

            registrar("=== Sesión iniciada ===");

            String mensaje;
            while (activo && (mensaje = entrada.readLine()) != null) {
                registrar("Cliente: " + mensaje);
                System.out.println("Cliente: " + mensaje);

                // Respuesta del servidor (eco simple)
                salida.println("Servidor recibió: " + mensaje);
                registrar("Servidor: Servidor recibió: " + mensaje);
            }

        } catch (IOException e) {
            System.out.println("Error en la comunicación: " + e.getMessage());
        } finally {
            cerrar();
        }
    }

    private void registrar(String mensaje) {
        historial.append(mensaje).append("\n");
    }

    private void cerrar() {
        try {
            registrar("=== Sesión finalizada ===");
            guardador.guardar(historial.toString());

            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null) socket.close();

            System.out.println("Conexión cerrada correctamente.");

        } catch (IOException e) {
            System.out.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}
