// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Comanda / Cuenta de Mesa.
 * Ordenada numericamente por folio unico de 10 digitos.
 * Enlace obligatorio: Cliente (curpCliente) -> Comanda <- Empleado (rfcEmpleado).
 */
public class Comanda implements Comparable<Comanda> {
    public static final String ESTADO_ABIERTA = "Abierta";
    public static final String ESTADO_PAGADA = "Pagada";
    public static final String ESTADO_CERRADA = "Cerrada";

    private final String folio;
    private final String curpCliente;
    private String rfcEmpleado;
    private int mesaAsignada;
    private String estado;
    private double saldoPendiente;
    private String fechaApertura;

    public Comanda(String folio, String curpCliente, String rfcEmpleado, int mesaAsignada,
                   String estado, double saldoPendiente, String fechaApertura) {
        if (folio == null || !folio.matches("\\d{10}")) {
            throw new IllegalArgumentException("El folio de comanda debe tener exactamente 10 digitos numericos.");
        }
        if (curpCliente == null || curpCliente.trim().isEmpty()) {
            throw new IllegalArgumentException("La CURP del cliente propietario es obligatoria.");
        }
        if (rfcEmpleado == null || rfcEmpleado.trim().isEmpty()) {
            throw new IllegalArgumentException("El RFC del empleado responsable es obligatorio.");
        }
        this.folio = folio;
        this.curpCliente = curpCliente.trim().toUpperCase();
        this.rfcEmpleado = rfcEmpleado.trim().toUpperCase();
        setMesaAsignada(mesaAsignada);
        setEstado(estado);
        setSaldoPendiente(saldoPendiente);
        this.fechaApertura = (fechaApertura == null || fechaApertura.trim().isEmpty()) ? "N/A" : fechaApertura.trim();
    }

    public String getFolio() {
        return folio;
    }

    public String getCurpCliente() {
        return curpCliente;
    }

    public String getRfcEmpleado() {
        return rfcEmpleado;
    }

    public void setRfcEmpleado(String rfcEmpleado) {
        if (rfcEmpleado == null || rfcEmpleado.trim().isEmpty()) {
            throw new IllegalArgumentException("El RFC del empleado es obligatorio.");
        }
        this.rfcEmpleado = rfcEmpleado.trim().toUpperCase();
    }

    public int getMesaAsignada() {
        return mesaAsignada;
    }

    public void setMesaAsignada(int mesaAsignada) {
        if (mesaAsignada <= 0) {
            throw new IllegalArgumentException("El numero de mesa debe ser mayor a cero.");
        }
        this.mesaAsignada = mesaAsignada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado.trim();
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(double saldoPendiente) {
        if (Double.isNaN(saldoPendiente) || Double.isInfinite(saldoPendiente) || saldoPendiente < -0.0001) {
            throw new IllegalArgumentException("El saldo pendiente no puede ser negativo.");
        }
        // Evitar -0.0 o residuos de punto flotante
        this.saldoPendiente = Math.round(Math.max(0.0, saldoPendiente) * 100.0) / 100.0;
    }

    public String getFechaApertura() {
        return fechaApertura;
    }

    public void sumarSaldo(double monto) {
        setSaldoPendiente(this.saldoPendiente + monto);
    }

    public void restarSaldo(double monto) {
        if (monto > this.saldoPendiente + 0.0001) {
            throw new IllegalArgumentException("Saldo insuficiente en comanda " + folio
                    + " (saldo actual: $" + String.format("%.2f", saldoPendiente) + ").");
        }
        setSaldoPendiente(this.saldoPendiente - monto);
    }

    @Override
    public int compareTo(Comanda otra) {
        long f1 = Long.parseLong(this.folio);
        long f2 = Long.parseLong(otra.folio);
        return Long.compare(f1, f2);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Comanda otra = (Comanda) obj;
        return this.folio.equals(otra.folio);
    }

    @Override
    public int hashCode() {
        return folio.hashCode();
    }

    @Override
    public String toString() {
        return "Folio: " + folio + " | Mesa: " + mesaAsignada + " | Estado: " + estado
                + " | Saldo: $" + String.format("%.2f", saldoPendiente)
                + " | Cliente: " + curpCliente + " | Mesero: " + rfcEmpleado;
    }
}
