// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package estructuras;

/**
 * Fila (Cola) Dinamica de Prioridad generica construida desde cero con nodos propios.
 * Prioridad menor numerica = mayor urgencia (1: VIP, 2: Reservacion, 3: General).
 * Conserva orden estricto FIFO dentro de cada nivel de prioridad.
 * @param <T> Tipo almacenado en la fila.
 */
public class FilaPrioridad<T> {

    public static class NodoPrioridad<E> {
        private final E dato;
        private final int prioridad;
        private NodoPrioridad<E> siguiente;

        public NodoPrioridad(E dato, int prioridad) {
            this.dato = dato;
            this.prioridad = prioridad;
            this.siguiente = null;
        }

        public E getDato() {
            return dato;
        }

        public int getPrioridad() {
            return prioridad;
        }

        public NodoPrioridad<E> getSiguiente() {
            return siguiente;
        }

        public void setSiguiente(NodoPrioridad<E> siguiente) {
            this.siguiente = siguiente;
        }
    }

    private NodoPrioridad<T> frente;
    private NodoPrioridad<T> fin;
    private int tamano;

    public FilaPrioridad() {
        this.frente = null;
        this.fin = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int getTamano() {
        return tamano;
    }

    public NodoPrioridad<T> getFrenteNodo() {
        return frente;
    }

    /**
     * Encola respetando prioridad ascendente (1 antes que 2, 2 antes que 3)
     * y FIFO entre elementos de la misma prioridad (se inserta al final de su bloque).
     */
    public void encolar(T dato, int prioridad) {
        if (dato == null) {
            throw new IllegalArgumentException("El dato a encolar no puede ser nulo.");
        }
        NodoPrioridad<T> nuevo = new NodoPrioridad<>(dato, prioridad);

        if (estaVacia()) {
            frente = nuevo;
            fin = nuevo;
            tamano = 1;
            return;
        }

        // Si tiene mayor prioridad (numero menor) que el frente
        if (prioridad < frente.getPrioridad()) {
            nuevo.setSiguiente(frente);
            frente = nuevo;
            tamano++;
            return;
        }

        // Avanzar mientras el siguiente tenga prioridad <= prioridad nueva (conserva FIFO)
        NodoPrioridad<T> aux = frente;
        while (aux.getSiguiente() != null && aux.getSiguiente().getPrioridad() <= prioridad) {
            aux = aux.getSiguiente();
        }
        nuevo.setSiguiente(aux.getSiguiente());
        aux.setSiguiente(nuevo);
        if (nuevo.getSiguiente() == null) {
            fin = nuevo;
        }
        tamano++;
    }

    /**
     * Desencola el elemento al frente de la fila (controla underflow).
     */
    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("Subdesbordamiento (underflow): la fila de recepcion esta vacia.");
        }
        T dato = frente.getDato();
        NodoPrioridad<T> viejo = frente;
        frente = frente.getSiguiente();
        viejo.setSiguiente(null);
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return dato;
    }

    /**
     * Consulta el elemento del frente sin retirarlo (peek).
     */
    public T peek() {
        if (estaVacia()) {
            throw new IllegalStateException("La fila de recepcion esta vacia.");
        }
        return frente.getDato();
    }

    public boolean existe(ListaCircularOrdenada.Predicado<T> predicado) {
        NodoPrioridad<T> aux = frente;
        while (aux != null) {
            if (predicado.cumple(aux.getDato())) {
                return true;
            }
            aux = aux.getSiguiente();
        }
        return false;
    }

    public void vaciar() {
        while (!estaVacia()) {
            desencolar();
        }
    }
}
