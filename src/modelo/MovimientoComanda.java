// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Clase base de la segunda Jerarquia de Herencia (Nivel 1): MovimientoComanda.
 * Subclases: ConsumoPlatillo, ConsultaCuenta, CortesiaDescuento y TransferenciaComanda.
 * Se ordena cronologicamente por fechaHora (ISO yyyy-MM-dd HH:mm:ss) y desempate por idMovimiento.
 */
public abstract class MovimientoComanda implements Comparable<MovimientoComanda> {
    private final String idMovimiento;
    private final String fechaHora;
    private final double monto;
    private final String folioComandaOrigen;

    public MovimientoComanda(String idMovimiento, String fechaHora, double monto, String folioComandaOrigen) {
        if (idMovimiento == null || idMovimiento.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID de movimiento es obligatorio.");
        }
        if (fechaHora == null || fechaHora.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha y hora del movimiento son obligatorias.");
        }
        if (Double.isNaN(monto) || Double.isInfinite(monto) || monto < 0.0) {
            throw new IllegalArgumentException("El monto debe ser numerico y no negativo.");
        }
        if (folioComandaOrigen == null || !folioComandaOrigen.matches("\\d{10}")) {
            throw new IllegalArgumentException("El folio de comanda origen debe tener 10 digitos.");
        }
        this.idMovimiento = idMovimiento.trim();
        this.fechaHora = fechaHora.trim();
        this.monto = Math.round(monto * 100.0) / 100.0;
        this.folioComandaOrigen = folioComandaOrigen.trim();
    }

    public abstract String getTipoMovimiento();

    public abstract String getDetalle();

    public String getIdMovimiento() {
        return idMovimiento;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public double getMonto() {
        return monto;
    }

    public String getFolioComandaOrigen() {
        return folioComandaOrigen;
    }

    @Override
    public int compareTo(MovimientoComanda otro) {
        int cmpFecha = this.fechaHora.compareTo(otro.fechaHora);
        if (cmpFecha != 0) {
            return cmpFecha;
        }
        return this.idMovimiento.compareTo(otro.idMovimiento);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof MovimientoComanda)) {
            return false;
        }
        MovimientoComanda otro = (MovimientoComanda) obj;
        return this.idMovimiento.equals(otro.idMovimiento);
    }

    @Override
    public int hashCode() {
        return idMovimiento.hashCode();
    }

    @Override
    public String toString() {
        return "[" + idMovimiento + "] " + fechaHora + " | " + getTipoMovimiento()
                + " | Origen: " + folioComandaOrigen
                + " | Monto: $" + String.format("%.2f", monto)
                + " | " + getDetalle();
    }
}
