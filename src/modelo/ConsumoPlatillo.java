// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Subclase de MovimientoComanda (Herencia Nivel 1): Consumo de platillo o bebida.
 * Suma el monto al saldo pendiente de la comanda origen.
 */
public class ConsumoPlatillo extends MovimientoComanda {
    private final String platillo;
    private final int cantidad;

    public ConsumoPlatillo(String idMovimiento, String fechaHora, double monto,
                           String folioComandaOrigen, String platillo, int cantidad) {
        super(idMovimiento, fechaHora, monto, folioComandaOrigen);
        if (monto <= 0.0) {
            throw new IllegalArgumentException("El monto de un consumo debe ser mayor a $0.00.");
        }
        if (platillo == null || platillo.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del platillo es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de platillos debe ser mayor a cero.");
        }
        this.platillo = platillo.trim();
        this.cantidad = cantidad;
    }

    public String getPlatillo() {
        return platillo;
    }

    public int getCantidad() {
        return cantidad;
    }

    @Override
    public String getTipoMovimiento() {
        return "CONSUMO";
    }

    @Override
    public String getDetalle() {
        return cantidad + "x " + platillo;
    }
}
