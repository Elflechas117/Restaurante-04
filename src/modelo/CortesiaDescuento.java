// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Subclase de MovimientoComanda (Herencia Nivel 1): Cortesia o descuento aplicado a la comanda.
 * Resta el monto del saldo pendiente de la comanda origen (requiere saldo suficiente).
 */
public class CortesiaDescuento extends MovimientoComanda {
    private final String motivo;

    public CortesiaDescuento(String idMovimiento, String fechaHora, double monto,
                             String folioComandaOrigen, String motivo) {
        super(idMovimiento, fechaHora, monto, folioComandaOrigen);
        if (monto <= 0.0) {
            throw new IllegalArgumentException("El monto de cortesia/descuento debe ser mayor a $0.00.");
        }
        this.motivo = (motivo == null || motivo.trim().isEmpty())
                ? "Cortesia del restaurante"
                : motivo.trim();
    }

    public String getMotivo() {
        return motivo;
    }

    @Override
    public String getTipoMovimiento() {
        return "CORTESIA";
    }

    @Override
    public String getDetalle() {
        return "Motivo: " + motivo;
    }
}
