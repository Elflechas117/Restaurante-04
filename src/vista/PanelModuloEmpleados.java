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
import modelo.Empleado;

/**
 * Modulo 1: Registro de Empleados (Lista Dinamica Circular Ordenada por RFC).
 */
public class PanelModuloEmpleados extends JPanel {

    private final SistemaRestaurante sistema;
    private final Runnable onCambio;

    private final JTextField txtRfc = new JTextField(14);
    private final JTextField txtNombre = new JTextField(14);
    private final JTextField txtApellidos = new JTextField(16);
    private final JTextField txtTelefono = new JTextField(12);
    private final JTextField txtCorreo = new JTextField(18);
    private final JTextField txtPuesto = new JTextField(14);
    private final JComboBox<String> cmbTurno = new JComboBox<>(new String[] { "Matutino", "Vespertino", "Nocturno", "Mixto" });
    private final JTextField txtSalario = new JTextField(10);

    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JLabel lblCursor = new JLabel("Nodo actual: (lista vacia)");
    private final JTextArea txtConsola = new JTextArea(4, 40);

    public PanelModuloEmpleados(SistemaRestaurante sistema, Runnable onCambio) {
        this.sistema = sistema;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Formulario superior
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Captura y Edición de Empleado (Ordenado por RFC)"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        agregarCampo(pnlForm, gc, 0, 0, "RFC (12-13):", txtRfc);
        agregarCampo(pnlForm, gc, 2, 0, "Nombre:", txtNombre);
        agregarCampo(pnlForm, gc, 4, 0, "Apellidos:", txtApellidos);
        agregarCampo(pnlForm, gc, 6, 0, "Teléfono:", txtTelefono);

        agregarCampo(pnlForm, gc, 0, 1, "Correo:", txtCorreo);
        agregarCampo(pnlForm, gc, 2, 1, "Puesto:", txtPuesto);
        agregarCampo(pnlForm, gc, 4, 1, "Turno:", cmbTurno);
        agregarCampo(pnlForm, gc, 6, 1, "Salario ($):", txtSalario);

        // Botones
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnInsertar = new JButton("Insertar Ordenado");
        JButton btnBuscar = new JButton("Buscar RFC");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar RFC");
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

        // Tabla visor en tiempo real
        modeloTabla = new DefaultTableModel(
                new String[] { "Pos", "RFC", "Nombre", "Apellidos", "Teléfono", "Correo", "Puesto", "Turno", "Salario", "Cursor" }, 0) {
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
        pnlCentro.setBorder(BorderFactory.createTitledBorder("Visor en Tiempo Real — Lista Dinámica Circular Ordenada por RFC"));
        lblCursor.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCursor.setForeground(new Color(20, 75, 130));
        pnlCentro.add(lblCursor, BorderLayout.NORTH);
        pnlCentro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(pnlCentro, BorderLayout.CENTER);

        // Consola de salida
        txtConsola.setEditable(false);
        txtConsola.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrConsola = new JScrollPane(txtConsola);
        scrConsola.setBorder(BorderFactory.createTitledBorder("Resultados y Recorrido de Ciclo Completo"));
        add(scrConsola, BorderLayout.SOUTH);

        // Eventos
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

    private void cargarEnFormulario(String rfc) {
        Empleado emp = sistema.buscarEmpleadoPorRfc(rfc);
        if (emp != null) {
            txtRfc.setText(emp.getRfc());
            txtNombre.setText(emp.getNombre());
            txtApellidos.setText(emp.getApellidos());
            txtTelefono.setText(emp.getTelefono());
            txtCorreo.setText(emp.getCorreo());
            txtPuesto.setText(emp.getPuesto());
            cmbTurno.setSelectedItem(emp.getTurno());
            txtSalario.setText(String.format("%.2f", emp.getSalario()));
        }
    }

    private void limpiarCampos() {
        txtRfc.setText("");
        txtNombre.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtPuesto.setText("");
        cmbTurno.setSelectedIndex(0);
        txtSalario.setText("");
    }

    private void accionInsertar() {
        try {
            double salario = Validador.parsearMontoNoNegativo(txtSalario.getText(), "Salario");
            sistema.registrarEmpleado(
                    txtRfc.getText(), txtNombre.getText(), txtApellidos.getText(),
                    txtTelefono.getText(), txtCorreo.getText(), txtPuesto.getText(),
                    String.valueOf(cmbTurno.getSelectedItem()), salario);
            txtConsola.setText("Empleado registrado en orden lexicografico por RFC: " + txtRfc.getText().trim().toUpperCase());
            limpiarCampos();
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación de Empleado", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionBuscar() {
        try {
            if (sistema.getEmpleados().estaVacia()) {
                throw new IllegalStateException("La lista circular de empleados está vacía.");
            }
            String rfc = Validador.validarNoVacio(txtRfc.getText(), "RFC").toUpperCase();
            Empleado emp = sistema.buscarEmpleadoPorRfc(rfc);
            if (emp == null) {
                JOptionPane.showMessageDialog(this, "No existe un empleado con RFC: " + rfc, "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
            } else {
                cargarEnFormulario(emp.getRfc());
                refrescar();
                txtConsola.setText("Empleado encontrado:\n" + emp.toString());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Búsqueda de Empleado", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionModificar() {
        try {
            double salario = Validador.parsearMontoNoNegativo(txtSalario.getText(), "Salario");
            sistema.modificarEmpleado(
                    txtRfc.getText(), txtNombre.getText(), txtApellidos.getText(),
                    txtTelefono.getText(), txtCorreo.getText(), txtPuesto.getText(),
                    String.valueOf(cmbTurno.getSelectedItem()), salario);
            txtConsola.setText("Empleado modificado correctamente: " + txtRfc.getText().trim().toUpperCase());
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Modificar Empleado", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionEliminar() {
        try {
            String rfc = Validador.validarNoVacio(txtRfc.getText(), "RFC");
            Empleado borrado = sistema.eliminarEmpleado(rfc);
            txtConsola.setText("Empleado eliminado (punteros circulares reajustados):\n" + borrado.toString());
            limpiarCampos();
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Eliminar Empleado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionNavegar(boolean adelante) {
        try {
            ListaCircularOrdenada<Empleado> lista = sistema.getEmpleados();
            boolean enUltimo = !lista.estaVacia() && lista.getIndiceActual() == lista.getTamano() - 1;
            boolean enPrimero = !lista.estaVacia() && lista.getIndiceActual() == 0;
            Empleado emp = adelante ? lista.navegarSiguiente() : lista.navegarAnterior();
            cargarEnFormulario(emp.getRfc());
            refrescar();
            String nota = "";
            if (adelante && enUltimo) {
                nota = " [TRÁNSITO CIRCULAR: último -> primero]";
            } else if (!adelante && enPrimero) {
                nota = " [TRÁNSITO CIRCULAR: primero -> último]";
            }
            txtConsola.setText("Navegación cíclica" + nota + ":\n" + emp.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Navegación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionRecorrerCiclo() {
        txtConsola.setText("=== RECORRIDO CICLO COMPLETO (1 VUELTA) ===\n"
                + sistema.getEmpleados().recorrerCicloCompleto());
        txtConsola.setCaretPosition(0);
    }

    public void refrescar() {
        modeloTabla.setRowCount(0);
        ListaCircularOrdenada<Empleado> lista = sistema.getEmpleados();
        int idxAct = lista.getIndiceActual();
        Nodo<Empleado> aux = lista.getPrimero();
        for (int i = 0; i < lista.getTamano(); i++) {
            Empleado e = aux.getDato();
            modeloTabla.addRow(new Object[] {
                i, e.getRfc(), e.getNombre(), e.getApellidos(), e.getTelefono(),
                e.getCorreo(), e.getPuesto(), e.getTurno(),
                String.format("$%.2f", e.getSalario()),
                (i == idxAct) ? "<== ACTUAL" : ""
            });
            aux = aux.getSiguiente();
        }
        if (lista.estaVacia()) {
            lblCursor.setText("Lista vacía (0 empleados) | Circularidad: OK");
        } else {
            Empleado act = lista.getActual();
            lblCursor.setText("Total: " + lista.getTamano()
                    + " | Primero: " + lista.getPrimero().getDato().getRfc()
                    + " | Último: " + lista.getUltimo().getDato().getRfc()
                    + " -> Primero | Actual: " + act.getRfc() + " (" + act.getNombreCompleto() + ")"
                    + " | Anillo válido: " + (lista.verificarCircularidad() ? "SÍ" : "NO"));
        }
    }
}
