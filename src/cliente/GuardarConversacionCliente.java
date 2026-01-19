//Encargado: Curiel García Juan Jesús 

package cliente;

import java.io.FileWriter;
import java.io.IOException;
import util.FechaHoraUtil;
import util.Constantes;

public class GuardarConversacionCliente {

    public void guardar(String historial) {

        new java.io.File(Constantes.RUTA_CLIENTE).mkdirs();
        new java.io.File(Constantes.RUTA_SERVIDOR).mkdirs();

        String nombreArchivo =
                "chat_cliente_" + FechaHoraUtil.obtenerTimestampArchivo() + ".txt";

        //Encargado: Curiel García Juan Jesús 
        try (FileWriter writerCliente =
                     new FileWriter(Constantes.RUTA_CLIENTE + nombreArchivo)) {
            writerCliente.write(historial);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Encargada: Villalobos Díaz Emely Yoselyn
        try (FileWriter writerServidor =
                     new FileWriter(Constantes.RUTA_SERVIDOR + nombreArchivo)) {
            writerServidor.write(historial);
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println("Conversación guardada en cliente y servidor: " + nombreArchivo);
    }
}
