// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package modelo;

/**
 * Turno de espera en la Fila Dinamica de Prioridad de Recepcion.
 */
public class TurnoRecepcion {
    private final int numeroTurno;
    private final Cliente cliente;
    private final int personas;
    private final String horaLlegada;

    public TurnoRecepcion(int numeroTurno, Cliente cliente, int personas, String horaLlegada) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente del turno no puede ser nulo.");
        }
        if (personas <= 0) {
            throw new IllegalArgumentException("El numero de personas debe ser mayor a cero.");
        }
        this.numeroTurno = numeroTurno;
        this.cliente = cliente;
        this.personas = personas;
        this.horaLlegada = horaLlegada;
    }

    public int getNumeroTurno() {
        return numeroTurno;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public int getPersonas() {
        return personas;
    }

    public String getHoraLlegada() {
        return horaLlegada;
    }

    public int getPrioridad() {
        return cliente.getNivelPrioridad();
    }

    @Override
    public String toString() {
        return "Turno #" + numeroTurno + " | P" + getPrioridad() + " (" + cliente.getTipoCliente() + ") | "
                + cliente.getNombreCompleto() + " [" + cliente.getCurp() + "] | "
                + personas + " pers. | " + horaLlegada;
    }
}
