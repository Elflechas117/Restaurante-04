// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package estructuras;

/**
 * Lista Dinamica Circular Ordenada generica basada en nodos propios.
 * Mantiene el orden ascendente segun Comparable y conserva el enlace circular (ultimo -> primero y primero -> ultimo).
 * No permite claves duplicadas (compareTo == 0) salvo que se indique explicitamente.
 * @param <T> Tipo comparable almacenado en los nodos.
 */
public class ListaCircularOrdenada<T extends Comparable<T>> {
    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private Nodo<T> actual;
    private int tamano;
    private final boolean permitirDuplicados;

    public ListaCircularOrdenada() {
        this(false);
    }

    public ListaCircularOrdenada(boolean permitirDuplicados) {
        this.primero = null;
        this.ultimo = null;
        this.actual = null;
        this.tamano = 0;
        this.permitirDuplicados = permitirDuplicados;
    }

    public boolean estaVacia() {
        return primero == null;
    }

    public int getTamano() {
        return tamano;
    }

    public Nodo<T> getPrimero() {
        return primero;
    }

    public Nodo<T> getUltimo() {
        return ultimo;
    }

    public Nodo<T> getNodoActual() {
        return actual;
    }

    /**
     * Inserta un elemento manteniendo el orden y la circularidad del anillo.
     */
    public void insertarOrdenado(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El dato a insertar no puede ser nulo.");
        }
        Nodo<T> nuevo = new Nodo<>(dato);

        if (estaVacia()) {
            nuevo.setSiguiente(nuevo);
            nuevo.setAnterior(nuevo);
            primero = nuevo;
            ultimo = nuevo;
            actual = nuevo;
            tamano = 1;
            return;
        }

        int cmpPrimero = dato.compareTo(primero.getDato());
        if (cmpPrimero == 0 && !permitirDuplicados) {
            throw new IllegalArgumentException("Registro duplicado: ya existe un elemento con esa clave.");
        }
        if (cmpPrimero < 0) {
            // Insertar antes de primero
            nuevo.setSiguiente(primero);
            nuevo.setAnterior(ultimo);
            ultimo.setSiguiente(nuevo);
            primero.setAnterior(nuevo);
            primero = nuevo;
            tamano++;
            return;
        }

        int cmpUltimo = dato.compareTo(ultimo.getDato());
        if (cmpUltimo == 0 && !permitirDuplicados) {
            throw new IllegalArgumentException("Registro duplicado: ya existe un elemento con esa clave.");
        }
        if (cmpUltimo > 0 || (cmpUltimo == 0 && permitirDuplicados)) {
            // Insertar despues de ultimo
            nuevo.setAnterior(ultimo);
            nuevo.setSiguiente(primero);
            ultimo.setSiguiente(nuevo);
            primero.setAnterior(nuevo);
            ultimo = nuevo;
            tamano++;
            return;
        }

        // Insertar en posicion intermedia
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            int cmp = dato.compareTo(aux.getDato());
            if (cmp == 0 && !permitirDuplicados) {
                throw new IllegalArgumentException("Registro duplicado: ya existe un elemento con esa clave.");
            }
            if (cmp < 0) {
                Nodo<T> previo = aux.getAnterior();
                nuevo.setAnterior(previo);
                nuevo.setSiguiente(aux);
                previo.setSiguiente(nuevo);
                aux.setAnterior(nuevo);
                tamano++;
                return;
            }
            aux = aux.getSiguiente();
        }
    }

    /**
     * Busca un elemento usando una referencia de comparacion (compareTo == 0).
     */
    public T buscar(T criterio) {
        if (estaVacia() || criterio == null) {
            return null;
        }
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            int cmp = aux.getDato().compareTo(criterio);
            if (cmp == 0) {
                actual = aux;
                return aux.getDato();
            }
            if (cmp > 0) {
                // Al estar ordenada, si superamos el criterio ya no existe
                return null;
            }
            aux = aux.getSiguiente();
        }
        return null;
    }

    /**
     * Busca el primer nodo que cumpla una condicion generica (sin java.util).
     */
    public T buscarPorPredicado(Predicado<T> predicado) {
        if (estaVacia() || predicado == null) {
            return null;
        }
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            if (predicado.cumple(aux.getDato())) {
                actual = aux;
                return aux.getDato();
            }
            aux = aux.getSiguiente();
        }
        return null;
    }

    /**
     * Elimina el nodo que coincide con el criterio (compareTo == 0) reajustando punteros circulares.
     */
    public T eliminar(T criterio) {
        if (estaVacia()) {
            throw new IllegalStateException("La lista circular esta vacia.");
        }
        if (criterio == null) {
            throw new IllegalArgumentException("El criterio de eliminacion no puede ser nulo.");
        }
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            if (aux.getDato().compareTo(criterio) == 0) {
                return desvincularNodo(aux);
            }
            aux = aux.getSiguiente();
        }
        return null;
    }

    /**
     * Elimina el primer nodo que cumpla un predicado reajustando punteros circulares.
     */
    public T eliminarPorPredicado(Predicado<T> predicado) {
        if (estaVacia()) {
            throw new IllegalStateException("La lista circular esta vacia.");
        }
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            if (predicado.cumple(aux.getDato())) {
                return desvincularNodo(aux);
            }
            aux = aux.getSiguiente();
        }
        return null;
    }

    private T desvincularNodo(Nodo<T> objetivo) {
        T dato = objetivo.getDato();
        if (tamano == 1) {
            primero = null;
            ultimo = null;
            actual = null;
            tamano = 0;
        } else {
            Nodo<T> prev = objetivo.getAnterior();
            Nodo<T> sig = objetivo.getSiguiente();
            prev.setSiguiente(sig);
            sig.setAnterior(prev);
            if (objetivo == primero) {
                primero = sig;
            }
            if (objetivo == ultimo) {
                ultimo = prev;
            }
            if (actual == objetivo) {
                actual = sig;
            }
            tamano--;
        }
        objetivo.setSiguiente(null);
        objetivo.setAnterior(null);
        return dato;
    }

    public T obtenerPorPosicion(int pos) {
        if (estaVacia()) {
            throw new IllegalStateException("La lista circular esta vacia.");
        }
        if (pos < 0 || pos >= tamano) {
            throw new IndexOutOfBoundsException("Posicion fuera de rango: " + pos);
        }
        Nodo<T> aux = primero;
        for (int i = 0; i < pos; i++) {
            aux = aux.getSiguiente();
        }
        return aux.getDato();
    }

    public T getActual() {
        if (estaVacia()) {
            throw new IllegalStateException("La lista circular esta vacia.");
        }
        if (actual == null) {
            actual = primero;
        }
        return actual.getDato();
    }

    public int getIndiceActual() {
        if (estaVacia() || actual == null) {
            return -1;
        }
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            if (aux == actual) {
                return i;
            }
            aux = aux.getSiguiente();
        }
        return -1;
    }

    /**
     * Navegacion ciclica hacia adelante: desde ultimo salta automaticamente a primero.
     */
    public T navegarSiguiente() {
        if (estaVacia()) {
            throw new IllegalStateException("La lista circular esta vacia; no es posible navegar.");
        }
        actual = (actual == null) ? primero : actual.getSiguiente();
        return actual.getDato();
    }

    /**
     * Navegacion ciclica hacia atras: desde primero salta automaticamente a ultimo.
     */
    public T navegarAnterior() {
        if (estaVacia()) {
            throw new IllegalStateException("La lista circular esta vacia; no es posible navegar.");
        }
        actual = (actual == null) ? ultimo : actual.getAnterior();
        return actual.getDato();
    }

    /**
     * Recorre una vuelta completa del anillo sin caer en ciclos infinitos.
     */
    public String recorrerCicloCompleto() {
        if (estaVacia()) {
            return "(Lista circular vacia)";
        }
        StringBuilder sb = new StringBuilder();
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            sb.append("[").append(i).append("] ").append(aux.getDato().toString()).append("\n");
            aux = aux.getSiguiente();
        }
        sb.append("Enlace circular: ultimo -> primero (")
          .append(ultimo.getSiguiente() == primero ? "VERIFICADO" : "ROTO").append(")");
        return sb.toString();
    }

    /**
     * Valida la integridad de todos los punteros del anillo circular.
     */
    public boolean verificarCircularidad() {
        if (estaVacia()) {
            return tamano == 0 && ultimo == null && actual == null;
        }
        if (ultimo.getSiguiente() != primero || primero.getAnterior() != ultimo) {
            return false;
        }
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            if (aux.getSiguiente() == null || aux.getAnterior() == null) {
                return false;
            }
            if (aux.getSiguiente().getAnterior() != aux) {
                return false;
            }
            aux = aux.getSiguiente();
        }
        return aux == primero;
    }

    public void vaciar() {
        Nodo<T> aux = primero;
        for (int i = 0; i < tamano; i++) {
            Nodo<T> sig = aux.getSiguiente();
            aux.setSiguiente(null);
            aux.setAnterior(null);
            aux = sig;
        }
        primero = null;
        ultimo = null;
        actual = null;
        tamano = 0;
    }

    /**
     * Interfaz funcional propia (sin java.util.function).
     * @param <E> Tipo evaluado.
     */
    public interface Predicado<E> {
        boolean cumple(E elemento);
    }
}
