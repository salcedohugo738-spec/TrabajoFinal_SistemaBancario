/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

/** Empleado del banco. Clave de orden: RFC. */
public class Empleado extends Persona implements Ordenable {

    private String rfc;
    private String puesto;
    private double salario;
    private String sucursal;

    public Empleado(String nombre, String apellidos, String telefono, String correo,
            String rfc, String puesto, double salario, String sucursal) {
        super(nombre, apellidos, telefono, correo);
        setRfc(rfc);
        setPuesto(puesto);
        setSalario(salario);
        setSucursal(sucursal);
    }

    /** Formato RFC: 3 o 4 letras, 6 digitos, 3 caracteres alfanumericos. */
    public static String validarRfc(String rfc) {
        if (rfc == null) {
            throw new IllegalArgumentException("El RFC no puede estar vacio.");
        }
        String limpio = rfc.trim().toUpperCase();
        if (!limpio.matches("[A-Z]{3,4}[0-9]{6}[A-Z0-9]{3}")) {
            throw new IllegalArgumentException("RFC invalido: '" + limpio
                    + "'. Formato: 3 o 4 letras, 6 digitos y 3 caracteres alfanumericos.");
        }
        return limpio;
    }

    @Override
    public String getClave() {
        return rfc;
    }

    public String getRfc() {
        return rfc;
    }

    public void setRfc(String rfc) {
        this.rfc = validarRfc(rfc);
    }

    public String getPuesto() {
        return puesto;
    }

    public void setPuesto(String puesto) {
        this.puesto = texto(puesto, "Puesto");
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        if (Double.isNaN(salario) || Double.isInfinite(salario) || salario < 0) {
            throw new IllegalArgumentException("El salario debe ser un numero no negativo.");
        }
        this.salario = salario;
    }

    public String getSucursal() {
        return sucursal;
    }

    public void setSucursal(String sucursal) {
        this.sucursal = texto(sucursal, "Sucursal");
    }

    @Override
    public String toString() {
        return "[" + rfc + "] " + super.toString()
                + " | Puesto: " + puesto + " | Salario: $" + String.format("%.2f", salario)
                + " | Sucursal: " + sucursal;
    }
}
