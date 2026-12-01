/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import Nodos.NodoCircular;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Fachada del sistema: listas circulares, pila de desercion, fila de
 * prioridad, arbol de cuentas y grafo de transacciones, con persistencia
 * en archivos de texto.
 */
public class SistemaBancario {

    private ListaCircularOrdenada<Empleado> empleados;
    private ListaCircularOrdenada<Cliente> clientes;
    private ListaCircularOrdenada<Cuenta> cuentas;
    private ListaCircularOrdenada<Movimiento> movimientos;
    private PilaDesercion<Movimiento> pila;
    private FilaPrioridad<Turno> ventanilla;
    private ArbolCuentas<Cuenta> arbol;
    private GrafoTransacciones<String> grafo;
    private int contadorMovimiento;
    private String curpArbolActual;

    public SistemaBancario() {
        empleados = new ListaCircularOrdenada<Empleado>();
        clientes = new ListaCircularOrdenada<Cliente>();
        cuentas = new ListaCircularOrdenada<Cuenta>();
        movimientos = new ListaCircularOrdenada<Movimiento>();
        pila = new PilaDesercion<Movimiento>();
        ventanilla = new FilaPrioridad<Turno>();
        arbol = new ArbolCuentas<Cuenta>();
        grafo = new GrafoTransacciones<String>();
        contadorMovimiento = 0;
        curpArbolActual = "";
    }

    public ListaCircularOrdenada<Empleado> getEmpleados() {
        return empleados;
    }

    public ListaCircularOrdenada<Cliente> getClientes() {
        return clientes;
    }

    public ListaCircularOrdenada<Cuenta> getCuentas() {
        return cuentas;
    }

    public ListaCircularOrdenada<Movimiento> getMovimientos() {
        return movimientos;
    }

    public PilaDesercion<Movimiento> getPila() {
        return pila;
    }

    public FilaPrioridad<Turno> getVentanilla() {
        return ventanilla;
    }

    public ArbolCuentas<Cuenta> getArbol() {
        return arbol;
    }

    public GrafoTransacciones<String> getGrafo() {
        return grafo;
    }

    public String getCurpArbolActual() {
        return curpArbolActual;
    }

    // ------------------------------------------------------------- empleados

    public void registrarEmpleado(Empleado e) {
        if (e == null) {
            throw new IllegalArgumentException("El empleado no puede ser nulo.");
        }
        empleados.insertarEnOrden(e);
    }

    public Empleado buscarEmpleado(String rfc) {
        if (rfc == null) {
            return null;
        }
        return empleados.buscar(rfc.trim().toUpperCase());
    }

    public void modificarEmpleado(String rfc, String nombre, String apellidos, String telefono,
            String correo, String puesto, double salario, String sucursal) {
        Empleado e = buscarEmpleado(rfc);
        if (e == null) {
            throw new IllegalArgumentException("No existe un empleado con el RFC '" + rfc + "'.");
        }
        Empleado prueba = new Empleado(nombre, apellidos, telefono, correo,
                e.getRfc(), puesto, salario, sucursal);
        e.setNombre(prueba.getNombre());
        e.setApellidos(prueba.getApellidos());
        e.setTelefono(prueba.getTelefono());
        e.setCorreo(prueba.getCorreo());
        e.setPuesto(prueba.getPuesto());
        e.setSalario(prueba.getSalario());
        e.setSucursal(prueba.getSucursal());
    }

    public boolean eliminarEmpleado(String rfc) {
        if (empleados.estaVacia()) {
            throw new IllegalStateException("La lista de empleados esta vacia.");
        }
        if (!empleados.eliminar(rfc.trim().toUpperCase())) {
            throw new IllegalArgumentException("No existe un empleado con el RFC '" + rfc + "'.");
        }
        return true;
    }

    // -------------------------------------------------------------- clientes

    public void registrarCliente(Cliente c) {
        if (c == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        clientes.insertarEnOrden(c);
    }

    public Cliente buscarCliente(String curp) {
        if (curp == null) {
            return null;
        }
        return clientes.buscar(curp.trim().toUpperCase());
    }

    public void modificarCliente(String curp, String nombre, String apellidos, String telefono,
            String correo, String tipoCliente, String fechaRegistro) {
        Cliente c = buscarCliente(curp);
        if (c == null) {
            throw new IllegalArgumentException("No existe un cliente con la CURP '" + curp + "'.");
        }
        Cliente prueba = new Cliente(nombre, apellidos, telefono, correo,
                c.getCurp(), tipoCliente, fechaRegistro);
        c.setNombre(prueba.getNombre());
        c.setApellidos(prueba.getApellidos());
        c.setTelefono(prueba.getTelefono());
        c.setCorreo(prueba.getCorreo());
        c.setTipoCliente(prueba.getTipoCliente());
        c.setFechaRegistro(prueba.getFechaRegistro());
    }

    /** No se puede eliminar un cliente con cuentas activas o turnos pendientes. */
    public boolean eliminarCliente(String curp) {
        if (clientes.estaVacia()) {
            throw new IllegalStateException("La lista de clientes esta vacia.");
        }
        String limpia = curp.trim().toUpperCase();
        Cliente c = buscarCliente(limpia);
        if (c == null) {
            throw new IllegalArgumentException("No existe un cliente con la CURP '" + curp + "'.");
        }
        if (tieneCuentas(limpia)) {
            throw new IllegalStateException("No se puede eliminar: el cliente tiene cuentas bancarias activas.");
        }
        if (ventanilla.contieneCURP(limpia)) {
            throw new IllegalStateException("No se puede eliminar: el cliente tiene turnos pendientes en ventanilla.");
        }
        return clientes.eliminar(limpia);
    }

    public boolean tieneCuentas(String curp) {
        if (cuentas.estaVacia()) {
            return false;
        }
        NodoCircular<Cuenta> p = cuentas.getPrimeroNodo();
        do {
            if (p.getDato().getCurpCliente().equals(curp)) {
                return true;
            }
            p = p.getSiguiente();
        } while (p != cuentas.getPrimeroNodo());
        return false;
    }

    // --------------------------------------------------------------- cuentas

    /** Genera un numero de cuenta unico de 10 digitos. */
    public String generarNumeroCuenta() {
        String numero;
        do {
            long n = (long) (Math.random() * 9000000000L) + 1000000000L;
            numero = String.valueOf(n);
        } while (cuentas.buscar(numero) != null);
        return numero;
    }

    public Cuenta crearCuenta(String curp, String estado, double saldoInicial) {
        return crearCuentaConNumero(curp, generarNumeroCuenta(), estado, saldoInicial);
    }

    public Cuenta crearCuentaConNumero(String curp, String numero, String estado, double saldoInicial) {
        Cliente c = buscarCliente(curp);
        if (c == null) {
            throw new IllegalArgumentException("No existe un cliente con la CURP '" + curp + "'.");
        }
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo.");
        }
        Cuenta cuenta = new Cuenta(numero, c.getCurp(), estado, saldoInicial);
        cuentas.insertarEnOrden(cuenta);
        reconstruirArbol(c.getCurp());
        return cuenta;
    }

    public Cuenta buscarCuenta(String numero) {
        if (numero == null) {
            return null;
        }
        return cuentas.buscar(numero.trim());
    }

    public void modificarEstadoCuenta(String numero, String estado) {
        Cuenta c = buscarCuenta(numero);
        if (c == null) {
            throw new IllegalArgumentException("No existe una cuenta con el numero '" + numero + "'.");
        }
        String estadoAnterior = c.getEstado();
        try {
            c.setEstado(estado);
        } catch (IllegalArgumentException ex) {
            c.setEstado(estadoAnterior);
            throw ex;
        }
        reconstruirArbol(c.getCurpCliente());
    }

    /** Bloquea la eliminacion si el saldo es mayor a $0.00. */
    public boolean eliminarCuenta(String numero) {
        Cuenta c = buscarCuenta(numero);
        if (c == null) {
            throw new IllegalArgumentException("No existe una cuenta con el numero '" + numero + "'.");
        }
        if (c.getSaldo() > 0) {
            throw new IllegalStateException("No se puede eliminar la cuenta " + numero
                    + ": su saldo es $" + String.format("%.2f", c.getSaldo()) + " (mayor a $0.00).");
        }
        String curp = c.getCurpCliente();
        boolean ok = cuentas.eliminar(c.getNumeroCuenta());
        reconstruirArbol(curp);
        return ok;
    }

    public void reconstruirArbol(String curp) {
        curpArbolActual = (curp == null) ? "" : curp.trim().toUpperCase();
        arbol.construirDesdeLista(cuentas, curpArbolActual);
    }

    // ------------------------------------------------------------- ventanilla

    public Turno asignarTurno(String curp) {
        Cliente c = buscarCliente(curp);
        if (c == null) {
            throw new IllegalArgumentException("No existe un cliente con la CURP '" + curp + "'.");
        }
        if (ventanilla.contieneCURP(c.getCurp())) {
            throw new IllegalStateException("El cliente ya tiene un turno pendiente en ventanilla.");
        }
        Turno turno = new Turno(ventanilla.siguienteNumeroTurno(), c.getCurp(),
                c.getNombre() + " " + c.getApellidos(), c.getTipoCliente());
        ventanilla.encolar(turno);
        return turno;
    }

    public Turno atenderTurno() {
        if (ventanilla.estaVacia()) {
            throw new IllegalStateException("La fila de ventanilla esta vacia: no hay turnos que atender.");
        }
        return ventanilla.atender();
    }

    // ------------------------------------------------------------ movimientos

    private String siguienteIdMovimiento() {
        contadorMovimiento++;
        String n = String.valueOf(contadorMovimiento);
        String ceros = "";
        for (int i = n.length(); i < 6; i++) {
            ceros = ceros + "0";
        }
        return "MOV" + ceros + n;
    }

    /** Registra un movimiento aplicando los saldos. Tipo: Deposito, Retiro, Consulta o Transferencia. */
    public Movimiento registrarMovimiento(String tipo, String cuentaOrigen, String cuentaDestino, double monto) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de movimiento no puede estar vacio.");
        }
        String t = tipo.trim();
        Cuenta origen = buscarCuenta(cuentaOrigen);
        if (origen == null) {
            throw new IllegalArgumentException("No existe la cuenta origen '" + cuentaOrigen + "'.");
        }
        String id = siguienteIdMovimiento();
        LocalDateTime ahora = LocalDateTime.now();
        Movimiento mov;
        if (t.equals("Deposito")) {
            if (monto <= 0) {
                contadorMovimiento--;
                throw new IllegalArgumentException("El monto debe ser positivo.");
            }
            mov = new Deposito(id, ahora, monto, origen.getNumeroCuenta());
            origen.abonar(monto);
        } else if (t.equals("Retiro")) {
            if (monto <= 0) {
                contadorMovimiento--;
                throw new IllegalArgumentException("El monto debe ser positivo.");
            }
            if (origen.getSaldo() < monto) {
                contadorMovimiento--;
                throw new IllegalArgumentException("Saldo insuficiente en la cuenta " + origen.getNumeroCuenta() + ".");
            }
            mov = new Retiro(id, ahora, monto, origen.getNumeroCuenta());
            origen.cargar(monto);
        } else if (t.equals("Consulta")) {
            mov = new Consulta(id, ahora, origen.getNumeroCuenta());
        } else if (t.equals("Transferencia")) {
            if (monto <= 0) {
                contadorMovimiento--;
                throw new IllegalArgumentException("El monto debe ser positivo.");
            }
            Cuenta destino = buscarCuenta(cuentaDestino);
            if (destino == null) {
                contadorMovimiento--;
                throw new IllegalArgumentException("No existe la cuenta destino '" + cuentaDestino + "'.");
            }
            if (destino.getNumeroCuenta().equals(origen.getNumeroCuenta())) {
                contadorMovimiento--;
                throw new IllegalArgumentException("La cuenta destino debe ser distinta a la cuenta origen.");
            }
            if (origen.getSaldo() < monto) {
                contadorMovimiento--;
                throw new IllegalArgumentException("Saldo insuficiente en la cuenta " + origen.getNumeroCuenta() + ".");
            }
            mov = new Transferencia(id, ahora, monto, origen.getNumeroCuenta(), destino.getNumeroCuenta());
            origen.cargar(monto);
            destino.abonar(monto);
        } else {
            contadorMovimiento--;
            throw new IllegalArgumentException("Tipo de movimiento invalido: '" + tipo + "'.");
        }
        movimientos.insertarEnOrden(mov);
        pila.push(mov);
        reconstruirGrafo();
        if (curpArbolActual != null && !curpArbolActual.isEmpty()) {
            reconstruirArbol(curpArbolActual);
        }
        return mov;
    }

    public Movimiento buscarMovimientoPorId(String id) {
        if (id == null || movimientos.estaVacia()) {
            return null;
        }
        String limpia = id.trim().toUpperCase();
        NodoCircular<Movimiento> p = movimientos.getPrimeroNodo();
        do {
            if (p.getDato().getIdMovimiento().equals(limpia)) {
                return p.getDato();
            }
            p = p.getSiguiente();
        } while (p != movimientos.getPrimeroNodo());
        return null;
    }

    public String filtrarMovimientosPorCuenta(String numeroCuenta) {
        if (movimientos.estaVacia()) {
            return "(no hay movimientos registrados)";
        }
        StringBuilder sb = new StringBuilder();
        int n = 0;
        NodoCircular<Movimiento> p = movimientos.getPrimeroNodo();
        do {
            Movimiento m = p.getDato();
            if (m.getCuentaOrigen().equals(numeroCuenta)
                    || m.getCuentaDestino().equals(numeroCuenta)) {
                sb.append(m.toString()).append("\n");
                n++;
            }
            p = p.getSiguiente();
        } while (p != movimientos.getPrimeroNodo());
        if (n == 0) {
            return "(no hay movimientos para la cuenta " + numeroCuenta + ")";
        }
        return sb.toString();
    }

    /**
     * Elimina un movimiento revirtiendo su efecto en los saldos, lo quita
     * de la pila si estaba ahi y regenera el grafo.
     */
    public boolean eliminarMovimiento(String id) {
        Movimiento mov = buscarMovimientoPorId(id);
        if (mov == null) {
            throw new IllegalArgumentException("No existe un movimiento con el id '" + id + "'.");
        }
        if (!esReversible(mov)) {
            throw new IllegalStateException("No se puede eliminar el movimiento " + mov.getIdMovimiento()
                    + ": revertir los saldos ya no es viable.");
        }
        revertirSaldos(mov);
        movimientos.eliminar(mov.getClave());
        pila.eliminarPorId(mov.getIdMovimiento());
        reconstruirGrafo();
        if (curpArbolActual != null && !curpArbolActual.isEmpty()) {
            reconstruirArbol(curpArbolActual);
        }
        return true;
    }

    /** Verifica si revertir los saldos de un movimiento es viable. */
    public boolean esReversible(Movimiento mov) {
        if (mov == null) {
            return false;
        }
        if (mov instanceof Deposito) {
            Cuenta c = buscarCuenta(mov.getCuentaOrigen());
            return c != null && c.getSaldo() >= mov.getMonto();
        }
        if (mov instanceof Transferencia) {
            Cuenta d = buscarCuenta(mov.getCuentaDestino());
            return d != null && buscarCuenta(mov.getCuentaOrigen()) != null
                    && d.getSaldo() >= mov.getMonto();
        }
        if (mov instanceof Retiro) {
            return buscarCuenta(mov.getCuentaOrigen()) != null;
        }
        return buscarCuenta(mov.getCuentaOrigen()) != null;
    }

    private void revertirSaldos(Movimiento mov) {
        if (mov instanceof Deposito) {
            buscarCuenta(mov.getCuentaOrigen()).cargar(mov.getMonto());
        } else if (mov instanceof Retiro) {
            buscarCuenta(mov.getCuentaOrigen()).abonar(mov.getMonto());
        } else if (mov instanceof Transferencia) {
            buscarCuenta(mov.getCuentaDestino()).cargar(mov.getMonto());
            buscarCuenta(mov.getCuentaOrigen()).abonar(mov.getMonto());
        }
    }

    /** Revierte (pop) el ultimo movimiento de la pila de desercion. */
    public Movimiento revertirUltimoMovimiento() {
        if (pila.estaVacia()) {
            throw new IllegalStateException("La pila de desercion esta vacia: no hay movimientos que revertir.");
        }
        Movimiento mov = pila.peek();
        if (!esReversible(mov)) {
            throw new IllegalStateException("No se puede revertir el movimiento " + mov.getIdMovimiento()
                    + ": revertir los saldos ya no es viable.");
        }
        pila.pop();
        revertirSaldos(mov);
        movimientos.eliminar(mov.getClave());
        reconstruirGrafo();
        if (curpArbolActual != null && !curpArbolActual.isEmpty()) {
            reconstruirArbol(curpArbolActual);
        }
        return mov;
    }

    public void reconstruirGrafo() {
        grafo.reconstruirDesdeMovimientos(movimientos);
    }

    // ------------------------------------------------------------ persistencia

    private void escribirArchivo(String nombre, String contenido) throws IOException {
        BufferedWriter w = new BufferedWriter(new FileWriter(new File(nombre)));
        try {
            w.write(contenido);
        } finally {
            w.close();
        }
    }

    private String leerArchivo(String nombre) throws IOException {
        File f = new File(nombre);
        if (!f.exists()) {
            return null;
        }
        BufferedReader r = new BufferedReader(new FileReader(f));
        StringBuilder sb = new StringBuilder();
        try {
            String linea;
            while ((linea = r.readLine()) != null) {
                sb.append(linea).append("\n");
            }
        } finally {
            r.close();
        }
        return sb.toString();
    }

    /** Guarda las cuatro listas en archivos de texto, separadas por |. */
    public void guardarTodo() throws IOException {
        StringBuilder sb = new StringBuilder();
        if (!empleados.estaVacia()) {
            NodoCircular<Empleado> p = empleados.getPrimeroNodo();
            do {
                Empleado e = p.getDato();
                sb.append(e.getRfc()).append("|").append(e.getNombre()).append("|")
                        .append(e.getApellidos()).append("|").append(e.getTelefono()).append("|")
                        .append(e.getCorreo()).append("|").append(e.getPuesto()).append("|")
                        .append(String.format("%.2f", e.getSalario())).append("|")
                        .append(e.getSucursal()).append("\n");
                p = p.getSiguiente();
            } while (p != empleados.getPrimeroNodo());
        }
        escribirArchivo("empleados.txt", sb.toString());

        sb = new StringBuilder();
        if (!clientes.estaVacia()) {
            NodoCircular<Cliente> p = clientes.getPrimeroNodo();
            do {
                Cliente c = p.getDato();
                sb.append(c.getCurp()).append("|").append(c.getNombre()).append("|")
                        .append(c.getApellidos()).append("|").append(c.getTelefono()).append("|")
                        .append(c.getCorreo()).append("|").append(c.getTipoCliente()).append("|")
                        .append(c.getFechaRegistro()).append("\n");
                p = p.getSiguiente();
            } while (p != clientes.getPrimeroNodo());
        }
        escribirArchivo("clientes.txt", sb.toString());

        sb = new StringBuilder();
        if (!cuentas.estaVacia()) {
            NodoCircular<Cuenta> p = cuentas.getPrimeroNodo();
            do {
                Cuenta c = p.getDato();
                sb.append(c.getNumeroCuenta()).append("|").append(c.getCurpCliente()).append("|")
                        .append(c.getEstado()).append("|")
                        .append(String.format("%.2f", c.getSaldo())).append("\n");
                p = p.getSiguiente();
            } while (p != cuentas.getPrimeroNodo());
        }
        escribirArchivo("cuentas.txt", sb.toString());

        sb = new StringBuilder();
        if (!movimientos.estaVacia()) {
            NodoCircular<Movimiento> p = movimientos.getPrimeroNodo();
            do {
                Movimiento m = p.getDato();
                String destino = m.getCuentaDestino();
                if (destino == null || destino.isEmpty()) {
                    destino = "-";
                }
                sb.append(m.getIdMovimiento()).append("|").append(m.getFechaHoraTexto()).append("|")
                        .append(m.getTipo()).append("|").append(String.format("%.2f", m.getMonto()))
                        .append("|").append(m.getCuentaOrigen()).append("|").append(destino).append("\n");
                p = p.getSiguiente();
            } while (p != movimientos.getPrimeroNodo());
        }
        escribirArchivo("movimientos.txt", sb.toString());
    }

    /** Carga los archivos al abrir, saltando registros con enlaces invalidos. */
    public void cargarTodo() throws IOException {
        empleados.limpiar();
        clientes.limpiar();
        cuentas.limpiar();
        movimientos.limpiar();
        pila.limpiar();
        ventanilla.limpiar();
        arbol.limpiar();
        grafo.limpiar();
        contadorMovimiento = 0;

        String texto = leerArchivo("empleados.txt");
        if (texto != null) {
            String[] lineas = texto.split("\n");
            for (int i = 0; i < lineas.length; i++) {
                String linea = lineas[i].trim();
                if (linea.isEmpty()) {
                    continue;
                }
                try {
                    String[] p = linea.split("\\|");
                    if (p.length != 8) {
                        continue;
                    }
                    Empleado e = new Empleado(p[1], p[2], p[3], p[4], p[0], p[5],
                            Double.parseDouble(p[6]), p[7]);
                    empleados.insertarEnOrden(e);
                } catch (Exception ex) {
                    // Registro invalido: se salta y se sigue con el siguiente.
                }
            }
        }

        texto = leerArchivo("clientes.txt");
        if (texto != null) {
            String[] lineas = texto.split("\n");
            for (int i = 0; i < lineas.length; i++) {
                String linea = lineas[i].trim();
                if (linea.isEmpty()) {
                    continue;
                }
                try {
                    String[] p = linea.split("\\|");
                    if (p.length != 7) {
                        continue;
                    }
                    Cliente c = new Cliente(p[1], p[2], p[3], p[4], p[0], p[5], p[6]);
                    clientes.insertarEnOrden(c);
                } catch (Exception ex) {
                    // Registro invalido: se salta.
                }
            }
        }

        texto = leerArchivo("cuentas.txt");
        if (texto != null) {
            String[] lineas = texto.split("\n");
            for (int i = 0; i < lineas.length; i++) {
                String linea = lineas[i].trim();
                if (linea.isEmpty()) {
                    continue;
                }
                try {
                    String[] p = linea.split("\\|");
                    if (p.length != 4) {
                        continue;
                    }
                    if (buscarCliente(p[1]) == null) {
                        continue;
                    }
                    Cuenta c = new Cuenta(p[0], p[1], p[2], Double.parseDouble(p[3]));
                    cuentas.insertarEnOrden(c);
                } catch (Exception ex) {
                    // Registro invalido: se salta.
                }
            }
        }

        texto = leerArchivo("movimientos.txt");
        if (texto != null) {
            String[] lineas = texto.split("\n");
            for (int i = 0; i < lineas.length; i++) {
                String linea = lineas[i].trim();
                if (linea.isEmpty()) {
                    continue;
                }
                try {
                    String[] p = linea.split("\\|");
                    if (p.length != 6) {
                        continue;
                    }
                    if (buscarCuenta(p[4]) == null) {
                        continue;
                    }
                    if (p[5].equals("-")) {
                        p[5] = "";
                    } else if (!p[5].isEmpty() && buscarCuenta(p[5]) == null) {
                        continue;
                    }
                    LocalDateTime fecha = LocalDateTime.parse(p[1], Movimiento.FORMATO);
                    double monto = Double.parseDouble(p[2 + 1]);
                    Movimiento m;
                    if (p[2].equals("Deposito")) {
                        m = new Deposito(p[0], fecha, monto, p[4]);
                    } else if (p[2].equals("Retiro")) {
                        m = new Retiro(p[0], fecha, monto, p[4]);
                    } else if (p[2].equals("Consulta")) {
                        m = new Consulta(p[0], fecha, p[4]);
                    } else if (p[2].equals("Transferencia")) {
                        m = new Transferencia(p[0], fecha, monto, p[4], p[5]);
                    } else {
                        continue;
                    }
                    movimientos.insertarEnOrden(m);
                    pila.push(m);
                    actualizarContadorMovimiento(p[0]);
                } catch (Exception ex) {
                    // Registro invalido: se salta.
                }
            }
        }
        reconstruirGrafo();
    }

    private void actualizarContadorMovimiento(String id) {
        try {
            String num = id.replace("MOV", "");
            int n = Integer.parseInt(num);
            if (n > contadorMovimiento) {
                contadorMovimiento = n;
            }
        } catch (Exception ex) {
            // Id con otro formato: se ignora.
        }
    }

    /** Fecha de hoy en formato yyyy-MM-dd, para el registro de clientes. */
    public static String fechaHoy() {
        return LocalDate.now().toString();
    }
}
