// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package estructuras;

/**
 * Cola dinamica FIFO generica propia (usada para recorridos BFS en el grafo sin java.util).
 * @param <T> Tipo almacenado.
 */
public class ColaSimple<T> {
    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamano;

    public ColaSimple() {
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

    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.setSiguiente(nuevo);
            fin = nuevo;
        }
        tamano++;
    }

    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola esta vacia.");
        }
        Nodo<T> viejo = frente;
        T dato = viejo.getDato();
        frente = viejo.getSiguiente();
        viejo.setSiguiente(null);
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return dato;
    }
}
