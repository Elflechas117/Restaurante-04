// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package vista;

import estructuras.ListaCircularOrdenada;
import estructuras.Nodo;
import estructuras.PilaAcotada;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import logica.SistemaRestaurante;
import logica.Validador;
import modelo.Cliente;
import modelo.Comanda;
import modelo.MovimientoComanda;

/**
 * Modulo 5: Movimientos en Comanda (Lista Circular Ordenada por Fecha),
 * Pila Dinamica de Desercion / Cancelacion (ultimos 10 movimientos)
 * y Grafo Dirigido Ponderado de Transferencias con lienzo vectorial y BFS/DFS.
 */
public class PanelModuloMovimientos extends JPanel {

    private final SistemaRestaurante sistema;
    private final Runnable onCambio;

    private final JComboBox<String> cmbTipoMov = new JComboBox<>(new String[] {
        "Consumo de Platillo", "Consulta de Cuenta", "Cortesía / Descuento", "Transferencia / División"
    });
    private final JComboBox<String> cmbOrigen = new JComboBox<>();
    private final JComboBox<String> cmbDestino = new JComboBox<>();
    private final JTextField txtMonto = new JTextField("100.00", 8);
    private final JTextField txtDetalle = new JTextField("Hamburguesa Clásica", 16);
    private final JTextField txtCantidad = new JTextField("1", 4);
    private final JTextField txtFiltroFolio = new JTextField(12);
    private final JTextField txtBuscarId = new JTextField(10);

    private final JComboBox<String> cmbFiltroGrafo = new JComboBox<>();
    private final JComboBox<String> cmbOrigenGrafo = new JComboBox<>();

    private final DefaultTableModel modeloLista;
    private final JTable tablaLista;
    private final DefaultTableModel modeloPila;
    private final JTable tablaPila;
    private final PanelGrafoTransferencias panelGrafo = new PanelGrafoTransferencias();

    private final JLabel lblInfoLista = new JLabel("Movimientos: 0");
    private final JLabel lblInfoPila = new JLabel("Pila Deserción: 0 / 10");
    private final JTextArea txtConsola = new JTextArea(4, 40);

    private boolean actualizandoCombos = false;

    public PanelModuloMovimientos(SistemaRestaurante sistema, Runnable onCambio) {
        this.sistema = sistema;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        // ---------------------------------------------------------------------
        // Formulario superior de Movimientos (Herencia Nivel 1: MovimientoComanda)
        // ---------------------------------------------------------------------
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Registrar Movimiento en Comanda (Herencia Nivel 1: Consumo, Consulta, Cortesía, Transferencia)"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 5, 3, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        agregar(pnlForm, gc, 0, 0, "Tipo:", cmbTipoMov);
        agregar(pnlForm, gc, 2, 0, "Comanda Origen:", cmbOrigen);
        agregar(pnlForm, gc, 4, 0, "Comanda Destino:", cmbDestino);
        agregar(pnlForm, gc, 6, 0, "Monto ($):", txtMonto);

        agregar(pnlForm, gc, 0, 1, "Platillo/Motivo:", txtDetalle);
        agregar(pnlForm, gc, 2, 1, "Cantidad:", txtCantidad);
        agregar(pnlForm, gc, 4, 1, "Filtrar Folio:", txtFiltroFolio);
        agregar(pnlForm, gc, 6, 1, "ID Mov.:", txtBuscarId);

        cmbTipoMov.addActionListener(e -> actualizarEstadoCamposTipo());

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        JButton btnRegistrar = new JButton("Registrar Movimiento");
        JButton btnRevertir = new JButton("Deserción / Revertir Último (POP)");
        JButton btnPeekPila = new JButton("Ver Tope Pila (PEEK)");
        JButton btnFiltrar = new JButton("Filtrar por Folio");
        JButton btnQuitarFiltro = new JButton("Ver Todos");
        JButton btnBuscarId = new JButton("Buscar ID");
        JButton btnEliminarId = new JButton("Eliminar ID");
        JButton btnAnt = new JButton("<< Ant");
        JButton btnSig = new JButton("Sig >>");
        JButton btnCiclo = new JButton("Ciclo");

        btnRevertir.setBackground(new Color(255, 224, 220));
        pnlBotones.add(btnRegistrar);
        pnlBotones.add(btnRevertir);
        pnlBotones.add(btnPeekPila);
        pnlBotones.add(btnFiltrar);
        pnlBotones.add(btnQuitarFiltro);
        pnlBotones.add(btnBuscarId);
        pnlBotones.add(btnEliminarId);
        pnlBotones.add(btnAnt);
        pnlBotones.add(btnSig);
        pnlBotones.add(btnCiclo);

        JPanel pnlNorte = new JPanel(new BorderLayout(4, 4));
        pnlNorte.add(pnlForm, BorderLayout.CENTER);
        pnlNorte.add(pnlBotones, BorderLayout.SOUTH);
        add(pnlNorte, BorderLayout.NORTH);

        // ---------------------------------------------------------------------
        // Centro: Izquierda (Lista Circular + Pila Desercion), Derecha (Grafo)
        // ---------------------------------------------------------------------
        modeloLista = new DefaultTableModel(
                new String[] { "ID", "Fecha/Hora", "Tipo", "Origen", "Monto", "Detalle", "Cursor" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaLista = new JTable(modeloLista);
        tablaLista.setRowHeight(21);
        tablaLista.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaLista.getSelectedRow() >= 0) {
                txtBuscarId.setText(String.valueOf(modeloLista.getValueAt(tablaLista.getSelectedRow(), 0)));
            }
        });

        JPanel pnlLista = new JPanel(new BorderLayout(3, 3));
        pnlLista.setBorder(BorderFactory.createTitledBorder("Lista Dinámica Circular Ordenada por Fecha"));
        lblInfoLista.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblInfoLista.setForeground(new Color(25, 75, 130));
        pnlLista.add(lblInfoLista, BorderLayout.NORTH);
        pnlLista.add(new JScrollPane(tablaLista), BorderLayout.CENTER);

        modeloPila = new DefaultTableModel(
                new String[] { "Nivel LIFO", "ID", "Tipo", "Origen", "Monto", "Detalle" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaPila = new JTable(modeloPila);
        tablaPila.setRowHeight(21);

        JPanel pnlPila = new JPanel(new BorderLayout(3, 3));
        pnlPila.setBorder(BorderFactory.createTitledBorder("Pila Dinámica de Deserción / Cancelación (Máx. 10 — Tope arriba)"));
        lblInfoPila.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblInfoPila.setForeground(new Color(150, 45, 30));
        pnlPila.add(lblInfoPila, BorderLayout.NORTH);
        pnlPila.add(new JScrollPane(tablaPila), BorderLayout.CENTER);

        JSplitPane splitIzq = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pnlLista, pnlPila);
        splitIzq.setResizeWeight(0.55);

        // Panel derecho: Grafo de Transferencias + controles BFS / DFS
        JPanel pnlDer = new JPanel(new BorderLayout(4, 4));
        pnlDer.setBorder(BorderFactory.createTitledBorder("Grafo Dirigido Ponderado de Transferencias (Tiempo Real)"));

        JPanel pnlCtrlGrafo = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        JButton btnBfs = new JButton("Recorrido BFS");
        JButton btnDfs = new JButton("Recorrido DFS");
        pnlCtrlGrafo.add(new JLabel("Cliente:"));
        pnlCtrlGrafo.add(cmbFiltroGrafo);
        pnlCtrlGrafo.add(new JLabel("Inicio:"));
        pnlCtrlGrafo.add(cmbOrigenGrafo);
        pnlCtrlGrafo.add(btnBfs);
        pnlCtrlGrafo.add(btnDfs);

        pnlDer.add(pnlCtrlGrafo, BorderLayout.NORTH);
        pnlDer.add(panelGrafo, BorderLayout.CENTER);

        JSplitPane splitCentro = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, splitIzq, pnlDer);
        splitCentro.setResizeWeight(0.54);
        add(splitCentro, BorderLayout.CENTER);

        // Consola inferior
        txtConsola.setEditable(false);
        txtConsola.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrConsola = new JScrollPane(txtConsola);
        scrConsola.setBorder(BorderFactory.createTitledBorder("Resultados de Movimientos, Reversiones (POP) y Recorridos BFS / DFS"));
        add(scrConsola, BorderLayout.SOUTH);

        // Eventos
        btnRegistrar.addActionListener(e -> accionRegistrar());
        btnRevertir.addActionListener(e -> accionRevertirPop());
        btnPeekPila.addActionListener(e -> accionPeekPila());
        btnFiltrar.addActionListener(e -> refrescarTablaLista(txtFiltroFolio.getText().trim()));
        btnQuitarFiltro.addActionListener(e -> {
            txtFiltroFolio.setText("");
            refrescarTablaLista("");
        });
        btnBuscarId.addActionListener(e -> accionBuscarId());
        btnEliminarId.addActionListener(e -> accionEliminarId());
        btnAnt.addActionListener(e -> accionNavegar(false));
        btnSig.addActionListener(e -> accionNavegar(true));
        btnCiclo.addActionListener(e -> {
            txtConsola.setText("=== CICLO COMPLETO DE MOVIMIENTOS ===\n"
                    + sistema.getMovimientos().recorrerCicloCompleto());
            txtConsola.setCaretPosition(0);
        });
        cmbFiltroGrafo.addActionListener(e -> {
            if (!actualizandoCombos) {
                actualizarGrafoVista();
            }
        });
        btnBfs.addActionListener(e -> accionRecorridoGrafo(true));
        btnDfs.addActionListener(e -> accionRecorridoGrafo(false));

        actualizarEstadoCamposTipo();
    }

    private void agregar(JPanel p, GridBagConstraints gc, int col, int row, String etiq, java.awt.Component comp) {
        gc.gridx = col;
        gc.gridy = row;
        gc.weightx = 0.0;
        p.add(new JLabel(etiq), gc);
        gc.gridx = col + 1;
        gc.weightx = 1.0;
        p.add(comp, gc);
    }

    private void actualizarEstadoCamposTipo() {
        int idx = cmbTipoMov.getSelectedIndex();
        boolean esConsumo = (idx == 0);
        boolean esConsulta = (idx == 1);
        boolean esTransferencia = (idx == 3);

        cmbDestino.setEnabled(esTransferencia);
        txtCantidad.setEnabled(esConsumo);
        txtMonto.setEnabled(!esConsulta);
        if (esConsulta) {
            txtMonto.setText("0.00");
        }
    }

    private String extraerClave(JComboBox<String> combo) {
        Object sel = combo.getSelectedItem();
        if (sel == null) {
            return "";
        }
        String s = sel.toString();
        int idx = s.indexOf(" - ");
        return (idx > 0) ? s.substring(0, idx).trim() : s.trim();
    }

    private void accionRegistrar() {
        try {
            String folioOrigen = extraerClave(cmbOrigen);
            if (folioOrigen.isEmpty()) {
                throw new IllegalStateException("Debe abrir al menos una comanda antes de registrar movimientos.");
            }
            int idx = cmbTipoMov.getSelectedIndex();
            MovimientoComanda creado;
            if (idx == 0) {
                // ConsumoPlatillo
                double monto = Validador.parsearMontoPositivo(txtMonto.getText(), "Monto");
                int cant = Validador.parsearEnteroPositivo(txtCantidad.getText(), "Cantidad");
                String platillo = Validador.validarNoVacio(txtDetalle.getText(), "Platillo");
                creado = sistema.registrarConsumo(folioOrigen, platillo, cant, monto);
            } else if (idx == 1) {
                // ConsultaCuenta
                creado = sistema.registrarConsulta(folioOrigen, txtDetalle.getText());
            } else if (idx == 2) {
                // CortesiaDescuento
                double monto = Validador.parsearMontoPositivo(txtMonto.getText(), "Monto");
                creado = sistema.registrarCortesia(folioOrigen, monto, txtDetalle.getText());
            } else {
                // TransferenciaComanda
                String folioDestino = extraerClave(cmbDestino);
                double monto = Validador.parsearMontoPositivo(txtMonto.getText(), "Monto");
                creado = sistema.registrarTransferencia(folioOrigen, folioDestino, monto, txtDetalle.getText());
            }

            txtConsola.setText("Movimiento registrado (Lista Circular + Pila Deserción + Grafo actualizados):\n"
                    + creado.toString());
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registrar Movimiento", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionRevertirPop() {
        try {
            MovimientoComanda rev = sistema.revertirUltimoMovimiento();
            txtConsola.setText("DESERCIÓN / REVERSIÓN (POP) EJECUTADA CORRECTAMENTE:\n"
                    + "Se revirtieron saldos, se retiró de la Pila y de la Lista Circular, y se regeneró el Grafo:\n"
                    + rev.toString());
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Reversión / Deserción (POP)", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionPeekPila() {
        try {
            MovimientoComanda tope = sistema.getPilaDesercion().peek();
            txtConsola.setText("PEEK PILA DE DESERCIÓN (último movimiento reversible):\n" + tope.toString());
            JOptionPane.showMessageDialog(this, "Tope de la Pila de Deserción:\n" + tope.toString(),
                    "PEEK Pila", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pila Vacía", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionBuscarId() {
        try {
            if (sistema.getMovimientos().estaVacia()) {
                throw new IllegalStateException("La lista de movimientos está vacía.");
            }
            String id = Validador.validarNoVacio(txtBuscarId.getText(), "ID Movimiento");
            MovimientoComanda mov = sistema.buscarMovimientoPorId(id);
            if (mov == null) {
                JOptionPane.showMessageDialog(this, "No se encontró el movimiento: " + id, "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
            } else {
                refrescarTablaLista(txtFiltroFolio.getText().trim());
                txtConsola.setText("Movimiento encontrado:\n" + mov.toString());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Buscar Movimiento", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionEliminarId() {
        try {
            String id = Validador.validarNoVacio(txtBuscarId.getText(), "ID Movimiento");
            MovimientoComanda mov = sistema.eliminarMovimientoPorId(id);
            txtConsola.setText("Movimiento eliminado de Lista y Pila (saldos revertidos y Grafo regenerado):\n" + mov.toString());
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Eliminar Movimiento", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionNavegar(boolean adelante) {
        try {
            ListaCircularOrdenada<MovimientoComanda> lista = sistema.getMovimientos();
            MovimientoComanda mov = adelante ? lista.navegarSiguiente() : lista.navegarAnterior();
            txtBuscarId.setText(mov.getIdMovimiento());
            refrescarTablaLista(txtFiltroFolio.getText().trim());
            txtConsola.setText("Navegación cíclica de movimientos:\n" + mov.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Navegación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionRecorridoGrafo(boolean esBfs) {
        String folio = extraerClave(cmbOrigenGrafo);
        if (folio.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay comandas seleccionadas para el recorrido del grafo.");
            return;
        }
        String res = esBfs
                ? sistema.getGrafoTransferencias().recorridoBFS(folio)
                : sistema.getGrafoTransferencias().recorridoDFS(folio);
        txtConsola.setText("=== RECORRIDO DEL GRAFO DE TRANSFERENCIAS ===\n" + res);
        txtConsola.setCaretPosition(0);
    }

    private void actualizarGrafoVista() {
        String curp = extraerClave(cmbFiltroGrafo);
        if ("TODOS".equalsIgnoreCase(curp) || curp.isEmpty()) {
            sistema.regenerarGrafoTransferencias(null);
            panelGrafo.actualizarGrafo(sistema.getGrafoTransferencias(), "Todas las comandas");
        } else {
            sistema.regenerarGrafoTransferencias(curp);
            Cliente cli = sistema.buscarClientePorCurp(curp);
            String tit = (cli != null) ? cli.getNombreCompleto() : curp;
            panelGrafo.actualizarGrafo(sistema.getGrafoTransferencias(), "Cliente: " + tit);
        }
    }

    private void refrescarTablaLista(String filtroFolio) {
        modeloLista.setRowCount(0);
        ListaCircularOrdenada<MovimientoComanda> lista = sistema.getMovimientos();
        int idxAct = lista.getIndiceActual();
        Nodo<MovimientoComanda> aux = lista.getPrimero();
        int mostrados = 0;
        for (int i = 0; i < lista.getTamano(); i++) {
            MovimientoComanda m = aux.getDato();
            boolean coincide = filtroFolio == null || filtroFolio.isEmpty()
                    || m.getFolioComandaOrigen().contains(filtroFolio)
                    || m.getDetalle().contains(filtroFolio);
            if (coincide) {
                modeloLista.addRow(new Object[] {
                    m.getIdMovimiento(), m.getFechaHora(), m.getTipoMovimiento(),
                    m.getFolioComandaOrigen(), String.format("$%.2f", m.getMonto()),
                    m.getDetalle(), (i == idxAct) ? "<==" : ""
                });
                mostrados++;
            }
            aux = aux.getSiguiente();
        }
        lblInfoLista.setText("Total en Lista Circular: " + lista.getTamano()
                + (filtroFolio != null && !filtroFolio.isEmpty() ? " (Filtrados: " + mostrados + ")" : "")
                + " | Anillo válido: " + (lista.verificarCircularidad() ? "SÍ" : "NO"));
    }

    private void refrescarTablaPila() {
        modeloPila.setRowCount(0);
        PilaAcotada<MovimientoComanda> pila = sistema.getPilaDesercion();
        Nodo<MovimientoComanda> aux = pila.getTopeNodo();
        int nivel = 1;
        while (aux != null) {
            MovimientoComanda m = aux.getDato();
            String etiqueta = (nivel == 1) ? "TOPE (#1)" : "#" + nivel;
            modeloPila.addRow(new Object[] {
                etiqueta, m.getIdMovimiento(), m.getTipoMovimiento(),
                m.getFolioComandaOrigen(), String.format("$%.2f", m.getMonto()), m.getDetalle()
            });
            aux = aux.getSiguiente();
            nivel++;
        }
        lblInfoPila.setText("Pila de Deserción LIFO: " + pila.getTamano() + " / " + pila.getCapacidadMaxima()
                + " (al ingresar el 11° se descarta la base)");
    }

    private void seleccionarPrefijo(JComboBox<String> combo, String prefijo) {
        if (prefijo == null || prefijo.isEmpty()) return;
        for (int i = 0; i < combo.getItemCount(); i++) {
            String it = combo.getItemAt(i);
            if (it != null && it.startsWith(prefijo)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    public void refrescar() {
        actualizandoCombos = true;
        String prevOrig = extraerClave(cmbOrigen);
        String prevDest = extraerClave(cmbDestino);
        String prevFilt = extraerClave(cmbFiltroGrafo);
        String prevIniG = extraerClave(cmbOrigenGrafo);

        cmbOrigen.removeAllItems();
        cmbDestino.removeAllItems();
        cmbOrigenGrafo.removeAllItems();
        Nodo<Comanda> auxCmd = sistema.getComandas().getPrimero();
        for (int i = 0; i < sistema.getComandas().getTamano(); i++) {
            Comanda c = auxCmd.getDato();
            String item = c.getFolio() + " - M" + c.getMesaAsignada() + " ($" + String.format("%.2f", c.getSaldoPendiente()) + ")";
            cmbOrigen.addItem(item);
            cmbDestino.addItem(item);
            cmbOrigenGrafo.addItem(c.getFolio());
            auxCmd = auxCmd.getSiguiente();
        }

        cmbFiltroGrafo.removeAllItems();
        cmbFiltroGrafo.addItem("TODOS - Todas las comandas");
        Nodo<Cliente> auxCli = sistema.getClientes().getPrimero();
        for (int i = 0; i < sistema.getClientes().getTamano(); i++) {
            Cliente c = auxCli.getDato();
            cmbFiltroGrafo.addItem(c.getCurp() + " - " + c.getNombreCompleto());
            auxCli = auxCli.getSiguiente();
        }

        seleccionarPrefijo(cmbOrigen, prevOrig);
        if (!prevDest.isEmpty()) {
            seleccionarPrefijo(cmbDestino, prevDest);
        } else if (cmbDestino.getItemCount() > 1) {
            cmbDestino.setSelectedIndex(1);
        }
        seleccionarPrefijo(cmbFiltroGrafo, prevFilt);
        seleccionarPrefijo(cmbOrigenGrafo, prevIniG);
        actualizandoCombos = false;

        refrescarTablaLista(txtFiltroFolio.getText().trim());
        refrescarTablaPila();
        actualizarGrafoVista();
    }
}
