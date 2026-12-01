/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import Nodos.NodoArbol;
import Nodos.NodoCircular;

/** Arbol generico binario de busqueda de cuentas, ordenado por saldo.
 *  Clave de orden: saldo ascendente; si dos cuentas tienen el mismo
 *  saldo, se desempatan por numero de cuenta (unico). Por eso el
 *  Inorden sale de menor a mayor saldo, no por numero aleatorio. */
public class ArbolCuentas<T extends Cuenta> {

    private NodoArbol<T> raiz;
    private int tamano;

    public ArbolCuentas() {
        this.raiz = null;
        this.tamano = 0;
    }

    public NodoArbol<T> getRaiz() {
        return raiz;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public int getTamano() {
        return tamano;
    }

    public void limpiar() {
        raiz = null;
        tamano = 0;
    }

    /** Inserta por numero de cuenta. Devuelve false si ya existia. */
    public boolean insertar(T cuenta) {
        if (cuenta == null) {
            throw new IllegalArgumentException("No se puede insertar una cuenta nula.");
        }
        if (buscar(cuenta.getNumeroCuenta()) != null) {
            return false;
        }
        raiz = insertarRec(raiz, cuenta);
        tamano++;
        return true;
    }

   
    private int comparar(T a, T b) {
        if (a.getSaldo() < b.getSaldo()) {
            return -1;
        }
        if (a.getSaldo() > b.getSaldo()) {
            return 1;
        }
        return a.getNumeroCuenta().compareTo(b.getNumeroCuenta());
    }

    private NodoArbol<T> insertarRec(NodoArbol<T> nodo, T cuenta) {
        if (nodo == null) {
            return new NodoArbol<T>(cuenta);
        }
        if (comparar(cuenta, nodo.getDato()) < 0) {
            nodo.setIzquierda(insertarRec(nodo.getIzquierda(), cuenta));
        } else {
            nodo.setDerecha(insertarRec(nodo.getDerecha(), cuenta));
        }
        return nodo;
    }

    
    public T buscar(String numeroCuenta) {
        return buscarRec(raiz, numeroCuenta);
    }

    private T buscarRec(NodoArbol<T> nodo, String numeroCuenta) {
        if (nodo == null || numeroCuenta == null) {
            return null;
        }
        if (nodo.getDato().getNumeroCuenta().equals(numeroCuenta)) {
            return nodo.getDato();
        }
        T izq = buscarRec(nodo.getIzquierda(), numeroCuenta);
        if (izq != null) {
            return izq;
        }
        return buscarRec(nodo.getDerecha(), numeroCuenta);
    }

    /** Reconstruye el arbol solo con las cuentas de la CURP indicada. */
    @SuppressWarnings("unchecked")
    public void construirDesdeLista(ListaCircularOrdenada<Cuenta> lista, String curp) {
        limpiar();
        if (lista == null || lista.estaVacia() || curp == null) {
            return;
        }
        NodoCircular<Cuenta> p = lista.getPrimeroNodo();
        do {
            Cuenta c = p.getDato();
            if (c.getCurpCliente().equals(curp.trim().toUpperCase())) {
                insertar((T) c);
            }
            p = p.getSiguiente();
        } while (p != lista.getPrimeroNodo());
    }

    public String inorden() {
        if (raiz == null) {
            return "(arbol vacio)";
        }
        StringBuilder sb = new StringBuilder();
        inordenRec(raiz, sb);
        return sb.toString();
    }

    private void inordenRec(NodoArbol<T> nodo, StringBuilder sb) {
        if (nodo == null) {
            return;
        }
        inordenRec(nodo.getIzquierda(), sb);
        sb.append(nodo.getDato().toString()).append("\n");
        inordenRec(nodo.getDerecha(), sb);
    }

    public String preorden() {
        if (raiz == null) {
            return "(arbol vacio)";
        }
        StringBuilder sb = new StringBuilder();
        preordenRec(raiz, sb);
        return sb.toString();
    }

    private void preordenRec(NodoArbol<T> nodo, StringBuilder sb) {
        if (nodo == null) {
            return;
        }
        sb.append(nodo.getDato().toString()).append("\n");
        preordenRec(nodo.getIzquierda(), sb);
        preordenRec(nodo.getDerecha(), sb);
    }

    public String postorden() {
        if (raiz == null) {
            return "(arbol vacio)";
        }
        StringBuilder sb = new StringBuilder();
        postordenRec(raiz, sb);
        return sb.toString();
    }

    private void postordenRec(NodoArbol<T> nodo, StringBuilder sb) {
        if (nodo == null) {
            return;
        }
        postordenRec(nodo.getIzquierda(), sb);
        postordenRec(nodo.getDerecha(), sb);
        sb.append(nodo.getDato().toString()).append("\n");
    }

    /** Cuentas en inorden (de menor a mayor saldo). */
    public Cuenta[] getInordenCuentas() {
        Cuenta[] arreglo = new Cuenta[tamano];
        int[] indice = new int[1];
        indice[0] = 0;
        llenarInorden(raiz, arreglo, indice);
        return arreglo;
    }

    private void llenarInorden(NodoArbol<T> nodo, Cuenta[] arreglo, int[] indice) {
        if (nodo == null) {
            return;
        }
        llenarInorden(nodo.getIzquierda(), arreglo, indice);
        arreglo[indice[0]] = nodo.getDato();
        indice[0]++;
        llenarInorden(nodo.getDerecha(), arreglo, indice);
    }

    /** Cuentas en preorden (raiz, izquierda, derecha). */
    public Cuenta[] getPreordenCuentas() {
        Cuenta[] arreglo = new Cuenta[tamano];
        int[] indice = new int[1];
        indice[0] = 0;
        llenarPreorden(raiz, arreglo, indice);
        return arreglo;
    }

    private void llenarPreorden(NodoArbol<T> nodo, Cuenta[] arreglo, int[] indice) {
        if (nodo == null) {
            return;
        }
        arreglo[indice[0]] = nodo.getDato();
        indice[0]++;
        llenarPreorden(nodo.getIzquierda(), arreglo, indice);
        llenarPreorden(nodo.getDerecha(), arreglo, indice);
    }

    /** Cuentas en postorden (izquierda, derecha, raiz). */
    public Cuenta[] getPostordenCuentas() {
        Cuenta[] arreglo = new Cuenta[tamano];
        int[] indice = new int[1];
        indice[0] = 0;
        llenarPostorden(raiz, arreglo, indice);
        return arreglo;
    }

    private void llenarPostorden(NodoArbol<T> nodo, Cuenta[] arreglo, int[] indice) {
        if (nodo == null) {
            return;
        }
        llenarPostorden(nodo.getIzquierda(), arreglo, indice);
        llenarPostorden(nodo.getDerecha(), arreglo, indice);
        arreglo[indice[0]] = nodo.getDato();
        indice[0]++;
    }
}
