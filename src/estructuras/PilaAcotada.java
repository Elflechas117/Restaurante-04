// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package estructuras;

/**
 * Pila Dinamica LIFO generica acotada (ej. maximo 10 elementos para desercion/cancelacion).
 * Al recibir un elemento cuando ya esta llena, descarta automaticamente el mas antiguo en la base.
 * @param <T> Tipo almacenado en la pila.
 */
public class PilaAcotada<T> {
    private Nodo<T> tope;
    private Nodo<T> base;
    private int tamano;
    private final int capacidadMaxima;

    public PilaAcotada(int capacidadMaxima) {
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException("La capacidad maxima debe ser mayor a cero.");
        }
        this.capacidadMaxima = capacidadMaxima;
        this.tope = null;
        this.base = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int getTamano() {
        return tamano;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public Nodo<T> getTopeNodo() {
        return tope;
    }

    /**
     * Apila un nuevo elemento en el tope. Si se excede la capacidad maxima,
     * descarta el elemento mas antiguo ubicado en la base.
     * @return El elemento descartado de la base si ocurrio desplazamiento, o null.
     */
    public T push(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("No se puede apilar un elemento nulo.");
        }
        T descartado = null;
        if (tamano >= capacidadMaxima) {
            descartado = descartarBase();
        }
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            tope = nuevo;
            base = nuevo;
        } else {
            nuevo.setSiguiente(tope);
            tope.setAnterior(nuevo);
            tope = nuevo;
        }
        tamano++;
        return descartado;
    }

    private T descartarBase() {
        if (estaVacia()) {
            return null;
        }
        Nodo<T> viejo = base;
        T dato = viejo.getDato();
        if (tamano == 1) {
            tope = null;
            base = null;
            tamano = 0;
        } else {
            base = viejo.getAnterior();
            base.setSiguiente(null);
            viejo.setAnterior(null);
            tamano--;
        }
        return dato;
    }

    /**
     * Retira y devuelve el elemento del tope (LIFO).
     */
    public T pop() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila de desercion esta vacia.");
        }
        Nodo<T> viejo = tope;
        T dato = viejo.getDato();
        if (tamano == 1) {
            tope = null;
            base = null;
            tamano = 0;
        } else {
            tope = viejo.getSiguiente();
            tope.setAnterior(null);
            viejo.setSiguiente(null);
            tamano--;
        }
        return dato;
    }

    /**
     * Consulta el elemento del tope sin retirarlo.
     */
    public T peek() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila de desercion esta vacia.");
        }
        return tope.getDato();
    }

    /**
     * Elimina un nodo especifico de la pila (para sincronizacion si se elimina un movimiento desde la lista).
     */
    public boolean eliminarPorPredicado(ListaCircularOrdenada.Predicado<T> predicado) {
        Nodo<T> aux = tope;
        while (aux != null) {
            if (predicado.cumple(aux.getDato())) {
                if (aux == tope) {
                    pop();
                } else if (aux == base) {
                    descartarBase();
                } else {
                    Nodo<T> arriba = aux.getAnterior();
                    Nodo<T> abajo = aux.getSiguiente();
                    arriba.setSiguiente(abajo);
                    abajo.setAnterior(arriba);
                    aux.setAnterior(null);
                    aux.setSiguiente(null);
                    tamano--;
                }
                return true;
            }
            aux = aux.getSiguiente();
        }
        return false;
    }

    public void vaciar() {
        while (!estaVacia()) {
            pop();
        }
    }
}
