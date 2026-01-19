//@author Curiel García Juan Jesús & Villalobos Díaz Emely Yoselyn

package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FechaHoraUtil {

    public static String obtenerHoraVisual() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm");
        return "[" + LocalDateTime.now().format(formato) + "] ";
    }

    public static String obtenerFechaHoraLog() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return "[" + LocalDateTime.now().format(formato) + "]";
    }

    public static String obtenerTimestampArchivo() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        return LocalDateTime.now().format(formato);
    }
}