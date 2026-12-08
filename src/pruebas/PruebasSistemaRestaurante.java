// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package pruebas;

import estructuras.ArbolBST;
import logica.PersistenciaArchivos;
import logica.SistemaRestaurante;
import modelo.Cliente;
import modelo.Comanda;
import modelo.MovimientoComanda;
import modelo.TurnoRecepcion;

/**
 * Pruebas integrales automatizadas de los 5 modulos, las estructuras dinamicas genericas,
 * las validaciones de integridad referencial y la persistencia en archivos java.io.
 */
public class PruebasSistemaRestaurante {

    private static int total = 0;
    private static int ok = 0;

    private static void check(String desc, boolean cond) {
        total++;
        if (cond) {
            ok++;
            System.out.println("[OK]    " + desc);
        } else {
            System.out.println("[FALLO] " + desc);
        }
    }

    private static void checkEx(String desc, Runnable accion) {
        total++;
        try {
            accion.run();
            System.out.println("[FALLO] " + desc + " (no lanzo excepcion)");
        } catch (Exception ex) {
            ok++;
            System.out.println("[OK]    " + desc + " -> " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== PRUEBAS INTEGRALES PROYECTO FINAL 4 RESTAURANTE (Equipo E03: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo) ===");
        SistemaRestaurante sis = new SistemaRestaurante();
        PersistenciaArchivos per = new PersistenciaArchivos("datos_test");
        per.cargarDatosInicialesDemo(sis);

        // Modulo 1: Empleados
        check("M1: 4 empleados cargados", sis.getEmpleados().getTamano() == 4);
        check("M1: orden lexicografico RFC (primero GARC..., ultimo VEGA...)",
                sis.getEmpleados().getPrimero().getDato().getRfc().startsWith("GARC")
                && sis.getEmpleados().getUltimo().getDato().getRfc().startsWith("VEGA"));
        check("M1: circularidad empleados verificada", sis.getEmpleados().verificarCircularidad());
        checkEx("M1: rechaza RFC invalido", () -> sis.registrarEmpleado("123", "A", "B", "3311223344", "a@b.mx", "M", "Matutino", 5000));
        checkEx("M1: rechaza RFC duplicado", () -> sis.registrarEmpleado("MOSA020819K12", "X", "Y", "3311223344", "a@b.mx", "M", "Matutino", 5000));
        checkEx("M1: rechaza salario negativo", () -> sis.registrarEmpleado("AAAA900101AA1", "X", "Y", "3311223344", "a@b.mx", "M", "Matutino", -10));
        sis.registrarEmpleado("AAAA900101AA1", "Temporal", "Prueba", "3311223344", "t@b.mx", "Ayudante", "Matutino", 6000);
        check("M1: insercion ordenada al inicio (AAAA...)", sis.getEmpleados().getPrimero().getDato().getRfc().equals("AAAA900101AA1"));
        sis.eliminarEmpleado("AAAA900101AA1");
        check("M1: eliminacion reajusta circularidad", sis.getEmpleados().verificarCircularidad() && sis.getEmpleados().getTamano() == 4);

        // Modulo 2: Clientes + Integridad referencial
        check("M2: 5 clientes cargados ordenados por CURP", sis.getClientes().getTamano() == 5
                && sis.getClientes().getPrimero().getDato().getCurp().startsWith("GARM")
                && sis.getClientes().getUltimo().getDato().getCurp().startsWith("TORL"));
        checkEx("M2: rechaza CURP invalida", () -> sis.registrarCliente("MALCURP", "A", "B", "3311223344", "a@b.mx", Cliente.TIPO_GENERAL, "", ""));
        checkEx("M2: bloquea eliminar cliente con comandas activas", () -> sis.eliminarCliente("GARM880514HJCRRN01"));
        checkEx("M2: bloquea eliminar cliente con turno pendiente en recepcion", () -> sis.eliminarCliente("RODA970910MJCRMS07"));
        sis.eliminarCliente("TORL950708MJCTRN09"); // Sin comandas ni turnos -> debe permitir
        check("M2: permite eliminar cliente libre y conserva anillo", sis.getClientes().getTamano() == 4 && sis.getClientes().verificarCircularidad());

        // Modulo 3: Comandas + BST
        String folioAuto = sis.generarFolioUnico10Digitos();
        check("M3: folio generado tiene 10 digitos unicos", folioAuto.matches("\\d{10}"));
        checkEx("M3: bloquea abrir comanda sin cliente existente",
                () -> sis.abrirComanda(folioAuto, "ZZZZ990101HJCZZZ01", "GARC900412H71", 1, Comanda.ESTADO_ABIERTA, 0, null));
        checkEx("M3: bloquea eliminar comanda con saldo > $0.00", () -> sis.eliminarComanda("5000001001"));
        sis.eliminarComanda("2000001004"); // Saldo $0.00 -> debe permitir
        check("M3: permite eliminar comanda con saldo $0.00", sis.buscarComandaPorFolio("2000001004") == null);
        ArbolBST<Comanda> bst = sis.construirArbolComandasCliente("GARM880514HJCRRN01");
        check("M3: BST dinamico de Mariana tiene 4 nodos y profundidad >= 3", bst.getTamano() == 4 && bst.profundidad() >= 3);
        check("M3: BST InOrden, PreOrden, PostOrden generados",
                bst.recorridoInOrden().contains("3000001002")
                && bst.recorridoPreOrden().startsWith("Folio: 5000001001")
                && bst.recorridoPostOrden().contains("7000001003"));

        // Modulo 4: Fila de Prioridad
        check("M4: fila tiene 4 comensales", sis.getFilaRecepcion().getTamano() == 4);
        TurnoRecepcion primero = sis.consultarSiguienteEnEspera();
        check("M4: frente es VIP Valeria (P1, FIFO antes de Mariana)", primero.getCliente().getCurp().equals("SANC901122HJCLNR02"));
        checkEx("M4: bloquea turno duplicado simultaneo", () -> sis.encolarComensal("SANC901122HJCLNR02", 2));
        TurnoRecepcion t1 = sis.asignarMesaSiguiente();
        TurnoRecepcion t2 = sis.asignarMesaSiguiente();
        TurnoRecepcion t3 = sis.asignarMesaSiguiente();
        TurnoRecepcion t4 = sis.asignarMesaSiguiente();
        check("M4: orden estricto P1(Valeria) -> P1(Mariana) -> P2(Jorge) -> P3(Andrea)",
                t1.getPrioridad() == 1 && t2.getPrioridad() == 1 && t3.getPrioridad() == 2 && t4.getPrioridad() == 3);
        checkEx("M4: control de underflow en fila vacia", () -> sis.asignarMesaSiguiente());

        // Modulo 5: Movimientos + Pila(10) + Grafo + Reversion sincronizada
        int movAntes = sis.getMovimientos().getTamano();
        check("M5: grafo tiene vertices y aristas", sis.getGrafoTransferencias().getNumVertices() == 5
                && sis.getGrafoTransferencias().getNumAristas() == 4);
        String bfs = sis.getGrafoTransferencias().recorridoBFS("5000001001");
        String dfs = sis.getGrafoTransferencias().recorridoDFS("5000001001");
        check("M5: BFS alcanza 8000003001 desde 5000001001", bfs.contains("8000003001"));
        check("M5: DFS alcanza 8000003001 desde 5000001001", dfs.contains("8000003001"));
        checkEx("M5: bloquea transferencia a misma comanda", () -> sis.registrarTransferencia("5000001001", "5000001001", 10, "x"));
        checkEx("M5: bloquea descuento mayor al saldo", () -> sis.registrarCortesia("5000001001", 99999, "x"));

        // Probar acotamiento estricto de la Pila a 10 elementos (al ingresar 11o descarta la base)
        sis.registrarConsumo("5000001001", "Agua Mineral", 1, 35.0);
        sis.registrarConsumo("5000001001", "Cafe Espresso", 1, 45.0);
        sis.registrarConsumo("5000001001", "Pay de Limon", 1, 80.0);
        check("M5: Pila acotada estrictamente a maximo 10 elementos", sis.getPilaDesercion().getTamano() == 10);

        // Probar reversion (pop) sincronizada
        double saldoAntesRev = sis.buscarComandaPorFolio("5000001001").getSaldoPendiente();
        MovimientoComanda rev = sis.revertirUltimoMovimiento();
        double saldoDespuesRev = sis.buscarComandaPorFolio("5000001001").getSaldoPendiente();
        check("M5: pop revierte saldo, retira de pila y de lista circular",
                rev.getMonto() == 80.0
                && Math.abs((saldoAntesRev - 80.0) - saldoDespuesRev) < 0.01
                && sis.getPilaDesercion().getTamano() == 9
                && sis.getMovimientos().getTamano() == movAntes + 2);

        // Persistencia java.io
        per.guardarTodo(sis);
        SistemaRestaurante sis2 = new SistemaRestaurante();
        String resumenCarga = per.cargarTodo(sis2);
        System.out.println("[PERSISTENCIA] " + resumenCarga);
        check("Persistencia: recarga exacta de empleados, clientes, comandas, movimientos y grafo",
                sis2.getEmpleados().getTamano() == sis.getEmpleados().getTamano()
                && sis2.getClientes().getTamano() == sis.getClientes().getTamano()
                && sis2.getComandas().getTamano() == sis.getComandas().getTamano()
                && sis2.getMovimientos().getTamano() == sis.getMovimientos().getTamano()
                && sis2.getGrafoTransferencias().getNumAristas() == sis.getGrafoTransferencias().getNumAristas());

        System.out.println("\nRESULTADO FINAL: " + ok + " / " + total + " pruebas superadas.");
        if (ok != total) {
            System.exit(1);
        }
    }
}
