package cliente;

import java.io.FileWriter;
import java.io.IOException;
import util.FechaHoraUtil;

public class GuardarConversacionCliente {

    private final String rutaBase = "src/conversaciones/cliente/";

    public void guardar(String historial) {
        // Asegurarse de que el directorio existe (opcional pero recomendado)
        new java.io.File(rutaBase).mkdirs();
        
        String nombreArchivo = "chat_cliente_" + FechaHoraUtil.obtenerTimestampArchivo() + ".txt";
        
        try (FileWriter writer = new FileWriter(rutaBase + nombreArchivo)) {
            writer.write(historial);
            System.out.println("Conversación guardada en: " + nombreArchivo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}