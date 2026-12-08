// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package estructuras;

/**
 * Grafo Dirigido y Ponderado generico construido desde cero con listas dinamicas
 * propias de vertices y aristas (cero java.util.*).
 * Soporta recorridos BFS (usando ColaSimple propia) y DFS (usando PilaAcotada/nodos propios).
 * @param <T> Tipo del identificador o dato del vertice.
 */
public class GrafoDirigido<T> {

    public static class NodoArista<E> {
        private final NodoVertice<E> destino;
        private double peso;
        private int cantidadTransferencias;
        private NodoArista<E> siguiente;

        public NodoArista(NodoVertice<E> destino, double peso) {
            this.destino = destino;
            this.peso = peso;
            this.cantidadTransferencias = 1;
            this.siguiente = null;
        }

        public NodoVertice<E> getDestino() {
            return destino;
        }

        public double getPeso() {
            return peso;
        }

        public void sumarPeso(double extra) {
            this.peso += extra;
            this.cantidadTransferencias++;
        }

        public int getCantidadTransferencias() {
            return cantidadTransferencias;
        }

        public NodoArista<E> getSiguiente() {
            return siguiente;
        }

        public void setSiguiente(NodoArista<E> siguiente) {
            this.siguiente = siguiente;
        }
    }

    public static class NodoVertice<E> {
        private final E dato;
        private NodoArista<E> primeraArista;
        private NodoVertice<E> siguiente;
        private boolean visitado;

        public NodoVertice(E dato) {
            this.dato = dato;
            this.primeraArista = null;
            this.siguiente = null;
            this.visitado = false;
        }

        public E getDato() {
            return dato;
        }

        public NodoArista<E> getPrimeraArista() {
            return primeraArista;
        }

        public void setPrimeraArista(NodoArista<E> primeraArista) {
            this.primeraArista = primeraArista;
        }

        public NodoVertice<E> getSiguiente() {
            return siguiente;
        }

        public void setSiguiente(NodoVertice<E> siguiente) {
            this.siguiente = siguiente;
        }

        public boolean isVisitado() {
            return visitado;
        }

        public void setVisitado(boolean visitado) {
            this.visitado = visitado;
        }
    }

    private NodoVertice<T> primerVertice;
    private int numVertices;
    private int numAristas;

    public GrafoDirigido() {
        this.primerVertice = null;
        this.numVertices = 0;
        this.numAristas = 0;
    }

    public boolean estaVacio() {
        return primerVertice == null;
    }

    public int getNumVertices() {
        return numVertices;
    }

    public int getNumAristas() {
        return numAristas;
    }

    public NodoVertice<T> getPrimerVertice() {
        return primerVertice;
    }

    public NodoVertice<T> buscarVertice(T dato) {
        if (dato == null) {
            return null;
        }
        NodoVertice<T> aux = primerVertice;
        while (aux != null) {
            if (aux.getDato().equals(dato)) {
                return aux;
            }
            aux = aux.getSiguiente();
        }
        return null;
    }

    public NodoVertice<T> agregarVertice(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El vertice no puede ser nulo.");
        }
        NodoVertice<T> existente = buscarVertice(dato);
        if (existente != null) {
            return existente;
        }
        NodoVertice<T> nuevo = new NodoVertice<>(dato);
        if (primerVertice == null) {
            primerVertice = nuevo;
        } else {
            NodoVertice<T> aux = primerVertice;
            while (aux.getSiguiente() != null) {
                aux = aux.getSiguiente();
            }
            aux.setSiguiente(nuevo);
        }
        numVertices++;
        return nuevo;
    }

    /**
     * Agrega una arista dirigida y ponderada origen -> destino.
     * Si la arista ya existia entre el mismo par, acumula el monto transferido.
     */
    public void agregarArista(T origen, T destino, double peso) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("Origen y destino son obligatorios.");
        }
        if (origen.equals(destino)) {
            throw new IllegalArgumentException("La comanda origen y destino deben ser distintas.");
        }
        NodoVertice<T> vOrigen = agregarVertice(origen);
        NodoVertice<T> vDestino = agregarVertice(destino);

        NodoArista<T> arista = vOrigen.getPrimeraArista();
        while (arista != null) {
            if (arista.getDestino() == vDestino) {
                arista.sumarPeso(peso);
                return;
            }
            arista = arista.getSiguiente();
        }

        NodoArista<T> nueva = new NodoArista<>(vDestino, peso);
        if (vOrigen.getPrimeraArista() == null) {
            vOrigen.setPrimeraArista(nueva);
        } else {
            NodoArista<T> aux = vOrigen.getPrimeraArista();
            while (aux.getSiguiente() != null) {
                aux = aux.getSiguiente();
            }
            aux.setSiguiente(nueva);
        }
        numAristas++;
    }

    private void reiniciarVisitados() {
        NodoVertice<T> aux = primerVertice;
        while (aux != null) {
            aux.setVisitado(false);
            aux = aux.getSiguiente();
        }
    }

    /**
     * Recorrido en Anchura (BFS) desde un vertice origen usando ColaSimple dinamica propia.
     */
    public String recorridoBFS(T origen) {
        if (estaVacio()) {
            return "(Grafo vacio: no hay transferencias registradas)";
        }
        NodoVertice<T> inicio = buscarVertice(origen);
        if (inicio == null) {
            return "El vertice " + origen + " no existe en el grafo de transferencias.";
        }
        reiniciarVisitados();
        ColaSimple<NodoVertice<T>> cola = new ColaSimple<>();
        StringBuilder sb = new StringBuilder("BFS desde " + origen + ": ");

        inicio.setVisitado(true);
        cola.encolar(inicio);
        boolean primero = true;

        while (!cola.estaVacia()) {
            NodoVertice<T> actual = cola.desencolar();
            if (!primero) {
                sb.append(" -> ");
            }
            sb.append(actual.getDato());
            primero = false;

            NodoArista<T> arista = actual.getPrimeraArista();
            while (arista != null) {
                NodoVertice<T> vecino = arista.getDestino();
                if (!vecino.isVisitado()) {
                    vecino.setVisitado(true);
                    cola.encolar(vecino);
                }
                arista = arista.getSiguiente();
            }
        }
        return sb.toString();
    }

    /**
     * Recorrido en Profundidad (DFS) desde un vertice origen.
     */
    public String recorridoDFS(T origen) {
        if (estaVacio()) {
            return "(Grafo vacio: no hay transferencias registradas)";
        }
        NodoVertice<T> inicio = buscarVertice(origen);
        if (inicio == null) {
            return "El vertice " + origen + " no existe en el grafo de transferencias.";
        }
        reiniciarVisitados();
        StringBuilder sb = new StringBuilder("DFS desde " + origen + ": ");
        boolean[] esPrimero = { true };
        dfsRec(inicio, sb, esPrimero);
        return sb.toString();
    }

    private void dfsRec(NodoVertice<T> actual, StringBuilder sb, boolean[] esPrimero) {
        actual.setVisitado(true);
        if (!esPrimero[0]) {
            sb.append(" -> ");
        }
        sb.append(actual.getDato());
        esPrimero[0] = false;

        NodoArista<T> arista = actual.getPrimeraArista();
        while (arista != null) {
            NodoVertice<T> vecino = arista.getDestino();
            if (!vecino.isVisitado()) {
                dfsRec(vecino, sb, esPrimero);
            }
            arista = arista.getSiguiente();
        }
    }

    public void vaciar() {
        NodoVertice<T> v = primerVertice;
        while (v != null) {
            NodoArista<T> a = v.getPrimeraArista();
            while (a != null) {
                NodoArista<T> sigA = a.getSiguiente();
                a.setSiguiente(null);
                a = sigA;
            }
            v.setPrimeraArista(null);
            NodoVertice<T> sigV = v.getSiguiente();
            v.setSiguiente(null);
            v = sigV;
        }
        primerVertice = null;
        numVertices = 0;
        numAristas = 0;
    }
}
