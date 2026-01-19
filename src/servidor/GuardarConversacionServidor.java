 // Encargada: Villalobos Díaz Emely Yoselyn


package servidor;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import util.FechaHoraUtil;

public class GuardarConversacionServidor {

    private static final String RUTA_BASE = "src/conversaciones/servidor/";

    public void guardar(String historial) {
        new File(RUTA_BASE).mkdirs(); 

        String nombreArchivo = "chat_servidor_" + FechaHoraUtil.obtenerTimestampArchivo() + ".txt";
        
        try (FileWriter writer = new FileWriter(RUTA_BASE + nombreArchivo)) {
            writer.write(historial);
            System.out.println("Log servidor guardado en: " + nombreArchivo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}