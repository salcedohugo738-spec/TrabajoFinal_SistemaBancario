/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package Nodos;

/** Arista generica dirigida del grafo: origen -> destino con peso acumulado. */
public class AristaGrafo<T> {

    private T origen;
    private T destino;
    private double peso;
    private int cantidad;
    private AristaGrafo<T> siguiente;

    public AristaGrafo(T origen, T destino, double peso, int cantidad) {
        this.origen = origen;
        this.destino = destino;
        this.peso = peso;
        this.cantidad = cantidad;
        this.siguiente = null;
    }

    public T getOrigen() {
        return origen;
    }

    public T getDestino() {
        return destino;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    /** Acumula una transferencia mas a esta arista. */
    public void acumular(double monto) {
        this.peso += monto;
        this.cantidad++;
    }

    public AristaGrafo<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(AristaGrafo<T> siguiente) {
        this.siguiente = siguiente;
    }

    @Override
    public String toString() {
        return origen + " -> " + destino + " ($" + String.format("%.2f", peso)
                + ", " + cantidad + " transf.)";
    }
}
