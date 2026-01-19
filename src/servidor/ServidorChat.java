// Encargada: Villalobos Díaz Emely Yoselyn
package servidor;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import util.FechaHoraUtil;

public class ServidorChat {

    private ServerSocket serverSocket;
    private VentanaServidor ventana;
    private StringBuilder historial;
    private GuardarConversacionServidor guardador;
    private boolean corriendo;
    private List<ManejadorCliente> clientesConectados;
    
    // NUEVO: Contador para asignar IDs amigables (1, 2, 3...)
    private int contadorId = 1;

    public ServidorChat(VentanaServidor ventana) {
        this.ventana = ventana;
        this.historial = new StringBuilder();
        this.guardador = new GuardarConversacionServidor();
        this.clientesConectados = new ArrayList<>();
    }

    public void iniciarServidor(int puerto) {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(puerto);
                ventana.mostrarMensaje(">>> Servidor iniciado. Esperando clientes...");

                corriendo = true;

                while (corriendo) {
                    Socket socketCliente = serverSocket.accept();
                    
                    // PASAMOS EL CONTADOR ACTUAL AL MANEJADOR
                    ManejadorCliente nuevoCliente = new ManejadorCliente(socketCliente, this, contadorId);
                    
                    // Aumentamos el contador para el siguiente
                    contadorId++;
                    
                    clientesConectados.add(nuevoCliente);
                    nuevoCliente.start();

                    ventana.mostrarMensaje(">>> Cliente " + (contadorId - 1) + " conectado.");
                }

            } catch (IOException e) {
                ventana.mostrarMensaje(">>> Servidor detenido: " + e.getMessage());
            }
        }).start();
    }

    public synchronized void broadcast(String mensaje) {
        String hora = FechaHoraUtil.obtenerHoraVisual();
        ventana.mostrarMensaje(hora + mensaje); // El servidor lo ve
        registrarEnHistorial("Chat General", mensaje);

        for (ManejadorCliente cliente : clientesConectados) {
            cliente.enviarMensajeIndividual(mensaje);
        }
    }

    public void enviarMensajeAdmin(String mensaje) {
        broadcast("Servidor (Admin): " + mensaje);
    }

    public synchronized void removerCliente(ManejadorCliente cliente) {
        clientesConectados.remove(cliente);
    }

    private void registrarEnHistorial(String emisor, String mensaje) {
        historial.append(FechaHoraUtil.obtenerFechaHoraLog()).append("\n");
        historial.append(mensaje).append("\n");
        historial.append("--------------------------------------------------\n");
    }

    public void guardarConversacion() {
        guardador.guardar(historial.toString());
    }
    
    public void cerrar() {
        try {
            corriendo = false;
            if (serverSocket != null) serverSocket.close();
            for (ManejadorCliente cliente : clientesConectados) {
                cliente.cerrar();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}