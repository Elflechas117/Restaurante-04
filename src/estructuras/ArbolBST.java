// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package estructuras;

/**
 * Arbol Binario de Busqueda (BST) generico construido desde cero con nodos propios.
 * Soporta insercion, busqueda, eliminacion y recorridos Inorden, Preorden y Postorden.
 * @param <T> Tipo comparable almacenado en el arbol.
 */
public class ArbolBST<T extends Comparable<T>> {
    private NodoArbol<T> raiz;
    private int tamano;

    public ArbolBST() {
        this.raiz = null;
        this.tamano = 0;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public int getTamano() {
        return tamano;
    }

    public NodoArbol<T> getRaiz() {
        return raiz;
    }

    public void insertar(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El dato a insertar en el arbol no puede ser nulo.");
        }
        if (buscar(dato) != null) {
            throw new IllegalArgumentException("Clave duplicada en el arbol BST.");
        }
        raiz = insertarRec(raiz, dato);
        tamano++;
    }

    private NodoArbol<T> insertarRec(NodoArbol<T> nodo, T dato) {
        if (nodo == null) {
            return new NodoArbol<>(dato);
        }
        if (dato.compareTo(nodo.getDato()) < 0) {
            nodo.setIzquierdo(insertarRec(nodo.getIzquierdo(), dato));
        } else {
            nodo.setDerecho(insertarRec(nodo.getDerecho(), dato));
        }
        return nodo;
    }

    public T buscar(T criterio) {
        if (criterio == null) {
            return null;
        }
        NodoArbol<T> aux = raiz;
        while (aux != null) {
            int cmp = criterio.compareTo(aux.getDato());
            if (cmp == 0) {
                return aux.getDato();
            }
            aux = (cmp < 0) ? aux.getIzquierdo() : aux.getDerecho();
        }
        return null;
    }

    public boolean eliminar(T criterio) {
        if (estaVacio() || criterio == null || buscar(criterio) == null) {
            return false;
        }
        raiz = eliminarRec(raiz, criterio);
        tamano--;
        return true;
    }

    private NodoArbol<T> eliminarRec(NodoArbol<T> nodo, T criterio) {
        if (nodo == null) {
            return null;
        }
        int cmp = criterio.compareTo(nodo.getDato());
        if (cmp < 0) {
            nodo.setIzquierdo(eliminarRec(nodo.getIzquierdo(), criterio));
        } else if (cmp > 0) {
            nodo.setDerecho(eliminarRec(nodo.getDerecho(), criterio));
        } else {
            if (nodo.getIzquierdo() == null) {
                return nodo.getDerecho();
            }
            if (nodo.getDerecho() == null) {
                return nodo.getIzquierdo();
            }
            NodoArbol<T> sucesor = nodo.getDerecho();
            while (sucesor.getIzquierdo() != null) {
                sucesor = sucesor.getIzquierdo();
            }
            nodo.setDato(sucesor.getDato());
            nodo.setDerecho(eliminarRec(nodo.getDerecho(), sucesor.getDato()));
        }
        return nodo;
    }

    public String recorridoInOrden() {
        if (estaVacio()) {
            return "(Arbol BST vacio)";
        }
        StringBuilder sb = new StringBuilder();
        inOrdenRec(raiz, sb);
        return sb.toString().trim();
    }

    private void inOrdenRec(NodoArbol<T> nodo, StringBuilder sb) {
        if (nodo == null) {
            return;
        }
        inOrdenRec(nodo.getIzquierdo(), sb);
        sb.append(nodo.getDato().toString()).append("\n");
        inOrdenRec(nodo.getDerecho(), sb);
    }

    public String recorridoPreOrden() {
        if (estaVacio()) {
            return "(Arbol BST vacio)";
        }
        StringBuilder sb = new StringBuilder();
        preOrdenRec(raiz, sb);
        return sb.toString().trim();
    }

    private void preOrdenRec(NodoArbol<T> nodo, StringBuilder sb) {
        if (nodo == null) {
            return;
        }
        sb.append(nodo.getDato().toString()).append("\n");
        preOrdenRec(nodo.getIzquierdo(), sb);
        preOrdenRec(nodo.getDerecho(), sb);
    }

    public String recorridoPostOrden() {
        if (estaVacio()) {
            return "(Arbol BST vacio)";
        }
        StringBuilder sb = new StringBuilder();
        postOrdenRec(raiz, sb);
        return sb.toString().trim();
    }

    private void postOrdenRec(NodoArbol<T> nodo, StringBuilder sb) {
        if (nodo == null) {
            return;
        }
        postOrdenRec(nodo.getIzquierdo(), sb);
        postOrdenRec(nodo.getDerecho(), sb);
        sb.append(nodo.getDato().toString()).append("\n");
    }

    public int profundidad() {
        return profundidadRec(raiz);
    }

    private int profundidadRec(NodoArbol<T> nodo) {
        if (nodo == null) {
            return 0;
        }
        int izq = profundidadRec(nodo.getIzquierdo());
        int der = profundidadRec(nodo.getDerecho());
        return 1 + (izq > der ? izq : der);
    }

    public void vaciar() {
        destruirRec(raiz);
        raiz = null;
        tamano = 0;
    }

    private void destruirRec(NodoArbol<T> nodo) {
        if (nodo == null) {
            return;
        }
        destruirRec(nodo.getIzquierdo());
        destruirRec(nodo.getDerecho());
        nodo.setIzquierdo(null);
        nodo.setDerecho(null);
        nodo.setDato(null);
    }
}
