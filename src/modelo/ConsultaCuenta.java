// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Subclase de MovimientoComanda (Herencia Nivel 1): Consulta de cuenta / saldo.
 * No altera el saldo de la comanda (monto = 0.0).
 */
public class ConsultaCuenta extends MovimientoComanda {
    private final String observacion;

    public ConsultaCuenta(String idMovimiento, String fechaHora, String folioComandaOrigen, String observacion) {
        super(idMovimiento, fechaHora, 0.0, folioComandaOrigen);
        this.observacion = (observacion == null || observacion.trim().isEmpty())
                ? "Revision de cuenta solicitada"
                : observacion.trim();
    }

    public String getObservacion() {
        return observacion;
    }

    @Override
    public String getTipoMovimiento() {
        return "CONSULTA";
    }

    @Override
    public String getDetalle() {
        return observacion;
    }
}
