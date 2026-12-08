// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Subclase de Persona (Herencia Nivel 1).
 * Clave de ordenamiento alfabetico: CURP.
 */
public class Cliente extends Persona implements Comparable<Cliente> {
    public static final String TIPO_VIP = "VIP / Membresía";
    public static final String TIPO_RESERVACION = "Reservación Confirmada";
    public static final String TIPO_GENERAL = "Comensal General";

    private final String curp;
    private String tipoCliente;
    private String preferenciasAlergias;
    private String fechaRegistro;

    public Cliente(String curp, String nombre, String apellidos, String telefono, String correo,
                   String tipoCliente, String preferenciasAlergias, String fechaRegistro) {
        super(nombre, apellidos, telefono, correo);
        if (curp == null || curp.trim().isEmpty()) {
            throw new IllegalArgumentException("La CURP es obligatoria.");
        }
        this.curp = curp.trim().toUpperCase();
        setTipoCliente(tipoCliente);
        setPreferenciasAlergias(preferenciasAlergias);
        setFechaRegistro(fechaRegistro);
    }

    @Override
    public String getClavePrimaria() {
        return curp;
    }

    public String getCurp() {
        return curp;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(String tipoCliente) {
        if (tipoCliente == null || tipoCliente.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de cliente es obligatorio.");
        }
        this.tipoCliente = tipoCliente.trim();
    }

    /**
     * Devuelve el nivel de prioridad para la Fila Dinamica de Recepcion:
     * 1 = VIP / Membresia, 2 = Reservacion Confirmada, 3 = Comensal General.
     */
    public int getNivelPrioridad() {
        if (TIPO_VIP.equalsIgnoreCase(tipoCliente) || tipoCliente.toUpperCase().startsWith("VIP")) {
            return 1;
        }
        if (TIPO_RESERVACION.equalsIgnoreCase(tipoCliente) || tipoCliente.toUpperCase().startsWith("RESERVA")) {
            return 2;
        }
        return 3;
    }

    public String getPreferenciasAlergias() {
        return preferenciasAlergias;
    }

    public void setPreferenciasAlergias(String preferenciasAlergias) {
        if (preferenciasAlergias == null || preferenciasAlergias.trim().isEmpty()) {
            this.preferenciasAlergias = "Ninguna";
        } else {
            this.preferenciasAlergias = preferenciasAlergias.trim();
        }
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        if (fechaRegistro == null || fechaRegistro.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha de registro es obligatoria.");
        }
        this.fechaRegistro = fechaRegistro.trim();
    }

    @Override
    public int compareTo(Cliente otro) {
        return this.curp.compareToIgnoreCase(otro.curp);
    }

    @Override
    public String toString() {
        return "CURP: " + curp + " | " + super.toString()
                + " | Tipo: " + tipoCliente + " (P" + getNivelPrioridad() + ")"
                + " | Alergias: " + preferenciasAlergias + " | Reg: " + fechaRegistro;
    }
}
