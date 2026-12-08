// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package logica;

import estructuras.FilaPrioridad;
import estructuras.Nodo;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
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
 * Persistencia en archivos de texto plano mediante java.io (sin java.util ni bases de datos):
 *  - empleados.txt
 *  - clientes.txt
 *  - comandas.txt
 *  - movimientos_comanda.txt
 *  - recepcion.txt
 */
public class PersistenciaArchivos {

    private final File carpetaDatos;

    public PersistenciaArchivos(String rutaCarpeta) {
        this.carpetaDatos = new File(rutaCarpeta);
        if (!this.carpetaDatos.exists()) {
            this.carpetaDatos.mkdirs();
        }
    }

    public File getCarpetaDatos() {
        return carpetaDatos;
    }

    public boolean existenArchivosGuardados() {
        return new File(carpetaDatos, "empleados.txt").exists()
                || new File(carpetaDatos, "clientes.txt").exists();
    }

    // =========================================================================
    // GUARDAR TODOS LOS ARCHIVOS
    // =========================================================================
    public void guardarTodo(SistemaRestaurante sistema) throws IOException {
        if (!carpetaDatos.exists()) {
            carpetaDatos.mkdirs();
        }
        guardarEmpleados(sistema);
        guardarClientes(sistema);
        guardarComandas(sistema);
        guardarMovimientos(sistema);
        guardarRecepcion(sistema);
    }

    private BufferedWriter abrirEscritor(String nombreArchivo) throws IOException {
        File archivo = new File(carpetaDatos, nombreArchivo);
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8));
    }

    private BufferedReader abrirLector(String nombreArchivo) throws IOException {
        File archivo = new File(carpetaDatos, nombreArchivo);
        return new BufferedReader(new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8));
    }

    private void guardarEmpleados(SistemaRestaurante sistema) throws IOException {
        try (BufferedWriter bw = abrirEscritor("empleados.txt")) {
            Nodo<Empleado> aux = sistema.getEmpleados().getPrimero();
            for (int i = 0; i < sistema.getEmpleados().getTamano(); i++) {
                Empleado e = aux.getDato();
                bw.write(Validador.limpiarSeparador(e.getRfc()) + "|"
                        + Validador.limpiarSeparador(e.getNombre()) + "|"
                        + Validador.limpiarSeparador(e.getApellidos()) + "|"
                        + Validador.limpiarSeparador(e.getTelefono()) + "|"
                        + Validador.limpiarSeparador(e.getCorreo()) + "|"
                        + Validador.limpiarSeparador(e.getPuesto()) + "|"
                        + Validador.limpiarSeparador(e.getTurno()) + "|"
                        + e.getSalario());
                bw.newLine();
                aux = aux.getSiguiente();
            }
        }
    }

    private void guardarClientes(SistemaRestaurante sistema) throws IOException {
        try (BufferedWriter bw = abrirEscritor("clientes.txt")) {
            Nodo<Cliente> aux = sistema.getClientes().getPrimero();
            for (int i = 0; i < sistema.getClientes().getTamano(); i++) {
                Cliente c = aux.getDato();
                bw.write(Validador.limpiarSeparador(c.getCurp()) + "|"
                        + Validador.limpiarSeparador(c.getNombre()) + "|"
                        + Validador.limpiarSeparador(c.getApellidos()) + "|"
                        + Validador.limpiarSeparador(c.getTelefono()) + "|"
                        + Validador.limpiarSeparador(c.getCorreo()) + "|"
                        + Validador.limpiarSeparador(c.getTipoCliente()) + "|"
                        + Validador.limpiarSeparador(c.getPreferenciasAlergias()) + "|"
                        + Validador.limpiarSeparador(c.getFechaRegistro()));
                bw.newLine();
                aux = aux.getSiguiente();
            }
        }
    }

    private void guardarComandas(SistemaRestaurante sistema) throws IOException {
        try (BufferedWriter bw = abrirEscritor("comandas.txt")) {
            Nodo<Comanda> aux = sistema.getComandas().getPrimero();
            for (int i = 0; i < sistema.getComandas().getTamano(); i++) {
                Comanda cmd = aux.getDato();
                bw.write(Validador.limpiarSeparador(cmd.getFolio()) + "|"
                        + Validador.limpiarSeparador(cmd.getCurpCliente()) + "|"
                        + Validador.limpiarSeparador(cmd.getRfcEmpleado()) + "|"
                        + cmd.getMesaAsignada() + "|"
                        + Validador.limpiarSeparador(cmd.getEstado()) + "|"
                        + cmd.getSaldoPendiente() + "|"
                        + Validador.limpiarSeparador(cmd.getFechaApertura()));
                bw.newLine();
                aux = aux.getSiguiente();
            }
        }
    }

    private void guardarMovimientos(SistemaRestaurante sistema) throws IOException {
        try (BufferedWriter bw = abrirEscritor("movimientos_comanda.txt")) {
            Nodo<MovimientoComanda> aux = sistema.getMovimientos().getPrimero();
            for (int i = 0; i < sistema.getMovimientos().getTamano(); i++) {
                MovimientoComanda m = aux.getDato();
                String extra1 = "";
                String extra2 = "";
                if (m instanceof ConsumoPlatillo) {
                    ConsumoPlatillo cp = (ConsumoPlatillo) m;
                    extra1 = Validador.limpiarSeparador(cp.getPlatillo());
                    extra2 = String.valueOf(cp.getCantidad());
                } else if (m instanceof ConsultaCuenta) {
                    ConsultaCuenta cc = (ConsultaCuenta) m;
                    extra1 = Validador.limpiarSeparador(cc.getObservacion());
                } else if (m instanceof CortesiaDescuento) {
                    CortesiaDescuento cd = (CortesiaDescuento) m;
                    extra1 = Validador.limpiarSeparador(cd.getMotivo());
                } else if (m instanceof TransferenciaComanda) {
                    TransferenciaComanda tr = (TransferenciaComanda) m;
                    extra1 = Validador.limpiarSeparador(tr.getFolioComandaDestino());
                    extra2 = Validador.limpiarSeparador(tr.getConcepto());
                }
                bw.write(m.getTipoMovimiento() + "|"
                        + Validador.limpiarSeparador(m.getIdMovimiento()) + "|"
                        + Validador.limpiarSeparador(m.getFechaHora()) + "|"
                        + m.getMonto() + "|"
                        + Validador.limpiarSeparador(m.getFolioComandaOrigen()) + "|"
                        + extra1 + "|"
                        + extra2);
                bw.newLine();
                aux = aux.getSiguiente();
            }
        }
    }

    private void guardarRecepcion(SistemaRestaurante sistema) throws IOException {
        try (BufferedWriter bw = abrirEscritor("recepcion.txt")) {
            FilaPrioridad.NodoPrioridad<TurnoRecepcion> aux = sistema.getFilaRecepcion().getFrenteNodo();
            while (aux != null) {
                TurnoRecepcion t = aux.getDato();
                bw.write(t.getNumeroTurno() + "|"
                        + Validador.limpiarSeparador(t.getCliente().getCurp()) + "|"
                        + t.getPersonas() + "|"
                        + Validador.limpiarSeparador(t.getHoraLlegada()));
                bw.newLine();
                aux = aux.getSiguiente();
            }
        }
    }

    // =========================================================================
    // CARGAR TODOS LOS ARCHIVOS Y RECONSTRUIR NODOS EN MEMORIA
    // =========================================================================
    public String cargarTodo(SistemaRestaurante sistema) throws IOException {
        sistema.vaciarTodo();
        int empOk = cargarEmpleados(sistema);
        int cliOk = cargarClientes(sistema);
        int cmdOk = cargarComandas(sistema);
        int movOk = cargarMovimientos(sistema);
        int recOk = cargarRecepcion(sistema);
        sistema.regenerarGrafoTransferencias(null);

        boolean okCirc = sistema.getEmpleados().verificarCircularidad()
                && sistema.getClientes().verificarCircularidad()
                && sistema.getComandas().verificarCircularidad()
                && sistema.getMovimientos().verificarCircularidad();

        return "Datos cargados desde " + carpetaDatos.getPath()
                + " -> Empleados: " + empOk + ", Clientes: " + cliOk
                + ", Comandas: " + cmdOk + ", Movimientos: " + movOk
                + ", Recepcion: " + recOk + " | Enlaces circulares: " + (okCirc ? "VALIDOS" : "REVISAR");
    }

    private int cargarEmpleados(SistemaRestaurante sistema) throws IOException {
        File f = new File(carpetaDatos, "empleados.txt");
        if (!f.exists()) {
            return 0;
        }
        int count = 0;
        try (BufferedReader br = abrirLector("empleados.txt")) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                if (p.length >= 8) {
                    try {
                        sistema.registrarEmpleado(p[0], p[1], p[2], p[3], p[4], p[5], p[6], Double.parseDouble(p[7]));
                        count++;
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return count;
    }

    private int cargarClientes(SistemaRestaurante sistema) throws IOException {
        File f = new File(carpetaDatos, "clientes.txt");
        if (!f.exists()) {
            return 0;
        }
        int count = 0;
        try (BufferedReader br = abrirLector("clientes.txt")) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                if (p.length >= 8) {
                    try {
                        sistema.registrarCliente(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7]);
                        count++;
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return count;
    }

    private int cargarComandas(SistemaRestaurante sistema) throws IOException {
        File f = new File(carpetaDatos, "comandas.txt");
        if (!f.exists()) {
            return 0;
        }
        int count = 0;
        try (BufferedReader br = abrirLector("comandas.txt")) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                if (p.length >= 7) {
                    try {
                        sistema.abrirComanda(p[0], p[1], p[2],
                                Integer.parseInt(p[3]), p[4], Double.parseDouble(p[5]), p[6]);
                        count++;
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return count;
    }

    private int cargarMovimientos(SistemaRestaurante sistema) throws IOException {
        File f = new File(carpetaDatos, "movimientos_comanda.txt");
        if (!f.exists()) {
            return 0;
        }
        int count = 0;
        try (BufferedReader br = abrirLector("movimientos_comanda.txt")) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                if (p.length >= 7) {
                    try {
                        String tipo = p[0];
                        String id = p[1];
                        String fecha = p[2];
                        double monto = Double.parseDouble(p[3]);
                        String origen = p[4];
                        String e1 = p[5];
                        String e2 = p[6];
                        if (sistema.buscarComandaPorFolio(origen) == null) {
                            continue;
                        }
                        MovimientoComanda mov = null;
                        if ("CONSUMO".equalsIgnoreCase(tipo)) {
                            mov = new ConsumoPlatillo(id, fecha, monto, origen, e1, Integer.parseInt(e2));
                        } else if ("CONSULTA".equalsIgnoreCase(tipo)) {
                            mov = new ConsultaCuenta(id, fecha, origen, e1);
                        } else if ("CORTESIA".equalsIgnoreCase(tipo)) {
                            mov = new CortesiaDescuento(id, fecha, monto, origen, e1);
                        } else if ("TRANSFERENCIA".equalsIgnoreCase(tipo)) {
                            if (sistema.buscarComandaPorFolio(e1) != null) {
                                mov = new TransferenciaComanda(id, fecha, monto, origen, e1, e2);
                            }
                        }
                        if (mov != null) {
                            sistema.cargarMovimientoDesdeArchivo(mov);
                            count++;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return count;
    }

    private int cargarRecepcion(SistemaRestaurante sistema) throws IOException {
        File f = new File(carpetaDatos, "recepcion.txt");
        if (!f.exists()) {
            return 0;
        }
        int count = 0;
        try (BufferedReader br = abrirLector("recepcion.txt")) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                if (p.length >= 4) {
                    try {
                        TurnoRecepcion t = sistema.encolarComensalDesdeArchivo(
                                Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]), p[3]);
                        if (t != null) {
                            count++;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return count;
    }

    // =========================================================================
    // DATOS DE DEMOSTRACION INICIALES (cuando no existen archivos .txt previos)
    // =========================================================================
    public void cargarDatosInicialesDemo(SistemaRestaurante sistema) {
        sistema.vaciarTodo();

        // Modulo 1: Empleados (ordenados lexicograficamente por RFC en la lista circular)
        sistema.registrarEmpleado("GARC900412H71", "Carlos", "Garcia Ruiz", "3312001122",
                "carlos.garcia@restaurante.mx", "Mesero Senior", "Matutino", 11500.0);
        sistema.registrarEmpleado("MOSA020819K12", "Santiago", "Moreno Sotelo", "3314558899",
                "santiago.moreno@restaurante.mx", "Gerente de Piso", "Vespertino", 18500.0);
        sistema.registrarEmpleado("LOPE951103M88", "Lucia", "Lopez Mendoza", "3318993344",
                "lucia.lopez@restaurante.mx", "Mesera", "Vespertino", 10200.0);
        sistema.registrarEmpleado("VEGA980225R45", "Diego", "Vega Torres", "3317765544",
                "diego.vega@restaurante.mx", "Hostess / Caja", "Nocturno", 9800.0);

        // Modulo 2: Clientes (ordenados alfabeticamente por CURP; incluye los 3 niveles de prioridad)
        sistema.registrarCliente("GARM880514HJCRRN01", "Mariana", "Garcia Morales", "3311112233",
                "mariana.g@correo.mx", Cliente.TIPO_VIP, "Sin gluten", "2026-10-05");
        sistema.registrarCliente("PERJ920320MJCLPZ04", "Jorge", "Perez Jimenez", "3312223344",
                "jorge.p@correo.mx", Cliente.TIPO_RESERVACION, "Alergia a mariscos", "2026-10-12");
        sistema.registrarCliente("RODA970910MJCRMS07", "Andrea", "Rodriguez Diaz", "3313334455",
                "andrea.r@correo.mx", Cliente.TIPO_GENERAL, "Ninguna", "2026-11-01");
        sistema.registrarCliente("SANC901122HJCLNR02", "Valeria", "Sanchez Castro", "3314445566",
                "valeria.s@correo.mx", Cliente.TIPO_VIP, "Vegetariana", "2026-11-10");
        sistema.registrarCliente("TORL950708MJCTRN09", "Luis", "Torres Navarro", "3315556677",
                "luis.t@correo.mx", Cliente.TIPO_GENERAL, "Sin lactosa", "2026-11-18");

        // Modulo 3: Comandas con folios unicos de 10 digitos (multiples comandas para Mariana -> BST rico)
        sistema.abrirComanda("5000001001", "GARM880514HJCRRN01", "GARC900412H71", 4, Comanda.ESTADO_ABIERTA, 0.0, "2026-11-30 13:00:00");
        sistema.abrirComanda("3000001002", "GARM880514HJCRRN01", "LOPE951103M88", 5, Comanda.ESTADO_ABIERTA, 0.0, "2026-11-30 13:05:00");
        sistema.abrirComanda("7000001003", "GARM880514HJCRRN01", "MOSA020819K12", 6, Comanda.ESTADO_ABIERTA, 0.0, "2026-11-30 13:10:00");
        sistema.abrirComanda("2000001004", "GARM880514HJCRRN01", "GARC900412H71", 2, Comanda.ESTADO_PAGADA, 0.0, "2026-11-30 13:15:00");
        sistema.abrirComanda("4000001005", "GARM880514HJCRRN01", "LOPE951103M88", 8, Comanda.ESTADO_ABIERTA, 0.0, "2026-11-30 13:20:00");
        sistema.abrirComanda("6000002001", "PERJ920320MJCLPZ04", "MOSA020819K12", 10, Comanda.ESTADO_ABIERTA, 0.0, "2026-11-30 13:25:00");
        sistema.abrirComanda("8000003001", "SANC901122HJCLNR02", "GARC900412H71", 12, Comanda.ESTADO_ABIERTA, 0.0, "2026-11-30 13:30:00");

        // Modulo 4: Recepcion (inserta en desorden de prioridad para demostrar reordenamiento automatico + FIFO)
        sistema.encolarComensal("RODA970910MJCRMS07", 2); // General (P3)
        sistema.encolarComensal("PERJ920320MJCLPZ04", 4); // Reservacion (P2)
        sistema.encolarComensal("SANC901122HJCLNR02", 3); // VIP (P1) -> pasa al frente
        sistema.encolarComensal("GARM880514HJCRRN01", 2); // VIP (P1) -> FIFO detras de Valeria

        // Modulo 5: Movimientos polimorficos (Consumo, Consulta, Cortesia y Transferencias -> Grafo + Pila)
        sistema.registrarConsumo("5000001001", "Hamburguesa Artesanal BBQ", 2, 420.0);
        sistema.registrarConsumo("3000001002", "Costillas a la Parrilla", 1, 380.0);
        sistema.registrarConsumo("6000002001", "Pasta Alfredo con Pollo", 2, 340.0);
        sistema.registrarConsulta("5000001001", "Cliente solicito subtotal");
        sistema.registrarCortesia("5000001001", 50.0, "Membresia VIP 10%");
        sistema.registrarTransferencia("5000001001", "3000001002", 120.0, "Division de entradas");
        sistema.registrarTransferencia("3000001002", "7000001003", 150.0, "Postres a mesa 6");
        sistema.registrarTransferencia("6000002001", "8000003001", 90.0, "Bebidas compartidas");
        sistema.registrarTransferencia("7000001003", "8000003001", 75.0, "Cafe grupal");
    }
}
