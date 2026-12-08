// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package vista;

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
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import logica.SistemaRestaurante;
import logica.Validador;
import modelo.Cliente;

/**
 * Modulo 2: Registro de Clientes / Comensales (Lista Dinamica Circular Ordenada por CURP).
 */
public class PanelModuloClientes extends JPanel {

    private final SistemaRestaurante sistema;
    private final Runnable onCambio;

    private final JTextField txtCurp = new JTextField(18);
    private final JTextField txtNombre = new JTextField(13);
    private final JTextField txtApellidos = new JTextField(15);
    private final JTextField txtTelefono = new JTextField(11);
    private final JTextField txtCorreo = new JTextField(16);
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[] {
        Cliente.TIPO_VIP, Cliente.TIPO_RESERVACION, Cliente.TIPO_GENERAL
    });
    private final JTextField txtPreferencias = new JTextField(18);
    private final JTextField txtFecha = new JTextField(10);

    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JLabel lblCursor = new JLabel("Lista vacía");
    private final JTextArea txtConsola = new JTextArea(4, 40);

    public PanelModuloClientes(SistemaRestaurante sistema, Runnable onCambio) {
        this.sistema = sistema;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtFecha.setText(Validador.fechaActual());

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Captura y Edición de Cliente / Comensal (Ordenado alfabéticamente por CURP)"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        agregarCampo(pnlForm, gc, 0, 0, "CURP (18):", txtCurp);
        agregarCampo(pnlForm, gc, 2, 0, "Nombre:", txtNombre);
        agregarCampo(pnlForm, gc, 4, 0, "Apellidos:", txtApellidos);
        agregarCampo(pnlForm, gc, 6, 0, "Teléfono:", txtTelefono);

        agregarCampo(pnlForm, gc, 0, 1, "Correo:", txtCorreo);
        agregarCampo(pnlForm, gc, 2, 1, "Tipo Cliente:", cmbTipo);
        agregarCampo(pnlForm, gc, 4, 1, "Pref./Alergias:", txtPreferencias);
        agregarCampo(pnlForm, gc, 6, 1, "Fecha Reg.:", txtFecha);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnInsertar = new JButton("Insertar Ordenado");
        JButton btnBuscar = new JButton("Buscar CURP");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar CURP");
        JButton btnAnterior = new JButton("<< Anterior");
        JButton btnSiguiente = new JButton("Siguiente >>");
        JButton btnCiclo = new JButton("Recorrer Ciclo Completo");
        JButton btnLimpiar = new JButton("Limpiar");

        pnlBotones.add(btnInsertar);
        pnlBotones.add(btnBuscar);
        pnlBotones.add(btnModificar);
        pnlBotones.add(btnEliminar);
        pnlBotones.add(btnAnterior);
        pnlBotones.add(btnSiguiente);
        pnlBotones.add(btnCiclo);
        pnlBotones.add(btnLimpiar);

        JPanel pnlNorte = new JPanel(new BorderLayout(4, 4));
        pnlNorte.add(pnlForm, BorderLayout.CENTER);
        pnlNorte.add(pnlBotones, BorderLayout.SOUTH);
        add(pnlNorte, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[] { "Pos", "CURP", "Nombre", "Apellidos", "Teléfono", "Tipo Cliente", "Prioridad", "Alergias/Pref.", "Fecha Reg.", "Cursor" }, 0) {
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
                cargarEnFormulario(String.valueOf(modeloTabla.getValueAt(r, 1)));
            }
        });

        JPanel pnlCentro = new JPanel(new BorderLayout(4, 4));
        pnlCentro.setBorder(BorderFactory.createTitledBorder("Visor en Tiempo Real — Lista Dinámica Circular Ordenada por CURP"));
        lblCursor.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCursor.setForeground(new Color(20, 95, 70));
        pnlCentro.add(lblCursor, BorderLayout.NORTH);
        pnlCentro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(pnlCentro, BorderLayout.CENTER);

        txtConsola.setEditable(false);
        txtConsola.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrConsola = new JScrollPane(txtConsola);
        scrConsola.setBorder(BorderFactory.createTitledBorder("Resultados, Validación Referencial y Recorrido"));
        add(scrConsola, BorderLayout.SOUTH);

        btnInsertar.addActionListener(e -> accionInsertar());
        btnBuscar.addActionListener(e -> accionBuscar());
        btnModificar.addActionListener(e -> accionModificar());
        btnEliminar.addActionListener(e -> accionEliminar());
        btnAnterior.addActionListener(e -> accionNavegar(false));
        btnSiguiente.addActionListener(e -> accionNavegar(true));
        btnCiclo.addActionListener(e -> accionRecorrerCiclo());
        btnLimpiar.addActionListener(e -> limpiarCampos());
    }

    private void agregarCampo(JPanel p, GridBagConstraints gc, int col, int row, String etiq, java.awt.Component comp) {
        gc.gridx = col;
        gc.gridy = row;
        gc.weightx = 0.0;
        p.add(new JLabel(etiq), gc);
        gc.gridx = col + 1;
        gc.weightx = 1.0;
        p.add(comp, gc);
    }

    private void cargarEnFormulario(String curp) {
        Cliente cli = sistema.buscarClientePorCurp(curp);
        if (cli != null) {
            txtCurp.setText(cli.getCurp());
            txtNombre.setText(cli.getNombre());
            txtApellidos.setText(cli.getApellidos());
            txtTelefono.setText(cli.getTelefono());
            txtCorreo.setText(cli.getCorreo());
            cmbTipo.setSelectedItem(cli.getTipoCliente());
            txtPreferencias.setText(cli.getPreferenciasAlergias());
            txtFecha.setText(cli.getFechaRegistro());
        }
    }

    private void limpiarCampos() {
        txtCurp.setText("");
        txtNombre.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        cmbTipo.setSelectedIndex(0);
        txtPreferencias.setText("");
        txtFecha.setText(Validador.fechaActual());
    }

    private void accionInsertar() {
        try {
            sistema.registrarCliente(
                    txtCurp.getText(), txtNombre.getText(), txtApellidos.getText(),
                    txtTelefono.getText(), txtCorreo.getText(),
                    String.valueOf(cmbTipo.getSelectedItem()),
                    txtPreferencias.getText(), txtFecha.getText());
            txtConsola.setText("Cliente insertado ordenadamente por CURP: " + txtCurp.getText().trim().toUpperCase());
            limpiarCampos();
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación de Cliente", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionBuscar() {
        try {
            if (sistema.getClientes().estaVacia()) {
                throw new IllegalStateException("La lista circular de clientes está vacía.");
            }
            String curp = Validador.validarNoVacio(txtCurp.getText(), "CURP").toUpperCase();
            Cliente cli = sistema.buscarClientePorCurp(curp);
            if (cli == null) {
                JOptionPane.showMessageDialog(this, "No existe un cliente con CURP: " + curp, "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
            } else {
                cargarEnFormulario(cli.getCurp());
                refrescar();
                txtConsola.setText("Cliente encontrado:\n" + cli.toString());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Búsqueda de Cliente", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionModificar() {
        try {
            sistema.modificarCliente(
                    txtCurp.getText(), txtNombre.getText(), txtApellidos.getText(),
                    txtTelefono.getText(), txtCorreo.getText(),
                    String.valueOf(cmbTipo.getSelectedItem()), txtPreferencias.getText());
            txtConsola.setText("Cliente modificado correctamente: " + txtCurp.getText().trim().toUpperCase());
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Modificar Cliente", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionEliminar() {
        try {
            String curp = Validador.validarNoVacio(txtCurp.getText(), "CURP");
            Cliente borrado = sistema.eliminarCliente(curp);
            txtConsola.setText("Cliente eliminado (integridad referencial validada y punteros reajustados):\n" + borrado.toString());
            limpiarCampos();
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Integridad Referencial / Eliminar Cliente", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionNavegar(boolean adelante) {
        try {
            ListaCircularOrdenada<Cliente> lista = sistema.getClientes();
            boolean enUltimo = !lista.estaVacia() && lista.getIndiceActual() == lista.getTamano() - 1;
            boolean enPrimero = !lista.estaVacia() && lista.getIndiceActual() == 0;
            Cliente cli = adelante ? lista.navegarSiguiente() : lista.navegarAnterior();
            cargarEnFormulario(cli.getCurp());
            refrescar();
            String nota = "";
            if (adelante && enUltimo) {
                nota = " [TRÁNSITO CIRCULAR: último -> primero]";
            } else if (!adelante && enPrimero) {
                nota = " [TRÁNSITO CIRCULAR: primero -> último]";
            }
            txtConsola.setText("Navegación cíclica" + nota + ":\n" + cli.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Navegación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionRecorrerCiclo() {
        txtConsola.setText("=== RECORRIDO CICLO COMPLETO DE CLIENTES ===\n"
                + sistema.getClientes().recorrerCicloCompleto());
        txtConsola.setCaretPosition(0);
    }

    public void refrescar() {
        modeloTabla.setRowCount(0);
        ListaCircularOrdenada<Cliente> lista = sistema.getClientes();
        int idxAct = lista.getIndiceActual();
        Nodo<Cliente> aux = lista.getPrimero();
        for (int i = 0; i < lista.getTamano(); i++) {
            Cliente c = aux.getDato();
            modeloTabla.addRow(new Object[] {
                i, c.getCurp(), c.getNombre(), c.getApellidos(), c.getTelefono(),
                c.getTipoCliente(), "P" + c.getNivelPrioridad(),
                c.getPreferenciasAlergias(), c.getFechaRegistro(),
                (i == idxAct) ? "<== ACTUAL" : ""
            });
            aux = aux.getSiguiente();
        }
        if (lista.estaVacia()) {
            lblCursor.setText("Lista vacía (0 clientes) | Circularidad: OK");
        } else {
            Cliente act = lista.getActual();
            lblCursor.setText("Total: " + lista.getTamano()
                    + " | Primero: " + lista.getPrimero().getDato().getCurp()
                    + " | Último: " + lista.getUltimo().getDato().getCurp()
                    + " -> Primero | Actual: " + act.getNombreCompleto()
                    + " | Anillo válido: " + (lista.verificarCircularidad() ? "SÍ" : "NO"));
        }
    }
}
