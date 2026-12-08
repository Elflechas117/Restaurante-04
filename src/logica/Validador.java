// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package logica;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilidades de validacion de formatos y fechas sin usar java.util.*.
 */
public class Validador {

    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final String REGEX_RFC = "^[A-Z\u00D1&]{3,4}[0-9]{6}[A-Z0-9]{3}$";
    private static final String REGEX_CURP = "^[A-Z]{4}[0-9]{6}[HM][A-Z]{5}[A-Z0-9][0-9]$";
    private static final String REGEX_FOLIO = "^[0-9]{10}$";

    public static String validarNoVacio(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio y no puede estar vacio.");
        }
        return valor.trim();
    }

    public static String validarRFC(String rfc) {
        String limpio = validarNoVacio(rfc, "RFC").toUpperCase();
        if (!limpio.matches(REGEX_RFC)) {
            throw new IllegalArgumentException(
                    "Formato de RFC invalido: '" + limpio + "'. Ejemplo valido: MOSA010515AB1 (12 o 13 caracteres).");
        }
        return limpio;
    }

    public static String validarCURP(String curp) {
        String limpio = validarNoVacio(curp, "CURP").toUpperCase();
        if (!limpio.matches(REGEX_CURP)) {
            throw new IllegalArgumentException(
                    "Formato de CURP invalido: '" + limpio + "'. Ejemplo valido: MOSA010515HJCRRN01 (18 caracteres).");
        }
        return limpio;
    }

    public static String validarFolio10(String folio) {
        String limpio = validarNoVacio(folio, "Folio de Comanda");
        if (!limpio.matches(REGEX_FOLIO)) {
            throw new IllegalArgumentException("El folio de comanda debe tener exactamente 10 digitos numericos.");
        }
        return limpio;
    }

    public static String validarTelefono(String telefono) {
        String limpio = validarNoVacio(telefono, "Telefono");
        String soloDigitos = limpio.replaceAll("[^0-9]", "");
        if (soloDigitos.length() < 7 || soloDigitos.length() > 15) {
            throw new IllegalArgumentException("El telefono debe contener entre 7 y 15 digitos.");
        }
        return limpio;
    }

    public static String validarCorreo(String correo) {
        String limpio = validarNoVacio(correo, "Correo");
        int arroba = limpio.indexOf('@');
        int punto = limpio.lastIndexOf('.');
        if (arroba <= 0 || punto <= arroba + 1 || punto >= limpio.length() - 1) {
            throw new IllegalArgumentException("Formato de correo electronico invalido: '" + limpio + "'.");
        }
        return limpio;
    }

    public static double parsearMontoNoNegativo(String texto, String campo) {
        String limpio = validarNoVacio(texto, campo);
        double valor;
        try {
            valor = Double.parseDouble(limpio);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser numerico valido.");
        }
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0.0) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede ser negativo.");
        }
        return Math.round(valor * 100.0) / 100.0;
    }

    public static double parsearMontoPositivo(String texto, String campo) {
        double valor = parsearMontoNoNegativo(texto, campo);
        if (valor <= 0.0) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser mayor a $0.00.");
        }
        return valor;
    }

    public static int parsearEnteroPositivo(String texto, String campo) {
        String limpio = validarNoVacio(texto, campo);
        int valor;
        try {
            valor = Integer.parseInt(limpio);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un numero entero valido.");
        }
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser mayor a cero.");
        }
        return valor;
    }

    public static String fechaHoraActual() {
        return LocalDateTime.now().format(FMT_FECHA_HORA);
    }

    public static String fechaActual() {
        return LocalDate.now().format(FMT_FECHA);
    }

    public static String horaActual() {
        return LocalTime.now().format(FMT_HORA);
    }

    public static String limpiarSeparador(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }
}
