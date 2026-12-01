/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

/** Cliente del banco. Clave de orden: CURP. */
public class Cliente extends Persona implements Ordenable {

    public static final String TIPO_ADULTO = "Adulto Mayor / Discapacidad";
    public static final String TIPO_PREFERENTE = "Preferente";
    public static final String TIPO_GENERAL = "General";

    private String curp;
    private String tipoCliente;
    private String fechaRegistro;

    public Cliente(String nombre, String apellidos, String telefono, String correo,
            String curp, String tipoCliente, String fechaRegistro) {
        super(nombre, apellidos, telefono, correo);
        setCurp(curp);
        setTipoCliente(tipoCliente);
        setFechaRegistro(fechaRegistro);
    }

    /** CURP: 4 letras, 6 digitos, H o M, 5 letras, 2 digitos (18 caracteres). */
    public static String validarCurp(String curp) {
        if (curp == null) {
            throw new IllegalArgumentException("La CURP no puede estar vacia.");
        }
        String limpia = curp.trim().toUpperCase();
        if (!limpia.matches("[A-Z]{4}[0-9]{6}[HM][A-Z]{5}[0-9]{2}")) {
            throw new IllegalArgumentException("CURP invalida: '" + limpia
                    + "'. Debe tener 18 caracteres con el formato oficial.");
        }
        return limpia;
    }

    public static String validarTipo(String tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de cliente no puede estar vacio.");
        }
        String limpio = tipo.trim();
        if (!limpio.equals(TIPO_ADULTO) && !limpio.equals(TIPO_PREFERENTE) && !limpio.equals(TIPO_GENERAL)) {
            throw new IllegalArgumentException("Tipo de cliente invalido: '" + limpio + "'.");
        }
        return limpio;
    }

    /** Prioridad en ventanilla segun el tipo de cliente: 1, 2 o 3. */
    public static int prioridadDe(String tipoCliente) {
        if (TIPO_ADULTO.equals(tipoCliente)) {
            return 1;
        }
        if (TIPO_PREFERENTE.equals(tipoCliente)) {
            return 2;
        }
        return 3;
    }

    public int getPrioridad() {
        return prioridadDe(tipoCliente);
    }

    @Override
    public String getClave() {
        return curp;
    }

    public String getCurp() {
        return curp;
    }

    public void setCurp(String curp) {
        this.curp = validarCurp(curp);
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(String tipoCliente) {
        this.tipoCliente = validarTipo(tipoCliente);
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = texto(fechaRegistro, "Fecha de registro");
    }

    @Override
    public String toString() {
        return "[" + curp + "] " + super.toString()
                + " | Tipo: " + tipoCliente + " | Registro: " + fechaRegistro;
    }
}
