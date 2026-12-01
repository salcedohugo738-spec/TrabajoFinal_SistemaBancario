/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import Nodos.AristaGrafo;
import Nodos.NodoCircular;
import Nodos.NodoSimple;
import Nodos.NodoVerticeGrafo;

/** Grafo generico dirigido y ponderado de transferencias entre cuentas. */
public class GrafoTransacciones<T> {

    private NodoVerticeGrafo<T> vertices;
    private int numVertices;
    private int numAristas;

    public GrafoTransacciones() {
        this.vertices = null;
        this.numVertices = 0;
        this.numAristas = 0;
    }

    public boolean estaVacio() {
        return numVertices == 0;
    }

    public int getNumVertices() {
        return numVertices;
    }

    public int getNumAristas() {
        return numAristas;
    }

    public void limpiar() {
        vertices = null;
        numVertices = 0;
        numAristas = 0;
    }

    public boolean existeVertice(T id) {
        return buscarVertice(id) != null;
    }

    public NodoVerticeGrafo<T> buscarVertice(T id) {
        if (id == null) {
            return null;
        }
        NodoVerticeGrafo<T> p = vertices;
        while (p != null) {
            if (p.getId() != null && p.getId().equals(id)) {
                return p;
            }
            p = p.getSiguiente();
        }
        return null;
    }

    public void agregarVertice(T id) {
        if (id == null || id.toString().trim().isEmpty()) {
            throw new IllegalArgumentException("El vertice no puede estar vacio.");
        }
        if (existeVertice(id)) {
            return;
        }
        NodoVerticeGrafo<T> nuevo = new NodoVerticeGrafo<T>(id);
        if (vertices == null) {
            vertices = nuevo;
        } else {
            NodoVerticeGrafo<T> p = vertices;
            while (p.getSiguiente() != null) {
                p = p.getSiguiente();
            }
            p.setSiguiente(nuevo);
        }
        numVertices++;
    }

    /** Agrega una transferencia; si la arista existe, acumula el peso y la cantidad. */
    public void agregarArista(T origen, T destino, double peso) {
        if (origen == null || destino == null || origen.equals(destino)) {
            throw new IllegalArgumentException("Origen y destino deben ser cuentas distintas.");
        }
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso de la arista debe ser positivo.");
        }
        agregarVertice(origen);
        agregarVertice(destino);
        NodoVerticeGrafo<T> v = buscarVertice(origen);
        AristaGrafo<T> a = v.getAristas();
        while (a != null) {
            if (a.getDestino().equals(destino)) {
                a.acumular(peso);
                return;
            }
            a = a.getSiguiente();
        }
        AristaGrafo<T> nueva = new AristaGrafo<T>(origen, destino, peso, 1);
        nueva.setSiguiente(v.getAristas());
        v.setAristas(nueva);
        numAristas++;
    }

    public boolean existeArista(T origen, T destino) {
        NodoVerticeGrafo<T> v = buscarVertice(origen);
        if (v == null) {
            return false;
        }
        AristaGrafo<T> a = v.getAristas();
        while (a != null) {
            if (a.getDestino().equals(destino)) {
                return true;
            }
            a = a.getSiguiente();
        }
        return false;
    }

    /** Reconstruye el grafo a partir de las transferencias de la lista de movimientos. */
    @SuppressWarnings("unchecked")
    public void reconstruirDesdeMovimientos(ListaCircularOrdenada<Movimiento> movimientos) {
        limpiar();
        if (movimientos == null || movimientos.estaVacia()) {
            return;
        }
        NodoCircular<Movimiento> p = movimientos.getPrimeroNodo();
        do {
            Movimiento m = p.getDato();
            if (m instanceof Transferencia) {
                agregarArista((T) m.getCuentaOrigen(), (T) m.getCuentaDestino(), m.getMonto());
            }
            p = p.getSiguiente();
        } while (p != movimientos.getPrimeroNodo());
    }

    public String[] obtenerVertices() {
        String[] arreglo = new String[numVertices];
        NodoVerticeGrafo<T> p = vertices;
        int i = 0;
        while (p != null) {
            arreglo[i] = p.getId().toString();
            i++;
            p = p.getSiguiente();
        }
        return arreglo;
    }

    @SuppressWarnings("unchecked")
    public AristaGrafo<T>[] obtenerAristas() {
        AristaGrafo<T>[] arreglo = new AristaGrafo[numAristas];
        int i = 0;
        NodoVerticeGrafo<T> v = vertices;
        while (v != null) {
            AristaGrafo<T> a = v.getAristas();
            while (a != null) {
                arreglo[i] = a;
                i++;
                a = a.getSiguiente();
            }
            v = v.getSiguiente();
        }
        return arreglo;
    }

    public String aTexto() {
        if (vertices == null) {
            return "(grafo vacio - sin transferencias)";
        }
        StringBuilder sb = new StringBuilder();
        NodoVerticeGrafo<T> v = vertices;
        while (v != null) {
            sb.append(v.getId()).append(" -> ");
            AristaGrafo<T> a = v.getAristas();
            if (a == null) {
                sb.append("(sin transferencias de salida)");
            } else {
                boolean primero = true;
                while (a != null) {
                    if (!primero) {
                        sb.append(", ");
                    }
                    sb.append(a.getDestino()).append("($").append(String.format("%.2f", a.getPeso()))
                            .append(", ").append(a.getCantidad()).append(" transf.)");
                    primero = false;
                    a = a.getSiguiente();
                }
            }
            sb.append("\n");
            v = v.getSiguiente();
        }
        return sb.toString();
    }

    // -------------------------------------------------------------- recorridos

    private boolean estaVisitado(Object[] visitados, int n, T id) {
        for (int i = 0; i < n; i++) {
            if (visitados[i].equals(id)) {
                return true;
            }
        }
        return false;
    }

    /** BFS desde la cuenta inicial. Devuelve el orden de visita. */
    public String bfs(T inicio) {
        if (estaVacio()) {
            throw new IllegalStateException("El grafo esta vacio.");
        }
        if (!existeVertice(inicio)) {
            throw new IllegalArgumentException("No existe la cuenta '" + inicio + "' en el grafo.");
        }
        Object[] visitados = new Object[numVertices];
        int nVisitados = 0;
        StringBuilder orden = new StringBuilder();
        NodoSimple<T> frente = new NodoSimple<T>(inicio);
        NodoSimple<T> fin = frente;
        visitados[nVisitados] = inicio;
        nVisitados++;
        while (frente != null) {
            T actual = frente.getDato();
            frente = frente.getSiguiente();
            if (frente == null) {
                fin = null;
            }
            orden.append(actual).append(" ");
            NodoVerticeGrafo<T> v = buscarVertice(actual);
            AristaGrafo<T> a = v.getAristas();
            while (a != null) {
                if (!estaVisitado(visitados, nVisitados, a.getDestino())) {
                    visitados[nVisitados] = a.getDestino();
                    nVisitados++;
                    NodoSimple<T> nuevo = new NodoSimple<T>(a.getDestino());
                    if (fin == null) {
                        frente = nuevo;
                        fin = nuevo;
                    } else {
                        fin.setSiguiente(nuevo);
                        fin = nuevo;
                    }
                }
                a = a.getSiguiente();
            }
        }
        return orden.toString().trim();
    }

    /** DFS desde la cuenta inicial. Devuelve el orden de visita. */
    public String dfs(T inicio) {
        if (estaVacio()) {
            throw new IllegalStateException("El grafo esta vacio.");
        }
        if (!existeVertice(inicio)) {
            throw new IllegalArgumentException("No existe la cuenta '" + inicio + "' en el grafo.");
        }
        Object[] visitados = new Object[numVertices];
        int[] nVisitados = new int[1];
        nVisitados[0] = 0;
        StringBuilder orden = new StringBuilder();
        dfsRec(inicio, visitados, nVisitados, orden);
        return orden.toString().trim();
    }

    private void dfsRec(T actual, Object[] visitados, int[] nVisitados, StringBuilder orden) {
        visitados[nVisitados[0]] = actual;
        nVisitados[0]++;
        orden.append(actual).append(" ");
        NodoVerticeGrafo<T> v = buscarVertice(actual);
        AristaGrafo<T> a = v.getAristas();
        while (a != null) {
            if (!estaVisitado(visitados, nVisitados[0], a.getDestino())) {
                dfsRec(a.getDestino(), visitados, nVisitados, orden);
            }
            a = a.getSiguiente();
        }
    }
}
