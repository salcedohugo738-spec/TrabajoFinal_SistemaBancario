/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import Nodos.NodoSimple;

/** Pila generica dinamica LIFO acotada a los ultimos 10 elementos. */
public class PilaDesercion<T> {

    public static final int MAXIMO = 10;

    private NodoSimple<T> tope;
    private int tamano;

    public PilaDesercion() {
        this.tope = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int getTamano() {
        return tamano;
    }

    /** Push: si ya hay 10, descarta el mas antiguo de la base. */
    public void push(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se puede apilar un elemento nulo.");
        }
        if (tamano >= MAXIMO) {
            eliminarBase();
        }
        NodoSimple<T> nuevo = new NodoSimple<T>(elemento);
        nuevo.setSiguiente(tope);
        tope = nuevo;
        tamano++;
    }

    /** Quita el elemento de la base (el mas antiguo). */
    private void eliminarBase() {
        if (tope == null) {
            return;
        }
        if (tope.getSiguiente() == null) {
            tope = null;
            tamano = 0;
            return;
        }
        NodoSimple<T> p = tope;
        while (p.getSiguiente().getSiguiente() != null) {
            p = p.getSiguiente();
        }
        p.setSiguiente(null);
        tamano--;
    }

    /** Pop: saca el ultimo elemento, o null si esta vacia. */
    public T pop() {
        if (tope == null) {
            return null;
        }
        T elemento = tope.getDato();
        tope = tope.getSiguiente();
        tamano--;
        return elemento;
    }

    public T peek() {
        return (tope == null) ? null : tope.getDato();
    }

    /** Elimina de la pila el movimiento con ese id, si esta presente.
     *  Solo aplica cuando T es Movimiento; con otro tipo no quita nada. */
    @SuppressWarnings("unchecked")
    public boolean eliminarPorId(String idMovimiento) {
        if (tope == null || idMovimiento == null) {
            return false;
        }
        T[] guardados = (T[]) new Object[tamano];
        int n = 0;
        boolean quitado = false;
        NodoSimple<T> p = tope;
        while (p != null) {
            T dato = p.getDato();
            if (dato instanceof Movimiento
                    && ((Movimiento) dato).getIdMovimiento().equals(idMovimiento)) {
                quitado = true;
            } else {
                guardados[n] = dato;
                n++;
            }
            p = p.getSiguiente();
        }
        if (!quitado) {
            return false;
        }
        tope = null;
        tamano = 0;
        for (int i = n - 1; i >= 0; i--) {
            NodoSimple<T> nuevo = new NodoSimple<T>(guardados[i]);
            nuevo.setSiguiente(tope);
            tope = nuevo;
            tamano++;
        }
        return true;
    }

    /** Texto de arriba (mas reciente) a abajo (mas antiguo). */
    public String aTexto() {
        if (tope == null) {
            return "(pila vacia - 0 movimientos)";
        }
        StringBuilder sb = new StringBuilder();
        NodoSimple<T> p = tope;
        int i = 1;
        while (p != null) {
            sb.append(i).append(". ").append(p.getDato().toString()).append("\n");
            p = p.getSiguiente();
            i++;
        }
        return sb.toString();
    }

    public void limpiar() {
        tope = null;
        tamano = 0;
    }
}
