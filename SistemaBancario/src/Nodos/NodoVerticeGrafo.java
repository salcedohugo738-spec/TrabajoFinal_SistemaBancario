/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package Nodos;

/** Vertice generico del grafo, con su lista de aristas de salida. */
public class NodoVerticeGrafo<T> {

    private T id;
    private NodoVerticeGrafo<T> siguiente;
    private AristaGrafo<T> aristas;

    public NodoVerticeGrafo(T id) {
        this.id = id;
        this.siguiente = null;
        this.aristas = null;
    }

    public T getId() {
        return id;
    }

    public NodoVerticeGrafo<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoVerticeGrafo<T> siguiente) {
        this.siguiente = siguiente;
    }

    public AristaGrafo<T> getAristas() {
        return aristas;
    }

    public void setAristas(AristaGrafo<T> aristas) {
        this.aristas = aristas;
    }
}
