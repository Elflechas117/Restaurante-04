// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package vista;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JOptionPane;
import logica.PersistenciaArchivos;
import logica.SistemaRestaurante;

/**
 * Ventana Principal (JFrame Form para Apache NetBeans GUI Builder) del sistema 4 Restaurante.
 * Unifica los 5 modulos y actualiza todas las estructuras en tiempo real tras cada accion.
 * Cero uso de java.util.*.
 */
public class VentanaPrincipal extends javax.swing.JFrame {

    private final SistemaRestaurante sistema;
    private final PersistenciaArchivos persistencia;

    private final PanelModuloEmpleados panelEmpleados;
    private final PanelModuloClientes panelClientes;
    private final PanelModuloComandas panelComandas;
    private final PanelModuloRecepcion panelRecepcion;
    private final PanelModuloMovimientos panelMovimientos;

    public VentanaPrincipal() {
        this.sistema = new SistemaRestaurante();
        this.persistencia = new PersistenciaArchivos("datos");

        initComponents();
        setSize(1280, 800);
        setLocationRelativeTo(null);

        Runnable refrescarTodo = this::refrescarTodoElSistema;

        this.panelEmpleados = new PanelModuloEmpleados(sistema, refrescarTodo);
        this.panelClientes = new PanelModuloClientes(sistema, refrescarTodo);
        this.panelComandas = new PanelModuloComandas(sistema, refrescarTodo);
        this.panelRecepcion = new PanelModuloRecepcion(sistema, refrescarTodo);
        this.panelMovimientos = new PanelModuloMovimientos(sistema, refrescarTodo);

        pnlTabEmpleados.add(panelEmpleados, BorderLayout.CENTER);
        pnlTabClientes.add(panelClientes, BorderLayout.CENTER);
        pnlTabComandas.add(panelComandas, BorderLayout.CENTER);
        pnlTabRecepcion.add(panelRecepcion, BorderLayout.CENTER);
        pnlTabMovimientos.add(panelMovimientos, BorderLayout.CENTER);

        cargarInicio();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guardarAlCerrar();
            }
        });
    }

    private void cargarInicio() {
        try {
            if (persistencia.existenArchivosGuardados()) {
                String resumen = persistencia.cargarTodo(sistema);
                System.out.println("[PERSISTENCIA] " + resumen);
                lblEstadoGlobal.setText(resumen);
            } else {
                persistencia.cargarDatosInicialesDemo(sistema);
                persistencia.guardarTodo(sistema);
                System.out.println("[INICIO] Se cargaron datos iniciales de demostracion y se guardaron en datos/*.txt");
            }
        } catch (IOException ex) {
            System.err.println("[PERSISTENCIA] Error al leer archivos: " + ex.getMessage());
            persistencia.cargarDatosInicialesDemo(sistema);
        }
        refrescarTodoElSistema();
    }

    private void guardarAlCerrar() {
        try {
            persistencia.guardarTodo(sistema);
            System.out.println("[PERSISTENCIA] Archivos guardados automaticamente en " + persistencia.getCarpetaDatos().getAbsolutePath());
        } catch (IOException ex) {
            System.err.println("[PERSISTENCIA] Error al guardar al cerrar: " + ex.getMessage());
        }
        System.out.println("=========================================================================");
        System.out.println("  CIERRE DEL SISTEMA 4 RESTAURANTE - Equipo E03 Restaurante");
        System.out.println("  Integrantes: Moreno Sotelo, Santiago");
        System.out.println("               Pedraza Alvarez, Oscar Uriel");
        System.out.println("               Piña Becerra, Victor Osvaldo");
        System.out.println("=========================================================================");
    }

    public void refrescarTodoElSistema() {
        panelEmpleados.refrescar();
        panelClientes.refrescar();
        panelComandas.refrescar();
        panelRecepcion.refrescar();
        panelMovimientos.refrescar();

        boolean circ = sistema.getEmpleados().verificarCircularidad()
                && sistema.getClientes().verificarCircularidad()
                && sistema.getComandas().verificarCircularidad()
                && sistema.getMovimientos().verificarCircularidad();

        lblEstadoGlobal.setText("Empleados: " + sistema.getEmpleados().getTamano()
                + " | Clientes: " + sistema.getClientes().getTamano()
                + " | Comandas: " + sistema.getComandas().getTamano()
                + " | Fila Recepción: " + sistema.getFilaRecepcion().getTamano()
                + " | Movimientos: " + sistema.getMovimientos().getTamano()
                + " | Pila Deserción: " + sistema.getPilaDesercion().getTamano() + "/10"
                + " | Grafo: " + sistema.getGrafoTransferencias().getNumVertices() + "V/"
                + sistema.getGrafoTransferencias().getNumAristas() + "A"
                + " | Anillos: " + (circ ? "OK" : "ERROR")
                + "  —  Equipo E03: Moreno Sotelo, S. | Pedraza Alvarez, O. U. | Piña Becerra, V. O.");
    }

    public SistemaRestaurante getSistema() {
        return sistema;
    }

    public void seleccionarPestana(int indice) {
        tabModulos.setSelectedIndex(indice);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        pnlTitulos = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlAccionesArchivo = new javax.swing.JPanel();
        btnGuardar = new javax.swing.JButton();
        btnRecargar = new javax.swing.JButton();
        btnDemo = new javax.swing.JButton();
        tabModulos = new javax.swing.JTabbedPane();
        pnlTabEmpleados = new javax.swing.JPanel();
        pnlTabClientes = new javax.swing.JPanel();
        pnlTabComandas = new javax.swing.JPanel();
        pnlTabRecepcion = new javax.swing.JPanel();
        pnlTabMovimientos = new javax.swing.JPanel();
        pnlFooter = new javax.swing.JPanel();
        lblEstadoGlobal = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("4 Restaurante - Equipo E03 (Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo)");

        pnlHeader.setBackground(new java.awt.Color(26, 48, 78));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 14, 10, 14));
        pnlHeader.setLayout(new java.awt.BorderLayout(10, 0));

        pnlTitulos.setOpaque(false);
        pnlTitulos.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("4 Restaurante — Sistema Integral con Estructuras Dinámicas Genéricas");
        pnlTitulos.add(lblTitulo);

        lblSubtitulo.setForeground(new java.awt.Color(215, 230, 250));
        lblSubtitulo.setText("Equipo E03 Restaurante  |  Integrantes: Moreno Sotelo, Santiago  ·  Pedraza Alvarez, Oscar Uriel  ·  Piña Becerra, Victor Osvaldo  |  Nodos Propios <T>");
        pnlTitulos.add(lblSubtitulo);

        pnlHeader.add(pnlTitulos, java.awt.BorderLayout.CENTER);

        pnlAccionesArchivo.setOpaque(false);
        pnlAccionesArchivo.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 6));

        btnGuardar.setText("Guardar .txt");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        pnlAccionesArchivo.add(btnGuardar);

        btnRecargar.setText("Recargar .txt");
        btnRecargar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecargarActionPerformed(evt);
            }
        });
        pnlAccionesArchivo.add(btnRecargar);

        btnDemo.setText("Restaurar Demo");
        btnDemo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDemoActionPerformed(evt);
            }
        });
        pnlAccionesArchivo.add(btnDemo);

        pnlHeader.add(pnlAccionesArchivo, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        tabModulos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        pnlTabEmpleados.setLayout(new java.awt.BorderLayout());
        tabModulos.addTab("1. Empleados (Lista Circular RFC)", pnlTabEmpleados);

        pnlTabClientes.setLayout(new java.awt.BorderLayout());
        tabModulos.addTab("2. Clientes (Lista Circular CURP)", pnlTabClientes);

        pnlTabComandas.setLayout(new java.awt.BorderLayout());
        tabModulos.addTab("3. Comandas + Árbol BST", pnlTabComandas);

        pnlTabRecepcion.setLayout(new java.awt.BorderLayout());
        tabModulos.addTab("4. Recepción (Fila Prioridad)", pnlTabRecepcion);

        pnlTabMovimientos.setLayout(new java.awt.BorderLayout());
        tabModulos.addTab("5. Movimientos + Pila(10) + Grafo", pnlTabMovimientos);

        getContentPane().add(tabModulos, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(238, 242, 248));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        pnlFooter.setLayout(new java.awt.BorderLayout());

        lblEstadoGlobal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEstadoGlobal.setForeground(new java.awt.Color(30, 55, 85));
        lblEstadoGlobal.setText("Sistema listo — Equipo E03: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo");
        pnlFooter.add(lblEstadoGlobal, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlFooter, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        try {
            persistencia.guardarTodo(sistema);
            JOptionPane.showMessageDialog(this,
                    "Archivos guardados correctamente en:\n" + persistencia.getCarpetaDatos().getAbsolutePath()
                    + "\n(empleados.txt, clientes.txt, comandas.txt, movimientos_comanda.txt, recepcion.txt)",
                    "Persistencia java.io", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar archivos: " + ex.getMessage(),
                    "Error de Persistencia", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnRecargarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecargarActionPerformed
        try {
            String resumen = persistencia.cargarTodo(sistema);
            refrescarTodoElSistema();
            JOptionPane.showMessageDialog(this, resumen, "Recarga desde Archivos java.io", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al recargar archivos: " + ex.getMessage(),
                    "Error de Persistencia", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRecargarActionPerformed

    private void btnDemoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDemoActionPerformed
        int r = JOptionPane.showConfirmDialog(this,
                "¿Desea restaurar los datos iniciales de demostración y actualizar los archivos .txt?",
                "Restaurar Datos Demo", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            persistencia.cargarDatosInicialesDemo(sistema);
            try {
                persistencia.guardarTodo(sistema);
            } catch (IOException ignored) {
            }
            refrescarTodoElSistema();
        }
    }//GEN-LAST:event_btnDemoActionPerformed

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            System.err.println("No se pudo aplicar LookAndFeel Nimbus: " + ex.getMessage());
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new VentanaPrincipal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDemo;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnRecargar;
    private javax.swing.JLabel lblEstadoGlobal;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAccionesArchivo;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTabClientes;
    private javax.swing.JPanel pnlTabComandas;
    private javax.swing.JPanel pnlTabEmpleados;
    private javax.swing.JPanel pnlTabMovimientos;
    private javax.swing.JPanel pnlTabRecepcion;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JTabbedPane tabModulos;
    // End of variables declaration//GEN-END:variables
}
