/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package Nodos;

/** Nodo generico de lista simple (pila y fila). */
public class NodoSimple<T> {

    private T dato;
    private NodoSimple<T> siguiente;

    public NodoSimple(T dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T dato) {
        this.dato = dato;
    }

    public NodoSimple<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoSimple<T> siguiente) {
        this.siguiente = siguiente;
    }
}
