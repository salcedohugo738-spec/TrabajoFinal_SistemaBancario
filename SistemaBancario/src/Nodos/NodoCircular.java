/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package Nodos;

/** Nodo generico de lista circular doblemente enlazada. */
public class NodoCircular<T> {

    private T dato;
    private NodoCircular<T> siguiente;
    private NodoCircular<T> anterior;

    public NodoCircular(T dato) {
        this.dato = dato;
        this.siguiente = this;
        this.anterior = this;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T dato) {
        this.dato = dato;
    }

    public NodoCircular<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoCircular<T> siguiente) {
        this.siguiente = siguiente;
    }

    public NodoCircular<T> getAnterior() {
        return anterior;
    }

    public void setAnterior(NodoCircular<T> anterior) {
        this.anterior = anterior;
    }
}
