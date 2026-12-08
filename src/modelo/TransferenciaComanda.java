// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Subclase de MovimientoComanda (Herencia Nivel 1): Transferencia o division de cuenta entre comandas.
 * Resta el monto de folioComandaOrigen y lo suma a folioComandaDestino.
 * Alimenta las aristas dirigidas ponderadas del Grafo de Transferencias.
 */
public class TransferenciaComanda extends MovimientoComanda {
    private final String folioComandaDestino;
    private final String concepto;

    public TransferenciaComanda(String idMovimiento, String fechaHora, double monto,
                                String folioComandaOrigen, String folioComandaDestino, String concepto) {
        super(idMovimiento, fechaHora, monto, folioComandaOrigen);
        if (monto <= 0.0) {
            throw new IllegalArgumentException("El monto a transferir debe ser mayor a $0.00.");
        }
        if (folioComandaDestino == null || !folioComandaDestino.matches("\\d{10}")) {
            throw new IllegalArgumentException("El folio de comanda destino debe tener 10 digitos.");
        }
        if (folioComandaOrigen.equals(folioComandaDestino)) {
            throw new IllegalArgumentException("La comanda destino debe ser distinta a la comanda origen.");
        }
        this.folioComandaDestino = folioComandaDestino.trim();
        this.concepto = (concepto == null || concepto.trim().isEmpty())
                ? "Division de cuenta"
                : concepto.trim();
    }

    public String getFolioComandaDestino() {
        return folioComandaDestino;
    }

    public String getConcepto() {
        return concepto;
    }

    @Override
    public String getTipoMovimiento() {
        return "TRANSFERENCIA";
    }

    @Override
    public String getDetalle() {
        return "Destino: " + folioComandaDestino + " (" + concepto + ")";
    }
}
