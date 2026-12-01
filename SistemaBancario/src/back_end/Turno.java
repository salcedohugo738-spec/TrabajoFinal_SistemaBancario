/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

/** Turno de ventanilla. La prioridad se deriva del tipo de cliente. */
public class Turno implements Priorizable {

    private int numeroTurno;
    private String curp;
    private String nombreCliente;
    private String tipoCliente;
    private int prioridad;

    public Turno(int numeroTurno, String curp, String nombreCliente, String tipoCliente) {
        if (numeroTurno <= 0) {
            throw new IllegalArgumentException("El numero de turno debe ser positivo.");
        }
        this.numeroTurno = numeroTurno;
        this.curp = Cliente.validarCurp(curp);
        if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacio.");
        }
        this.nombreCliente = nombreCliente.trim();
        this.tipoCliente = Cliente.validarTipo(tipoCliente);
        this.prioridad = Cliente.prioridadDe(this.tipoCliente);
    }

    public int getNumeroTurno() {
        return numeroTurno;
    }

    public String getCurp() {
        return curp;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public int getPrioridad() {
        return prioridad;
    }

    @Override
    public String toString() {
        return "Turno #" + numeroTurno + " | CURP: " + curp + " | " + nombreCliente
                + " | Tipo: " + tipoCliente + " | Prioridad: " + prioridad;
    }
}
