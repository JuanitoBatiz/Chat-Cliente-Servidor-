package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FechaHoraUtil {

    // Formato para mostrar en el chat (visual)
    public static String obtenerHoraVisual() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm");
        return "[" + LocalDateTime.now().format(formato) + "] ";
    }

    // Formato completo para el archivo de texto (guardado)
    public static String obtenerFechaHoraLog() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return "[" + LocalDateTime.now().format(formato) + "]";
    }

    // Para el nombre del archivo
    public static String obtenerTimestampArchivo() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        return LocalDateTime.now().format(formato);
    }
}