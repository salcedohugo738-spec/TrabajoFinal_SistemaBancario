/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import Nodos.NodoCircular;

/**
 * Lista dinamica circular ordenada generica, con nodos propios.
 * El ultimo nodo apunta al primero y el primero apunta al ultimo.
 */
public class ListaCircularOrdenada<T extends Ordenable> {

    private NodoCircular<T> primero;
    private NodoCircular<T> actual;
    private int tamano;

    public ListaCircularOrdenada() {
        this.primero = null;
        this.actual = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int getTamano() {
        return tamano;
    }

    public NodoCircular<T> getPrimeroNodo() {
        return primero;
    }

    public T getPrimero() {
        return (primero == null) ? null : primero.getDato();
    }

    public boolean contiene(String clave) {
        return buscarNodo(clave) != null;
    }

    /** Busca por clave. Devuelve el dato o null si no existe. */
    public T buscar(String clave) {
        NodoCircular<T> nodo = buscarNodo(clave);
        return (nodo == null) ? null : nodo.getDato();
    }

    public NodoCircular<T> buscarNodo(String clave) {
        if (clave == null || primero == null) {
            return null;
        }
        NodoCircular<T> p = primero;
        do {
            if (p.getDato().getClave().equals(clave)) {
                return p;
            }
            p = p.getSiguiente();
        } while (p != primero);
        return null;
    }

    /** Inserta en orden por clave, sin repetidos, conservando la circularidad. */
    public void insertarEnOrden(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("No se puede insertar un dato nulo.");
        }
        if (contiene(dato.getClave())) {
            throw new IllegalArgumentException("Ya existe un registro con la clave '" + dato.getClave() + "'.");
        }
        NodoCircular<T> nuevo = new NodoCircular<T>(dato);
        if (primero == null) {
            primero = nuevo;
            actual = nuevo;
            tamano = 1;
            return;
        }
        if (dato.getClave().compareTo(primero.getDato().getClave()) < 0) {
            NodoCircular<T> ultimo = primero.getAnterior();
            nuevo.setSiguiente(primero);
            nuevo.setAnterior(ultimo);
            ultimo.setSiguiente(nuevo);
            primero.setAnterior(nuevo);
            primero = nuevo;
            tamano++;
            return;
        }
        NodoCircular<T> p = primero;
        while (p.getSiguiente() != primero
                && p.getSiguiente().getDato().getClave().compareTo(dato.getClave()) < 0) {
            p = p.getSiguiente();
        }
        NodoCircular<T> sig = p.getSiguiente();
        nuevo.setSiguiente(sig);
        nuevo.setAnterior(p);
        p.setSiguiente(nuevo);
        sig.setAnterior(nuevo);
        tamano++;
    }

    /** Elimina por clave reajustando los punteros circulares. Devuelve true si existia. */
    public boolean eliminar(String clave) {
        NodoCircular<T> nodo = buscarNodo(clave);
        if (nodo == null) {
            return false;
        }
        if (tamano == 1) {
            primero = null;
            actual = null;
            tamano = 0;
            return true;
        }
        NodoCircular<T> ant = nodo.getAnterior();
        NodoCircular<T> sig = nodo.getSiguiente();
        ant.setSiguiente(sig);
        sig.setAnterior(ant);
        if (nodo == primero) {
            primero = sig;
        }
        if (nodo == actual) {
            actual = sig;
        }
        tamano--;
        return true;
    }

    /** Recorrido de un ciclo completo, empezando en el primero. */
    public String recorrer() {
        if (primero == null) {
            return "(lista vacia)";
        }
        StringBuilder sb = new StringBuilder();
        NodoCircular<T> p = primero;
        int i = 1;
        do {
            sb.append(i).append(". ").append(p.getDato().toString()).append("\n");
            p = p.getSiguiente();
            i++;
        } while (p != primero);
        return sb.toString();
    }

    public String aTexto() {
        if (primero == null) {
            return "(lista vacia - 0 registros)";
        }
        return recorrer();
    }

    public void limpiar() {
        primero = null;
        actual = null;
        tamano = 0;
    }

    // ---------------------------------------------------------- navegacion ciclica

    public T irPrimero() {
        if (primero == null) {
            return null;
        }
        actual = primero;
        return actual.getDato();
    }

    /** Avanza un nodo en el ciclo y devuelve el dato actual. */
    public T siguiente() {
        if (actual == null) {
            return irPrimero();
        }
        actual = actual.getSiguiente();
        return actual.getDato();
    }

    /** Retrocede un nodo en el ciclo y devuelve el dato actual. */
    public T anterior() {
        if (actual == null) {
            return irPrimero();
        }
        actual = actual.getAnterior();
        return actual.getDato();
    }

    public T getActual() {
        return (actual == null) ? null : actual.getDato();
    }

    /** Elemento en la posicion i (0 = primero), o null si esta fuera de rango. */
    public T getElementoEn(int indice) {
        if (primero == null || indice < 0 || indice >= tamano) {
            return null;
        }
        NodoCircular<T> p = primero;
        for (int i = 0; i < indice; i++) {
            p = p.getSiguiente();
        }
        return p.getDato();
    }
}
