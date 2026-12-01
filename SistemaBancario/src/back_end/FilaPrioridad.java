/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import Nodos.NodoSimple;

/** Fila generica dinamica de prioridad: 1 primero, FIFO dentro de cada nivel. */
public class FilaPrioridad<T extends Priorizable> {

    private NodoSimple<T> frente;
    private NodoSimple<T> fin;
    private int tamano;
    private int contadorTurnos;

    public FilaPrioridad() {
        this.frente = null;
        this.fin = null;
        this.tamano = 0;
        this.contadorTurnos = 0;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int contar() {
        return tamano;
    }

    public int getTamano() {
        return tamano;
    }

    /** Siguiente numero de turno (secuencial, nunca se repite). */
    public int siguienteNumeroTurno() {
        contadorTurnos++;
        return contadorTurnos;
    }

    public void setContadorTurnos(int valor) {
        if (valor > contadorTurnos) {
            contadorTurnos = valor;
        }
    }

    /** Encola ordenado por prioridad, conservando FIFO dentro de cada nivel. */
    public void encolar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se puede encolar un elemento nulo.");
        }
        NodoSimple<T> nuevo = new NodoSimple<T>(elemento);
        if (frente == null) {
            frente = nuevo;
            fin = nuevo;
            tamano = 1;
            return;
        }
        if (elemento.getPrioridad() < frente.getDato().getPrioridad()) {
            nuevo.setSiguiente(frente);
            frente = nuevo;
            tamano++;
            return;
        }
        NodoSimple<T> p = frente;
        while (p.getSiguiente() != null
                && p.getSiguiente().getDato().getPrioridad() <= elemento.getPrioridad()) {
            p = p.getSiguiente();
        }
        nuevo.setSiguiente(p.getSiguiente());
        p.setSiguiente(nuevo);
        if (nuevo.getSiguiente() == null) {
            fin = nuevo;
        }
        tamano++;
    }

    /** Atiende y desencola el frente, o null si esta vacia. */
    public T atender() {
        if (frente == null) {
            return null;
        }
        T elemento = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return elemento;
    }

    public T peek() {
        return (frente == null) ? null : frente.getDato();
    }

    public boolean contieneCURP(String curp) {
        if (curp == null) {
            return false;
        }
        NodoSimple<T> p = frente;
        while (p != null) {
            if (p.getDato() instanceof Turno
                    && ((Turno) p.getDato()).getCurp().equals(curp.trim().toUpperCase())) {
                return true;
            }
            p = p.getSiguiente();
        }
        return false;
    }

    /** Elimina el turno de una CURP, si existe. Solo aplica cuando T es Turno. */
    public boolean eliminarPorCURP(String curp) {
        if (frente == null || curp == null) {
            return false;
        }
        String limpia = curp.trim().toUpperCase();
        if (frente.getDato() instanceof Turno
                && ((Turno) frente.getDato()).getCurp().equals(limpia)) {
            frente = frente.getSiguiente();
            if (frente == null) {
                fin = null;
            }
            tamano--;
            return true;
        }
        NodoSimple<T> p = frente;
        while (p.getSiguiente() != null) {
            if (p.getSiguiente().getDato() instanceof Turno
                    && ((Turno) p.getSiguiente().getDato()).getCurp().equals(limpia)) {
                NodoSimple<T> quitar = p.getSiguiente();
                p.setSiguiente(quitar.getSiguiente());
                if (p.getSiguiente() == null) {
                    fin = p;
                }
                tamano--;
                return true;
            }
            p = p.getSiguiente();
        }
        return false;
    }

    public String aTexto() {
        if (frente == null) {
            return "(fila vacia - 0 turnos en espera)";
        }
        StringBuilder sb = new StringBuilder();
        NodoSimple<T> p = frente;
        int i = 1;
        while (p != null) {
            sb.append(i).append(". ").append(p.getDato().toString()).append("\n");
            p = p.getSiguiente();
            i++;
        }
        return sb.toString();
    }

    public void limpiar() {
        frente = null;
        fin = null;
        tamano = 0;
    }
}
