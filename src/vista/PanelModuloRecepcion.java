// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package vista;

import estructuras.FilaPrioridad;
import estructuras.FilaPrioridad.NodoPrioridad;
import estructuras.Nodo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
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
import modelo.TurnoRecepcion;

/**
 * Modulo 4: Asignacion de Mesas en Recepcion (Fila Dinamica de Prioridad).
 * Prioridad 1: VIP / Membresia, Prioridad 2: Reservacion Confirmada, Prioridad 3: Comensal General.
 * Conserva orden FIFO dentro de cada nivel.
 */
public class PanelModuloRecepcion extends JPanel {

    private final SistemaRestaurante sistema;
    private final Runnable onCambio;

    private final JComboBox<String> cmbClientes = new JComboBox<>();
    private final JTextField txtCurpManual = new JTextField(18);
    private final JTextField txtPersonas = new JTextField("2", 4);

    private final PanelFilaPrioridad panelVisualFila = new PanelFilaPrioridad();
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JLabel lblResumen = new JLabel("En espera: 0 | Estado: Vacía");
    private final JTextArea txtConsola = new JTextArea(4, 40);

    public PanelModuloRecepcion(SistemaRestaurante sistema, Runnable onCambio) {
        this.sistema = sistema;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Controles superiores
        JPanel pnlForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnlForm.setBorder(BorderFactory.createTitledBorder("Recepción de Comensales (Enlace Obligatorio con Clientes)"));
        pnlForm.add(new JLabel("Cliente registrado:"));
        pnlForm.add(cmbClientes);
        pnlForm.add(new JLabel("o CURP:"));
        pnlForm.add(txtCurpManual);
        pnlForm.add(new JLabel("Personas:"));
        pnlForm.add(txtPersonas);

        cmbClientes.addActionListener(e -> {
            Object sel = cmbClientes.getSelectedItem();
            if (sel != null) {
                String texto = sel.toString();
                int idx = texto.indexOf(" - ");
                if (idx > 0) {
                    txtCurpManual.setText(texto.substring(0, idx));
                }
            }
        });

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnEncolar = new JButton("Encolar según Prioridad");
        JButton btnAtender = new JButton("Asignar Mesa / Desencolar Frente");
        JButton btnPeek = new JButton("Consultar Siguiente (Peek)");
        JButton btnContar = new JButton("Contar / Verificar Estado");

        pnlBotones.add(btnEncolar);
        pnlBotones.add(btnAtender);
        pnlBotones.add(btnPeek);
        pnlBotones.add(btnContar);

        JPanel pnlNorte = new JPanel(new BorderLayout(4, 4));
        pnlNorte.add(pnlForm, BorderLayout.CENTER);
        pnlNorte.add(pnlBotones, BorderLayout.SOUTH);
        add(pnlNorte, BorderLayout.NORTH);

        // Centro: lienzo visual arriba + tabla abajo
        JPanel pnlCentro = new JPanel(new BorderLayout(6, 6));
        JScrollPane scrVisual = new JScrollPane(panelVisualFila);
        scrVisual.setBorder(BorderFactory.createTitledBorder("Representación Visual de Nodos de la Fila de Prioridad (Tiempo Real)"));
        pnlCentro.add(scrVisual, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[] { "Orden", "Turno #", "Prioridad", "Tipo de Cliente", "CURP", "Comensal", "Personas", "Hora Llegada" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(22);

        JPanel pnlTabla = new JPanel(new BorderLayout(4, 4));
        pnlTabla.setBorder(BorderFactory.createTitledBorder("Detalle de Comensales en Espera"));
        lblResumen.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblResumen.setForeground(new Color(20, 85, 65));
        pnlTabla.add(lblResumen, BorderLayout.NORTH);
        pnlTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);
        pnlCentro.add(pnlTabla, BorderLayout.CENTER);

        add(pnlCentro, BorderLayout.CENTER);

        txtConsola.setEditable(false);
        txtConsola.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrConsola = new JScrollPane(txtConsola);
        scrConsola.setBorder(BorderFactory.createTitledBorder("Bitácora de Recepción"));
        add(scrConsola, BorderLayout.SOUTH);

        btnEncolar.addActionListener(e -> accionEncolar());
        btnAtender.addActionListener(e -> accionAtender());
        btnPeek.addActionListener(e -> accionPeek());
        btnContar.addActionListener(e -> accionEstado());
    }

    private void accionEncolar() {
        try {
            String curp = Validador.validarNoVacio(txtCurpManual.getText(), "CURP");
            int personas = Validador.parsearEnteroPositivo(txtPersonas.getText(), "Personas");
            TurnoRecepcion turno = sistema.encolarComensal(curp, personas);
            txtConsola.setText("Comensal encolado en su nivel de prioridad (FIFO conservado):\n" + turno.toString());
            onCambio.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Recepción / Encolar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionAtender() {
        try {
            TurnoRecepcion atendido = sistema.asignarMesaSiguiente();
            txtConsola.setText("MESA ASIGNADA (desencolado del frente de la fila):\n" + atendido.toString());
            onCambio.run();
            JOptionPane.showMessageDialog(this,
                    "Mesa asignada a:\n" + atendido.getCliente().getNombreCompleto()
                    + "\nPrioridad: P" + atendido.getPrioridad() + " (" + atendido.getCliente().getTipoCliente() + ")",
                    "Atención en Recepción", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Control de Underflow", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionPeek() {
        try {
            TurnoRecepcion sig = sistema.consultarSiguienteEnEspera();
            txtConsola.setText("PEEK (Siguiente comensal sin desencolar):\n" + sig.toString());
            JOptionPane.showMessageDialog(this, "Siguiente en turno (Peek):\n" + sig.toString(),
                    "Consulta Frente de Fila", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Fila Vacía", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void accionEstado() {
        FilaPrioridad<TurnoRecepcion> fila = sistema.getFilaRecepcion();
        String msg = fila.estaVacia()
                ? "La fila de recepción está VACÍA (0 comensales en espera)."
                : "La fila tiene " + fila.getTamano() + " comensal(es) en espera. Siguiente: "
                  + fila.peek().getCliente().getNombreCompleto() + " (P" + fila.peek().getPrioridad() + ").";
        txtConsola.setText(msg);
        JOptionPane.showMessageDialog(this, msg, "Estado de la Fila", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refrescar() {
        // Actualizar combo de clientes manteniendo seleccion
        String prevCurp = txtCurpManual.getText().trim();
        cmbClientes.removeAllItems();
        Nodo<Cliente> auxC = sistema.getClientes().getPrimero();
        for (int i = 0; i < sistema.getClientes().getTamano(); i++) {
            Cliente c = auxC.getDato();
            cmbClientes.addItem(c.getCurp() + " - " + c.getNombreCompleto() + " [P" + c.getNivelPrioridad() + "]");
            auxC = auxC.getSiguiente();
        }
        if (!prevCurp.isEmpty()) {
            txtCurpManual.setText(prevCurp);
        }

        // Actualizar tabla
        modeloTabla.setRowCount(0);
        FilaPrioridad<TurnoRecepcion> fila = sistema.getFilaRecepcion();
        NodoPrioridad<TurnoRecepcion> aux = fila.getFrenteNodo();
        int orden = 1;
        while (aux != null) {
            TurnoRecepcion t = aux.getDato();
            modeloTabla.addRow(new Object[] {
                orden++, t.getNumeroTurno(), "P" + t.getPrioridad(),
                t.getCliente().getTipoCliente(), t.getCliente().getCurp(),
                t.getCliente().getNombreCompleto(), t.getPersonas(), t.getHoraLlegada()
            });
            aux = aux.getSiguiente();
        }

        if (fila.estaVacia()) {
            lblResumen.setText("En espera: 0 | Estado: Fila VACÍA");
        } else {
            TurnoRecepcion frente = fila.peek();
            lblResumen.setText("En espera: " + fila.getTamano()
                    + " | Siguiente (Frente): " + frente.getCliente().getNombreCompleto()
                    + " [P" + frente.getPrioridad() + " - " + frente.getCliente().getTipoCliente() + "]");
        }

        panelVisualFila.actualizarFila(fila);
    }
}
