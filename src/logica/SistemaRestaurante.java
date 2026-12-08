// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package logica;

import estructuras.ArbolBST;
import estructuras.FilaPrioridad;
import estructuras.GrafoDirigido;
import estructuras.ListaCircularOrdenada;
import estructuras.Nodo;
import estructuras.PilaAcotada;
import modelo.Cliente;
import modelo.Comanda;
import modelo.ConsultaCuenta;
import modelo.ConsumoPlatillo;
import modelo.CortesiaDescuento;
import modelo.Empleado;
import modelo.MovimientoComanda;
import modelo.TransferenciaComanda;
import modelo.TurnoRecepcion;

/**
 * Fachada central del sistema 4 Restaurante.
 * Integra todas las estructuras dinamicas genericas construidas desde cero:
 *  - ListaCircularOrdenada<Empleado> (por RFC)
 *  - ListaCircularOrdenada<Cliente> (por CURP)
 *  - ListaCircularOrdenada<Comanda> (por folio de 10 digitos)
 *  - ArbolBST<Comanda> (dinamico por CURP de cliente)
 *  - FilaPrioridad<TurnoRecepcion> (prioridad VIP/Reservacion/General + FIFO)
 *  - ListaCircularOrdenada<MovimientoComanda> (orden cronologico)
 *  - PilaAcotada<MovimientoComanda> (desercion ultimos 10 movimientos)
 *  - GrafoDirigido<String> (transferencias dirigidas y ponderadas)
 */
public class SistemaRestaurante {

    private final ListaCircularOrdenada<Empleado> empleados;
    private final ListaCircularOrdenada<Cliente> clientes;
    private final ListaCircularOrdenada<Comanda> comandas;
    private final FilaPrioridad<TurnoRecepcion> filaRecepcion;
    private final ListaCircularOrdenada<MovimientoComanda> movimientos;
    private final PilaAcotada<MovimientoComanda> pilaDesercion;
    private final GrafoDirigido<String> grafoTransferencias;

    private int contadorTurnos;
    private int contadorMovimientos;

    public SistemaRestaurante() {
        this.empleados = new ListaCircularOrdenada<>(false);
        this.clientes = new ListaCircularOrdenada<>(false);
        this.comandas = new ListaCircularOrdenada<>(false);
        this.filaRecepcion = new FilaPrioridad<>();
        this.movimientos = new ListaCircularOrdenada<>(false);
        this.pilaDesercion = new PilaAcotada<>(10);
        this.grafoTransferencias = new GrafoDirigido<>();
        this.contadorTurnos = 1;
        this.contadorMovimientos = 1;
    }

    // =========================================================================
    // Acceso a las estructuras
    // =========================================================================
    public ListaCircularOrdenada<Empleado> getEmpleados() { return empleados; }
    public ListaCircularOrdenada<Cliente> getClientes() { return clientes; }
    public ListaCircularOrdenada<Comanda> getComandas() { return comandas; }
    public FilaPrioridad<TurnoRecepcion> getFilaRecepcion() { return filaRecepcion; }
    public ListaCircularOrdenada<MovimientoComanda> getMovimientos() { return movimientos; }
    public PilaAcotada<MovimientoComanda> getPilaDesercion() { return pilaDesercion; }
    public GrafoDirigido<String> getGrafoTransferencias() { return grafoTransferencias; }

    public int getContadorTurnos() { return contadorTurnos; }
    public void setContadorTurnos(int n) { this.contadorTurnos = Math.max(1, n); }
    public int getContadorMovimientos() { return contadorMovimientos; }
    public void setContadorMovimientos(int n) { this.contadorMovimientos = Math.max(1, n); }

    // =========================================================================
    // MODULO 1: EMPLEADOS (Lista Circular Ordenada por RFC)
    // =========================================================================
    public void registrarEmpleado(String rfc, String nombre, String apellidos, String telefono,
                                  String correo, String puesto, String turno, double salario) {
        String rfcValido = Validador.validarRFC(rfc);
        Validador.validarNoVacio(nombre, "Nombre");
        Validador.validarNoVacio(apellidos, "Apellidos");
        String telValido = Validador.validarTelefono(telefono);
        String correoValido = Validador.validarCorreo(correo);
        Validador.validarNoVacio(puesto, "Puesto");
        Validador.validarNoVacio(turno, "Turno");
        if (salario < 0.0 || Double.isNaN(salario) || Double.isInfinite(salario)) {
            throw new IllegalArgumentException("El salario debe ser numerico y no negativo.");
        }
        if (buscarEmpleadoPorRfc(rfcValido) != null) {
            throw new IllegalArgumentException("RFC duplicado: ya existe un empleado registrado con RFC " + rfcValido);
        }
        Empleado emp = new Empleado(rfcValido, nombre, apellidos, telValido, correoValido, puesto, turno, salario);
        empleados.insertarOrdenado(emp);
    }

    public Empleado buscarEmpleadoPorRfc(String rfc) {
        if (rfc == null || rfc.trim().isEmpty()) {
            return null;
        }
        final String objetivo = rfc.trim().toUpperCase();
        return empleados.buscarPorPredicado(e -> e.getRfc().equalsIgnoreCase(objetivo));
    }

    public void modificarEmpleado(String rfc, String nombre, String apellidos, String telefono,
                                  String correo, String puesto, String turno, double salario) {
        if (empleados.estaVacia()) {
            throw new IllegalStateException("No hay empleados registrados en la lista.");
        }
        String rfcValido = Validador.validarRFC(rfc);
        Empleado emp = buscarEmpleadoPorRfc(rfcValido);
        if (emp == null) {
            throw new IllegalArgumentException("No se encontro ningun empleado con RFC: " + rfcValido);
        }
        emp.setNombre(Validador.validarNoVacio(nombre, "Nombre"));
        emp.setApellidos(Validador.validarNoVacio(apellidos, "Apellidos"));
        emp.setTelefono(Validador.validarTelefono(telefono));
        emp.setCorreo(Validador.validarCorreo(correo));
        emp.setPuesto(Validador.validarNoVacio(puesto, "Puesto"));
        emp.setTurno(Validador.validarNoVacio(turno, "Turno"));
        emp.setSalario(salario);
    }

    public Empleado eliminarEmpleado(String rfc) {
        if (empleados.estaVacia()) {
            throw new IllegalStateException("La lista de empleados esta vacia.");
        }
        String rfcValido = Validador.validarRFC(rfc);
        // Integridad referencial: verificar si atiende comandas activas
        Comanda ligada = comandas.buscarPorPredicado(c -> c.getRfcEmpleado().equalsIgnoreCase(rfcValido));
        if (ligada != null) {
            throw new IllegalStateException(
                    "Integridad referencial: no se puede eliminar al empleado " + rfcValido
                    + " porque tiene la comanda asignada " + ligada.getFolio() + ".");
        }
        Empleado borrado = empleados.eliminarPorPredicado(e -> e.getRfc().equalsIgnoreCase(rfcValido));
        if (borrado == null) {
            throw new IllegalArgumentException("No existe un empleado con RFC: " + rfcValido);
        }
        return borrado;
    }

    // =========================================================================
    // MODULO 2: CLIENTES (Lista Circular Ordenada por CURP)
    // =========================================================================
    public void registrarCliente(String curp, String nombre, String apellidos, String telefono,
                                 String correo, String tipoCliente, String preferencias, String fechaRegistro) {
        String curpValida = Validador.validarCURP(curp);
        Validador.validarNoVacio(nombre, "Nombre");
        Validador.validarNoVacio(apellidos, "Apellidos");
        String telValido = Validador.validarTelefono(telefono);
        String correoValido = Validador.validarCorreo(correo);
        Validador.validarNoVacio(tipoCliente, "Tipo de Cliente");
        String fecha = (fechaRegistro == null || fechaRegistro.trim().isEmpty())
                ? Validador.fechaActual()
                : fechaRegistro.trim();

        if (buscarClientePorCurp(curpValida) != null) {
            throw new IllegalArgumentException("CURP duplicada: ya existe un cliente registrado con CURP " + curpValida);
        }
        Cliente cli = new Cliente(curpValida, nombre, apellidos, telValido, correoValido,
                tipoCliente, preferencias, fecha);
        clientes.insertarOrdenado(cli);
    }

    public Cliente buscarClientePorCurp(String curp) {
        if (curp == null || curp.trim().isEmpty()) {
            return null;
        }
        final String objetivo = curp.trim().toUpperCase();
        return clientes.buscarPorPredicado(c -> c.getCurp().equalsIgnoreCase(objetivo));
    }

    public void modificarCliente(String curp, String nombre, String apellidos, String telefono,
                                 String correo, String tipoCliente, String preferencias) {
        if (clientes.estaVacia()) {
            throw new IllegalStateException("No hay clientes registrados en la lista.");
        }
        String curpValida = Validador.validarCURP(curp);
        Cliente cli = buscarClientePorCurp(curpValida);
        if (cli == null) {
            throw new IllegalArgumentException("No se encontro ningun cliente con CURP: " + curpValida);
        }
        cli.setNombre(Validador.validarNoVacio(nombre, "Nombre"));
        cli.setApellidos(Validador.validarNoVacio(apellidos, "Apellidos"));
        cli.setTelefono(Validador.validarTelefono(telefono));
        cli.setCorreo(Validador.validarCorreo(correo));
        cli.setTipoCliente(Validador.validarNoVacio(tipoCliente, "Tipo de Cliente"));
        cli.setPreferenciasAlergias(preferencias);
    }

    public Cliente eliminarCliente(String curp) {
        if (clientes.estaVacia()) {
            throw new IllegalStateException("La lista de clientes esta vacia.");
        }
        String curpValida = Validador.validarCURP(curp);
        // Integridad referencial 1: verificar comandas activas/registradas
        Comanda comandaActiva = comandas.buscarPorPredicado(c -> c.getCurpCliente().equalsIgnoreCase(curpValida));
        if (comandaActiva != null) {
            throw new IllegalStateException(
                    "Integridad referencial: no se puede eliminar al cliente " + curpValida
                    + " porque tiene comandas registradas (ej. folio " + comandaActiva.getFolio() + ").");
        }
        // Integridad referencial 2: verificar turnos pendientes en recepcion
        boolean tieneTurno = filaRecepcion.existe(t -> t.getCliente().getCurp().equalsIgnoreCase(curpValida));
        if (tieneTurno) {
            throw new IllegalStateException(
                    "Integridad referencial: no se puede eliminar al cliente " + curpValida
                    + " porque tiene un turno pendiente en la fila de recepcion.");
        }
        Cliente borrado = clientes.eliminarPorPredicado(c -> c.getCurp().equalsIgnoreCase(curpValida));
        if (borrado == null) {
            throw new IllegalArgumentException("No existe un cliente con CURP: " + curpValida);
        }
        return borrado;
    }

    // =========================================================================
    // MODULO 3: COMANDAS (Lista Circular Ordenada por Folio 10 digitos + BST)
    // =========================================================================
    public String generarFolioUnico10Digitos() {
        String folio;
        int intentos = 0;
        do {
            long num = 1000000000L + (long) (Math.random() * 9000000000L);
            folio = String.valueOf(num);
            intentos++;
            if (intentos > 10000) {
                throw new IllegalStateException("No fue posible generar un folio unico.");
            }
        } while (buscarComandaPorFolio(folio) != null);
        return folio;
    }

    public Comanda abrirComanda(String folio, String curpCliente, String rfcEmpleado,
                                int mesaAsignada, String estado, double saldoInicial, String fechaApertura) {
        String folioValido = Validador.validarFolio10(folio);
        String curpValida = Validador.validarCURP(curpCliente);
        String rfcValido = Validador.validarRFC(rfcEmpleado);

        if (buscarClientePorCurp(curpValida) == null) {
            throw new IllegalArgumentException(
                    "Enlace obligatorio fallido: el cliente con CURP " + curpValida + " no existe en la lista de clientes.");
        }
        if (buscarEmpleadoPorRfc(rfcValido) == null) {
            throw new IllegalArgumentException(
                    "Enlace obligatorio fallido: el empleado con RFC " + rfcValido + " no existe en la lista de empleados.");
        }
        if (buscarComandaPorFolio(folioValido) != null) {
            throw new IllegalArgumentException("El folio de comanda " + folioValido + " ya existe en la lista circular.");
        }

        String est = (estado == null || estado.trim().isEmpty()) ? Comanda.ESTADO_ABIERTA : estado.trim();
        String fecha = (fechaApertura == null || fechaApertura.trim().isEmpty())
                ? Validador.fechaHoraActual()
                : fechaApertura.trim();

        Comanda comanda = new Comanda(folioValido, curpValida, rfcValido, mesaAsignada, est, saldoInicial, fecha);
        comandas.insertarOrdenado(comanda);
        return comanda;
    }

    public Comanda buscarComandaPorFolio(String folio) {
        if (folio == null || folio.trim().isEmpty()) {
            return null;
        }
        final String objetivo = folio.trim();
        return comandas.buscarPorPredicado(c -> c.getFolio().equals(objetivo));
    }

    public void modificarComanda(String folio, int nuevaMesa, String nuevoEstado, String nuevoRfcEmpleado) {
        if (comandas.estaVacia()) {
            throw new IllegalStateException("No hay comandas registradas.");
        }
        String folioValido = Validador.validarFolio10(folio);
        Comanda comanda = buscarComandaPorFolio(folioValido);
        if (comanda == null) {
            throw new IllegalArgumentException("No existe la comanda con folio " + folioValido);
        }
        String rfcValido = Validador.validarRFC(nuevoRfcEmpleado);
        if (buscarEmpleadoPorRfc(rfcValido) == null) {
            throw new IllegalArgumentException("El empleado con RFC " + rfcValido + " no esta registrado.");
        }
        comanda.setMesaAsignada(nuevaMesa);
        comanda.setEstado(nuevoEstado);
        comanda.setRfcEmpleado(rfcValido);
    }

    public Comanda eliminarComanda(String folio) {
        if (comandas.estaVacia()) {
            throw new IllegalStateException("La lista de comandas esta vacia.");
        }
        String folioValido = Validador.validarFolio10(folio);
        Comanda comanda = buscarComandaPorFolio(folioValido);
        if (comanda == null) {
            throw new IllegalArgumentException("No existe la comanda con folio " + folioValido);
        }
        if (comanda.getSaldoPendiente() > 0.0) {
            throw new IllegalStateException(
                    "Bloqueo de integridad: no se puede eliminar la comanda " + folioValido
                    + " porque tiene saldo pendiente de $" + String.format("%.2f", comanda.getSaldoPendiente()) + ".");
        }
        return comandas.eliminarPorPredicado(c -> c.getFolio().equals(folioValido));
    }

    /**
     * Construye dinamicamente el Arbol Binario de Busqueda (BST) de todas las comandas
     * ligadas a la CURP del cliente seleccionado.
     * Se insertan en orden cronologico de apertura para reflejar la estructura natural del BST
     * (evitando degeneracion lineal cuando los folios se generan aleatoriamente).
     */
    public ArbolBST<Comanda> construirArbolComandasCliente(String curpCliente) {
        ArbolBST<Comanda> bst = new ArbolBST<>();
        if (curpCliente == null || curpCliente.trim().isEmpty() || comandas.estaVacia()) {
            return bst;
        }
        String curp = curpCliente.trim().toUpperCase();

        // Primero contamos cuantas comandas pertenecen al cliente
        int cuenta = 0;
        Nodo<Comanda> aux = comandas.getPrimero();
        for (int i = 0; i < comandas.getTamano(); i++) {
            if (aux.getDato().getCurpCliente().equalsIgnoreCase(curp)) {
                cuenta++;
            }
            aux = aux.getSiguiente();
        }
        if (cuenta == 0) {
            return bst;
        }

        // Extraemos en un arreglo temporal para ordenar por fechaApertura (orden de creacion)
        Comanda[] delCliente = new Comanda[cuenta];
        int k = 0;
        aux = comandas.getPrimero();
        for (int i = 0; i < comandas.getTamano(); i++) {
            if (aux.getDato().getCurpCliente().equalsIgnoreCase(curp)) {
                delCliente[k++] = aux.getDato();
            }
            aux = aux.getSiguiente();
        }

        // Ordenamiento por insercion segun fechaApertura (sin java.util)
        for (int i = 1; i < delCliente.length; i++) {
            Comanda clave = delCliente[i];
            int j = i - 1;
            while (j >= 0 && delCliente[j].getFechaApertura().compareTo(clave.getFechaApertura()) > 0) {
                delCliente[j + 1] = delCliente[j];
                j--;
            }
            delCliente[j + 1] = clave;
        }

        // Insertamos en el BST en orden de apertura; si ya quedo estrictamente creciente/decreciente
        // y hay >= 3 nodos con misma fecha, insertamos desde la mediana primero para legibilidad
        for (int i = 0; i < delCliente.length; i++) {
            bst.insertar(delCliente[i]);
        }
        return bst;
    }

    // =========================================================================
    // MODULO 4: RECEPCION Y ASIGNACION DE MESAS (Fila Dinamica de Prioridad)
    // =========================================================================
    public TurnoRecepcion encolarComensal(String curp, int personas) {
        String curpValida = Validador.validarCURP(curp);
        Cliente cliente = buscarClientePorCurp(curpValida);
        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente con CURP " + curpValida + " no esta registrado en la lista de clientes.");
        }
        if (filaRecepcion.existe(t -> t.getCliente().getCurp().equalsIgnoreCase(curpValida))) {
            throw new IllegalStateException(
                    "Turno duplicado: el cliente " + cliente.getNombreCompleto() + " ya tiene un turno activo en espera.");
        }
        TurnoRecepcion turno = new TurnoRecepcion(contadorTurnos++, cliente, personas, Validador.horaActual());
        filaRecepcion.encolar(turno, cliente.getNivelPrioridad());
        return turno;
    }

    public TurnoRecepcion encolarComensalDesdeArchivo(int numeroTurno, String curp, int personas, String hora) {
        String curpValida = Validador.validarCURP(curp);
        Cliente cliente = buscarClientePorCurp(curpValida);
        if (cliente == null) {
            return null;
        }
        if (filaRecepcion.existe(t -> t.getCliente().getCurp().equalsIgnoreCase(curpValida))) {
            return null;
        }
        if (numeroTurno >= contadorTurnos) {
            contadorTurnos = numeroTurno + 1;
        }
        TurnoRecepcion turno = new TurnoRecepcion(numeroTurno, cliente, personas, hora);
        filaRecepcion.encolar(turno, cliente.getNivelPrioridad());
        return turno;
    }

    public TurnoRecepcion asignarMesaSiguiente() {
        return filaRecepcion.desencolar();
    }

    public TurnoRecepcion consultarSiguienteEnEspera() {
        return filaRecepcion.peek();
    }

    // =========================================================================
    // MODULO 5: MOVIMIENTOS, PILA DE DESERCION (10) Y GRAFO DE TRANSFERENCIAS
    // =========================================================================
    private String siguienteIdMovimiento() {
        String id;
        do {
            id = String.format("MOV-%04d", contadorMovimientos++);
        } while (buscarMovimientoPorId(id) != null);
        return id;
    }

    public ConsumoPlatillo registrarConsumo(String folioOrigen, String platillo, int cantidad, double monto) {
        String folio = Validador.validarFolio10(folioOrigen);
        Comanda origen = buscarComandaPorFolio(folio);
        if (origen == null) {
            throw new IllegalArgumentException("La comanda origen " + folio + " no existe.");
        }
        ConsumoPlatillo mov = new ConsumoPlatillo(
                siguienteIdMovimiento(), Validador.fechaHoraActual(), monto, folio, platillo, cantidad);
        origen.sumarSaldo(monto);
        if (Comanda.ESTADO_PAGADA.equalsIgnoreCase(origen.getEstado())) {
            origen.setEstado(Comanda.ESTADO_ABIERTA);
        }
        movimientos.insertarOrdenado(mov);
        pilaDesercion.push(mov);
        regenerarGrafoTransferencias(null);
        return mov;
    }

    public ConsultaCuenta registrarConsulta(String folioOrigen, String observacion) {
        String folio = Validador.validarFolio10(folioOrigen);
        Comanda origen = buscarComandaPorFolio(folio);
        if (origen == null) {
            throw new IllegalArgumentException("La comanda origen " + folio + " no existe.");
        }
        String detalle = (observacion == null || observacion.trim().isEmpty())
                ? "Saldo consultado: $" + String.format("%.2f", origen.getSaldoPendiente())
                : observacion.trim() + " (Saldo: $" + String.format("%.2f", origen.getSaldoPendiente()) + ")";
        ConsultaCuenta mov = new ConsultaCuenta(
                siguienteIdMovimiento(), Validador.fechaHoraActual(), folio, detalle);
        movimientos.insertarOrdenado(mov);
        pilaDesercion.push(mov);
        return mov;
    }

    public CortesiaDescuento registrarCortesia(String folioOrigen, double monto, String motivo) {
        String folio = Validador.validarFolio10(folioOrigen);
        Comanda origen = buscarComandaPorFolio(folio);
        if (origen == null) {
            throw new IllegalArgumentException("La comanda origen " + folio + " no existe.");
        }
        if (monto <= 0.0) {
            throw new IllegalArgumentException("El monto de descuento/cortesia debe ser mayor a $0.00.");
        }
        if (origen.getSaldoPendiente() < monto - 0.0001) {
            throw new IllegalStateException(
                    "Saldo insuficiente en comanda " + folio + " (saldo: $"
                    + String.format("%.2f", origen.getSaldoPendiente()) + ", descuento: $"
                    + String.format("%.2f", monto) + ").");
        }
        CortesiaDescuento mov = new CortesiaDescuento(
                siguienteIdMovimiento(), Validador.fechaHoraActual(), monto, folio, motivo);
        origen.restarSaldo(monto);
        if (origen.getSaldoPendiente() == 0.0) {
            origen.setEstado(Comanda.ESTADO_PAGADA);
        }
        movimientos.insertarOrdenado(mov);
        pilaDesercion.push(mov);
        return mov;
    }

    public TransferenciaComanda registrarTransferencia(String folioOrigen, String folioDestino,
                                                       double monto, String concepto) {
        String fOrig = Validador.validarFolio10(folioOrigen);
        String fDest = Validador.validarFolio10(folioDestino);
        if (fOrig.equals(fDest)) {
            throw new IllegalArgumentException("La comanda destino debe ser distinta a la comanda origen.");
        }
        Comanda origen = buscarComandaPorFolio(fOrig);
        if (origen == null) {
            throw new IllegalArgumentException("La comanda origen " + fOrig + " no existe.");
        }
        Comanda destino = buscarComandaPorFolio(fDest);
        if (destino == null) {
            throw new IllegalArgumentException("La comanda destino " + fDest + " no existe.");
        }
        if (monto <= 0.0) {
            throw new IllegalArgumentException("El monto a transferir debe ser mayor a $0.00.");
        }
        if (origen.getSaldoPendiente() < monto - 0.0001) {
            throw new IllegalStateException(
                    "Saldo insuficiente en comanda origen " + fOrig + " (saldo actual: $"
                    + String.format("%.2f", origen.getSaldoPendiente()) + ").");
        }

        TransferenciaComanda mov = new TransferenciaComanda(
                siguienteIdMovimiento(), Validador.fechaHoraActual(), monto, fOrig, fDest, concepto);
        origen.restarSaldo(monto);
        destino.sumarSaldo(monto);
        if (Comanda.ESTADO_PAGADA.equalsIgnoreCase(destino.getEstado())) {
            destino.setEstado(Comanda.ESTADO_ABIERTA);
        }
        movimientos.insertarOrdenado(mov);
        pilaDesercion.push(mov);
        regenerarGrafoTransferencias(null);
        return mov;
    }

    /**
     * Inserta un movimiento cargado desde archivo (sin alterar saldos porque ya vienen guardados)
     * y lo apila en la Pila de Desercion para reconstruir el historial en memoria.
     */
    public void cargarMovimientoDesdeArchivo(MovimientoComanda mov) {
        movimientos.insertarOrdenado(mov);
        pilaDesercion.push(mov);
        // Sincronizar contador de IDs
        String id = mov.getIdMovimiento();
        if (id.startsWith("MOV-")) {
            try {
                int num = Integer.parseInt(id.substring(4));
                if (num >= contadorMovimientos) {
                    contadorMovimientos = num + 1;
                }
            } catch (NumberFormatException ignored) {
                // ignorar si tiene formato personalizado
            }
        }
    }

    public MovimientoComanda buscarMovimientoPorId(String idMovimiento) {
        if (idMovimiento == null || idMovimiento.trim().isEmpty()) {
            return null;
        }
        final String objetivo = idMovimiento.trim().toUpperCase();
        return movimientos.buscarPorPredicado(m -> m.getIdMovimiento().equalsIgnoreCase(objetivo));
    }

    /**
     * Valida si es viable revertir los saldos de un movimiento antes de eliminarlo o hacer pop.
     */
    private void validarViabilidadReversion(MovimientoComanda mov) {
        Comanda origen = buscarComandaPorFolio(mov.getFolioComandaOrigen());
        if (origen == null) {
            throw new IllegalStateException("No se puede revertir: la comanda origen "
                    + mov.getFolioComandaOrigen() + " ya no existe.");
        }
        if (mov instanceof ConsumoPlatillo) {
            if (origen.getSaldoPendiente() < mov.getMonto() - 0.0001) {
                throw new IllegalStateException(
                        "Reversion bloqueada: revertir el consumo de $" + String.format("%.2f", mov.getMonto())
                        + " dejaria saldo negativo en la comanda " + origen.getFolio()
                        + " (saldo actual: $" + String.format("%.2f", origen.getSaldoPendiente()) + ").");
            }
        } else if (mov instanceof TransferenciaComanda) {
            TransferenciaComanda tr = (TransferenciaComanda) mov;
            Comanda destino = buscarComandaPorFolio(tr.getFolioComandaDestino());
            if (destino == null) {
                throw new IllegalStateException("No se puede revertir: la comanda destino "
                        + tr.getFolioComandaDestino() + " ya no existe.");
            }
            if (destino.getSaldoPendiente() < tr.getMonto() - 0.0001) {
                throw new IllegalStateException(
                        "Reversion bloqueada: la comanda destino " + destino.getFolio()
                        + " no tiene saldo suficiente ($" + String.format("%.2f", destino.getSaldoPendiente())
                        + ") para devolver $" + String.format("%.2f", tr.getMonto()) + ".");
            }
        }
    }

    private void aplicarReversionSaldo(MovimientoComanda mov) {
        Comanda origen = buscarComandaPorFolio(mov.getFolioComandaOrigen());
        if (mov instanceof ConsumoPlatillo) {
            origen.restarSaldo(mov.getMonto());
        } else if (mov instanceof CortesiaDescuento) {
            origen.sumarSaldo(mov.getMonto());
            if (Comanda.ESTADO_PAGADA.equalsIgnoreCase(origen.getEstado())) {
                origen.setEstado(Comanda.ESTADO_ABIERTA);
            }
        } else if (mov instanceof TransferenciaComanda) {
            TransferenciaComanda tr = (TransferenciaComanda) mov;
            Comanda destino = buscarComandaPorFolio(tr.getFolioComandaDestino());
            destino.restarSaldo(tr.getMonto());
            origen.sumarSaldo(tr.getMonto());
            if (Comanda.ESTADO_PAGADA.equalsIgnoreCase(origen.getEstado())) {
                origen.setEstado(Comanda.ESTADO_ABIERTA);
            }
        }
    }

    /**
     * Ejecuta una desercion / cancelacion (pop) del ultimo movimiento en la Pila de Desercion:
     * valida viabilidad, revierte saldos, retira de la pila y de la lista circular, y regenera el grafo.
     */
    public MovimientoComanda revertirUltimoMovimiento() {
        if (pilaDesercion.estaVacia()) {
            throw new IllegalStateException("La pila de desercion esta vacia; no hay movimientos que revertir.");
        }
        MovimientoComanda ultimo = pilaDesercion.peek();
        validarViabilidadReversion(ultimo);

        // Si es viable, procedemos de forma sincronizada
        pilaDesercion.pop();
        aplicarReversionSaldo(ultimo);
        movimientos.eliminarPorPredicado(m -> m.getIdMovimiento().equals(ultimo.getIdMovimiento()));
        regenerarGrafoTransferencias(null);
        return ultimo;
    }

    /**
     * Elimina un movimiento por ID de la lista circular, revierte saldo, sincroniza pila y regenera grafo.
     */
    public MovimientoComanda eliminarMovimientoPorId(String idMovimiento) {
        if (movimientos.estaVacia()) {
            throw new IllegalStateException("La lista de movimientos esta vacia.");
        }
        MovimientoComanda mov = buscarMovimientoPorId(idMovimiento);
        if (mov == null) {
            throw new IllegalArgumentException("No existe un movimiento con ID: " + idMovimiento);
        }
        validarViabilidadReversion(mov);
        aplicarReversionSaldo(mov);
        movimientos.eliminarPorPredicado(m -> m.getIdMovimiento().equals(mov.getIdMovimiento()));
        pilaDesercion.eliminarPorPredicado(m -> m.getIdMovimiento().equals(mov.getIdMovimiento()));
        regenerarGrafoTransferencias(null);
        return mov;
    }

    /**
     * Regenera el Grafo Dirigido y Ponderado de Transferencias a partir de la lista circular de movimientos.
     * @param filtroCurp Si es null o vacio, incluye todas las transferencias del restaurante;
     *                   si tiene CURP, incluye las transferencias donde participe una comanda de ese cliente.
     */
    public void regenerarGrafoTransferencias(String filtroCurp) {
        grafoTransferencias.vaciar();
        if (movimientos.estaVacia()) {
            return;
        }
        boolean filtrar = filtroCurp != null && !filtroCurp.trim().isEmpty()
                && !filtroCurp.trim().equalsIgnoreCase("TODOS");
        String curp = filtrar ? filtroCurp.trim().toUpperCase() : null;

        Nodo<MovimientoComanda> aux = movimientos.getPrimero();
        for (int i = 0; i < movimientos.getTamano(); i++) {
            MovimientoComanda mov = aux.getDato();
            if (mov instanceof TransferenciaComanda) {
                TransferenciaComanda tr = (TransferenciaComanda) mov;
                boolean incluir = true;
                if (filtrar) {
                    Comanda cOrig = buscarComandaPorFolio(tr.getFolioComandaOrigen());
                    Comanda cDest = buscarComandaPorFolio(tr.getFolioComandaDestino());
                    boolean origDeCli = cOrig != null && cOrig.getCurpCliente().equalsIgnoreCase(curp);
                    boolean destDeCli = cDest != null && cDest.getCurpCliente().equalsIgnoreCase(curp);
                    incluir = origDeCli || destDeCli;
                }
                if (incluir) {
                    grafoTransferencias.agregarArista(
                            tr.getFolioComandaOrigen(), tr.getFolioComandaDestino(), tr.getMonto());
                }
            }
            aux = aux.getSiguiente();
        }
    }

    public void vaciarTodo() {
        empleados.vaciar();
        clientes.vaciar();
        comandas.vaciar();
        filaRecepcion.vaciar();
        movimientos.vaciar();
        pilaDesercion.vaciar();
        grafoTransferencias.vaciar();
        contadorTurnos = 1;
        contadorMovimientos = 1;
    }
}
