// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package vista;

import estructuras.ArbolBST;
import estructuras.ListaCircularOrdenada;
import estructuras.Nodo;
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
import modelo.Empleado;

/**
 * Modulo 3: Comandas / Cuentas de Mesa (Lista Circular Ordenada por folio de 10 digitos)
 * y Arbol Binario de Busqueda (BST) dinamico de Comandas del Cliente con dibujo vectorial.
 */
public class PanelModuloComandas extends JPanel {

    private final SistemaRestaurante sistema;
    private final Runnable onCambio;

    private final JTextField txtFolio = new JTextField(12);
    private final JComboBox<String> cmbCliente = new JComboBox<>();
    private final JComboBox<String> cmbEmpleado = new JComboBox<>();
    private final JTextField txtMesa = new JTextField("1", 5);
    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[] {
        Comanda.ESTADO_ABIERTA, Comanda.ESTADO_PAGADA, Comanda.ESTADO_CERRADA
    });
    private final JComboBox<String> cmbClienteArbol = new JComboBox<>();

    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JLabel lblCursor = new JLabel("Lista vacía");
    private final PanelArbolBST panelArbol = new PanelArbolBST();
    private final JTextArea txtConsola = new JTextArea(4, 40);

    private boolean actualizandoCombos = false;
    private String folioResaltado = null;

    public PanelModuloComandas(SistemaRestaurante sistema, Runnable onCambio) {
        this.sistema = sistema;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Formulario superior
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Apertura y Gestión de Comandas (Enlace Obligatorio: Cliente -> Comanda <- Empleado)"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 5, 3, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JButton btnGenerarFolio = new JButton("Generar Folio 10 dig.");
        agregar(pnlForm, gc, 0, 0, "Folio (10 díg.):", txtFolio);
        gc.gridx = 2; gc.gridy = 0; gc.weightx = 0.0;
        pnlForm.add(btnGenerarFolio, gc);
        agregar(pnlForm, gc, 3, 0, "Mesa #:", txtMesa);
        agregar(pnlForm, gc, 5, 0, "Estado:", cmbEstado);

        agregar(pnlForm, gc, 0, 1, "Cliente (CURP):", cmbCliente);
        agregar(pnlForm, gc, 3, 1, "Mesero (RFC):", cmbEmpleado);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnAbrir = new JButton("Abrir Comanda");
        JButton btnBuscar = new JButton("Buscar Folio");
        JButton btnModificar = new JButton("Modificar Mesa/Estado");
        JButton btnEliminar = new JButton("Eliminar (Saldo=$0)");
        JButton btnAnterior = new JButton("<< Anterior");
        JButton btnSiguiente = new JButton("Siguiente >>");
        JButton btnCiclo = new JButton("Recorrer Ciclo");

        pnlBotones.add(btnAbrir);
        pnlBotones.add(btnBuscar);
        pnlBotones.add(btnModificar);
        pnlBotones.add(btnEliminar);
        pnlBotones.add(btnAnterior);
        pnlBotones.add(btnSiguiente);
        pnlBotones.add(btnCiclo);

        JPanel pnlNorte = new JPanel(new BorderLayout(4, 4));
        pnlNorte.add(pnlForm, BorderLayout.CENTER);
        pnlNorte.add(pnlBotones, BorderLayout.SOUTH);
        add(pnlNorte, BorderLayout.NORTH);

        // Panel izquierdo: Lista Circular Global de Comandas
        modeloTabla = new DefaultTableModel(
                new String[] { "Pos", "Folio 10 díg.", "CURP Cliente", "RFC Mesero", "Mesa", "Estado", "Saldo", "Cursor" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(22);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                int r = tabla.getSelectedRow();
                String folio = String.valueOf(modeloTabla.getValueAt(r, 1));
                cargarEnFormulario(folio);
            }
        });

        JPanel pnlIzq = new JPanel(new BorderLayout(4, 4));
        pnlIzq.setBorder(BorderFactory.createTitledBorder("Lista Dinámica Circular Ordenada Global de Comandas"));
        lblCursor.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCursor.setForeground(new Color(25, 75, 130));
        pnlIzq.add(lblCursor, BorderLayout.NORTH);
        pnlIzq.add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Panel derecho: Arbol BST de Comandas del Cliente
        JPanel pnlDer = new JPanel(new BorderLayout(4, 4));
        pnlDer.setBorder(BorderFactory.createTitledBorder("Árbol Binario de Búsqueda (BST) de Comandas del Cliente"));

        JPanel pnlCtrlArbol = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        JButton btnInOrden = new JButton("InOrden");
        JButton btnPreOrden = new JButton("PreOrden");
        JButton btnPostOrden = new JButton("PostOrden");
        pnlCtrlArbol.add(new JLabel("Cliente BST:"));
        pnlCtrlArbol.add(cmbClienteArbol);
        pnlCtrlArbol.add(btnInOrden);
        pnlCtrlArbol.add(btnPreOrden);
        pnlCtrlArbol.add(btnPostOrden);

        pnlDer.add(pnlCtrlArbol, BorderLayout.NORTH);
        pnlDer.add(new JScrollPane(panelArbol), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlIzq, pnlDer);
        split.setResizeWeight(0.50);
        add(split, BorderLayout.CENTER);

        txtConsola.setEditable(false);
        txtConsola.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrConsola = new JScrollPane(txtConsola);
        scrConsola.setBorder(BorderFactory.createTitledBorder("Resultados, Recorridos BST (InOrden / PreOrden / PostOrden) y Validaciones"));
        add(scrConsola, BorderLayout.SOUTH);

        // Eventos
        btnGenerarFolio.addActionListener(e -> {
            txtFolio.setText(sistema.generarFolioUnico10Digitos());
            txtConsola.setText("Folio único de 10 dígitos generado automáticamente: " + txtFolio.getText());
        });
        btnAbrir.addActionListener(e -> accionAbrir());
        btnBuscar.addActionListener(e -> accionBuscar());
        btnModificar.addActionListener(e -> accionModificar());
        btnEliminar.addActionListener(e -> accionEliminar());
        btnAnterior.addActionListener(e -> accionNavegar(false));
        btnSiguiente.addActionListener(e -> accionNavegar(true));
        btnCiclo.addActionListener(e -> accionRecorrerCiclo());

        cmbClienteArbol.addActionListener(e -> {
            if (!actualizandoCombos) {
                actualizarLienzoBST();
            }
        });
        btnInOrden.addActionListener(e -> mostrarRecorridoBST("INORDEN"));
        btnPreOrden.addActionListener(e -> mostrarRecorridoBST("PREORDEN"));
        btnPostOrden.addActionListener(e -> mostrarRecorridoBST("POSTORDEN"));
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

    private String extraerClaveCombo(JComboBox<String> combo) {
        Object sel = combo.getSelectedItem();
        if (sel == null) {
            return "";
        }
        String s = sel.toString();
        int idx = s.indexOf(" - ");
        return (idx > 0) ? s.substring(0, idx).trim() : s.trim();
    }

    private void cargarEnFormulario(String folio) {
        Comanda cmd = sistema.buscarComandaPorFolio(folio);
        if (cmd != null) {
            txtFolio.setText(cmd.getFolio());
            txtMesa.setText(String.valueOf(cmd.getMesaAsignada()));
            cmbEstado.setSelectedItem(cmd.getEstado());
            seleccionarEnComboPorPrefijo(cmbCliente, cmd.getCurpCliente());
            seleccionarEnComboPorPrefijo(cmbEmpleado, cmd.getRfcEmpleado());
            seleccionarEnComboPorPrefijo(cmbClienteArbol, cmd.getCurpCliente());
            folioResaltado = cmd.getFolio();
            actualizarLienzoBST();
        }
    }

    private void seleccionarEnComboPorPrefijo(JComboBox<String> combo, String prefijo) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            String it = combo.getItemAt(i);
            if (it != null && it.startsWith(prefijo)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void accionAbrir() {
        try {
            String folio = txtFolio.getText().trim();
            if (folio.isEmpty()) {
                folio = sistema.generarFolioUnico10Digitos();
                txtFolio.setText(folio);
            }
            String curp = extraerClaveCombo(cmbCliente);
            String rfc = extraerClaveCombo(cmbEmpleado);
            int mesa = Validador.parsearEnteroPositivo(txtMesa.getText(), "Mesa");
            String estado = String.valueOf(cmbEstado.getSelectedItem());

            Comanda nueva = sistema.abrirComanda(folio, curp, rfc, mesa, estado, 0.0, null);
            folioResaltado = nueva.getFolio();
            txtConsola.setText("Comanda abierta y enlazada (Cliente -> Comanda <- Empleado):\n" + nueva.toString());
            txtFolio.setText("");
            onCambio.run();
            seleccionarEnComboPorPrefijo(cmbClienteArbol, curp);
            actualizarLienzoBST();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Abrir Comanda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionBuscar() {
        try {
            if (sistema.getComandas().estaVacia()) {
                throw new IllegalStateException("La lista de comandas está vacía.");
            }
            String folio = Validador.validarFolio10(txtFolio.getText());
            Comanda cmd = sistema.buscarComandaPorFolio(folio);
            if (cmd == null) {
                JOptionPane.showMessageDialog(this, "No existe una comanda con folio " + folio, "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
            } else {
                cargarEnFormulario(cmd.getFolio());
                refrescar();
                txtConsola.setText("Comanda encontrada:\n" + cmd.toString());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Buscar Comanda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionModificar() {
        try {
            String folio = Validador.validarFolio10(txtFolio.getText());
            int mesa = Validador.parsearEnteroPositivo(txtMesa.getText(), "Mesa");
            String estado = String.valueOf(cmbEstado.getSelectedItem());
            String rfc = extraerClaveCombo(cmbEmpleado);
            sistema.modificarComanda(folio, mesa, estado, rfc);
            folioResaltado = folio;
            txtConsola.setText("Comanda " + folio + " modificada (Mesa " + mesa + ", Estado: " + estado + ").");
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Modificar Comanda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionEliminar() {
        try {
            String folio = Validador.validarFolio10(txtFolio.getText());
            Comanda borrada = sistema.eliminarComanda(folio);
            folioResaltado = null;
            txtConsola.setText("Comanda eliminada (saldo $0.00 verificado y enlaces reajustados):\n" + borrada.toString());
            txtFolio.setText("");
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Integridad / Eliminar Comanda", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionNavegar(boolean adelante) {
        try {
            ListaCircularOrdenada<Comanda> lista = sistema.getComandas();
            Comanda cmd = adelante ? lista.navegarSiguiente() : lista.navegarAnterior();
            cargarEnFormulario(cmd.getFolio());
            refrescar();
            txtConsola.setText("Navegación cíclica de comandas:\n" + cmd.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Navegación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionRecorrerCiclo() {
        txtConsola.setText("=== RECORRIDO CICLO COMPLETO DE COMANDAS ===\n"
                + sistema.getComandas().recorrerCicloCompleto());
        txtConsola.setCaretPosition(0);
    }

    private void mostrarRecorridoBST(String tipo) {
        String curp = extraerClaveCombo(cmbClienteArbol);
        if (curp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente para consultar su Árbol BST.");
            return;
        }
        ArbolBST<Comanda> bst = sistema.construirArbolComandasCliente(curp);
        String res;
        if ("INORDEN".equals(tipo)) {
            res = bst.recorridoInOrden();
        } else if ("PREORDEN".equals(tipo)) {
            res = bst.recorridoPreOrden();
        } else {
            res = bst.recorridoPostOrden();
        }
        txtConsola.setText("=== RECORRIDO BST " + tipo + " (Cliente " + curp + ") ===\n" + res);
        txtConsola.setCaretPosition(0);
    }

    private void actualizarLienzoBST() {
        String curp = extraerClaveCombo(cmbClienteArbol);
        if (curp.isEmpty()) {
            panelArbol.actualizarArbol(null, "Ninguno", null);
            return;
        }
        Cliente cli = sistema.buscarClientePorCurp(curp);
        String titulo = (cli != null) ? cli.getNombreCompleto() + " (" + curp + ")" : curp;
        ArbolBST<Comanda> bst = sistema.construirArbolComandasCliente(curp);
        panelArbol.actualizarArbol(bst, titulo, folioResaltado);
    }

    public void refrescar() {
        actualizandoCombos = true;
        String selCli = extraerClaveCombo(cmbCliente);
        String selEmp = extraerClaveCombo(cmbEmpleado);
        String selArb = extraerClaveCombo(cmbClienteArbol);

        cmbCliente.removeAllItems();
        cmbClienteArbol.removeAllItems();
        Nodo<Cliente> auxC = sistema.getClientes().getPrimero();
        for (int i = 0; i < sistema.getClientes().getTamano(); i++) {
            Cliente c = auxC.getDato();
            String item = c.getCurp() + " - " + c.getNombreCompleto();
            cmbCliente.addItem(item);
            cmbClienteArbol.addItem(item);
            auxC = auxC.getSiguiente();
        }

        cmbEmpleado.removeAllItems();
        Nodo<Empleado> auxE = sistema.getEmpleados().getPrimero();
        for (int i = 0; i < sistema.getEmpleados().getTamano(); i++) {
            Empleado e = auxE.getDato();
            cmbEmpleado.addItem(e.getRfc() + " - " + e.getNombreCompleto());
            auxE = auxE.getSiguiente();
        }

        if (!selCli.isEmpty()) seleccionarEnComboPorPrefijo(cmbCliente, selCli);
        if (!selEmp.isEmpty()) seleccionarEnComboPorPrefijo(cmbEmpleado, selEmp);
        if (!selArb.isEmpty()) seleccionarEnComboPorPrefijo(cmbClienteArbol, selArb);
        actualizandoCombos = false;

        modeloTabla.setRowCount(0);
        ListaCircularOrdenada<Comanda> lista = sistema.getComandas();
        int idxAct = lista.getIndiceActual();
        Nodo<Comanda> aux = lista.getPrimero();
        for (int i = 0; i < lista.getTamano(); i++) {
            Comanda cmd = aux.getDato();
            modeloTabla.addRow(new Object[] {
                i, cmd.getFolio(), cmd.getCurpCliente(), cmd.getRfcEmpleado(),
                cmd.getMesaAsignada(), cmd.getEstado(),
                String.format("$%.2f", cmd.getSaldoPendiente()),
                (i == idxAct) ? "<== ACTUAL" : ""
            });
            aux = aux.getSiguiente();
        }

        if (lista.estaVacia()) {
            lblCursor.setText("Lista vacía (0 comandas) | Circularidad: OK");
        } else {
            lblCursor.setText("Total: " + lista.getTamano()
                    + " | Primero: " + lista.getPrimero().getDato().getFolio()
                    + " | Último: " + lista.getUltimo().getDato().getFolio()
                    + " | Anillo válido: " + (lista.verificarCircularidad() ? "SÍ" : "NO"));
        }

        actualizarLienzoBST();
    }
}
