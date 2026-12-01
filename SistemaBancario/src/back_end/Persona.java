/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

/** Clase base de Empleado y Cliente. */
public abstract class Persona {

    protected String nombre;
    protected String apellidos;
    protected String telefono;
    protected String correo;

    public Persona(String nombre, String apellidos, String telefono, String correo) {
        setNombre(nombre);
        setApellidos(apellidos);
        setTelefono(telefono);
        setCorreo(correo);
    }

    protected static String texto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede estar vacio.");
        }
        return valor.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = texto(nombre, "Nombre");
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = texto(apellidos, "Apellidos");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = texto(telefono, "Telefono");
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = texto(correo, "Correo");
    }

    @Override
    public String toString() {
        return nombre + " " + apellidos + " | Tel: " + telefono + " | Correo: " + correo;
    }
}
