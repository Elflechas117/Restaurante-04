// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package vista;

import estructuras.FilaPrioridad;
import estructuras.FilaPrioridad.NodoPrioridad;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import modelo.TurnoRecepcion;

/**
 * Lienzo grafico vectorial (JPanel) para visualizar en tiempo real los nodos enlazados
 * de la Fila Dinamica de Prioridad (Recepcion).
 * Colorea cada nodo segun su nivel de prioridad (P1 VIP, P2 Reservacion, P3 General).
 */
public class PanelFilaPrioridad extends JPanel {

    private static final int ANCHO_TARJETA = 155;
    private static final int ALTO_TARJETA = 74;
    private static final int ESPACIO = 36;

    private FilaPrioridad<TurnoRecepcion> fila;

    public PanelFilaPrioridad() {
        setBackground(new Color(248, 251, 249));
        setPreferredSize(new Dimension(760, 145));
    }

    public void actualizarFila(FilaPrioridad<TurnoRecepcion> fila) {
        this.fila = fila;
        int n = (fila == null) ? 0 : fila.getTamano();
        int ancho = Math.max(760, 40 + n * (ANCHO_TARJETA + ESPACIO) + 80);
        setPreferredSize(new Dimension(ancho, 145));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(new Color(25, 70, 55));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        int total = (fila == null) ? 0 : fila.getTamano();
        g2.drawString("Fila Dinamica de Prioridad (FRENTE -> FIN)  |  En espera: " + total
                + "   [Dorado: P1 VIP | Azul: P2 Reservacion | Gris: P3 General]", 12, 20);

        if (fila == null || fila.estaVacia()) {
            g2.setColor(new Color(120, 130, 135));
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            g2.drawString("FRENTE -> NULL   (No hay comensales en espera)", 20, 78);
            g2.dispose();
            return;
        }

        int x = 22;
        int y = 46;
        NodoPrioridad<TurnoRecepcion> aux = fila.getFrenteNodo();
        boolean esFrente = true;

        while (aux != null) {
            TurnoRecepcion t = aux.getDato();
            int p = aux.getPrioridad();

            Color fondo;
            Color borde;
            if (p == 1) {
                fondo = new Color(255, 241, 194);
                borde = new Color(195, 135, 0);
            } else if (p == 2) {
                fondo = new Color(214, 236, 255);
                borde = new Color(40, 105, 175);
            } else {
                fondo = new Color(235, 240, 242);
                borde = new Color(100, 115, 125);
            }

            if (esFrente) {
                g2.setColor(new Color(180, 40, 40));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.drawString("FRENTE (Siguiente)", x + 22, y - 5);
                esFrente = false;
            }

            g2.setColor(fondo);
            g2.fillRoundRect(x, y, ANCHO_TARJETA, ALTO_TARJETA, 12, 12);
            g2.setStroke(new BasicStroke(1.8f));
            g2.setColor(borde);
            g2.drawRoundRect(x, y, ANCHO_TARJETA, ALTO_TARJETA, 12, 12);

            g2.setColor(new Color(25, 30, 38));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString("P" + p + " | Turno #" + t.getNumeroTurno() + " (" + t.getPersonas() + "p)", x + 8, y + 18);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            String nom = t.getCliente().getNombreCompleto();
            if (nom.length() > 20) {
                nom = nom.substring(0, 19) + ".";
            }
            g2.drawString(nom, x + 8, y + 36);

            g2.setFont(new Font("Consolas", Font.PLAIN, 10));
            g2.setColor(new Color(70, 80, 95));
            g2.drawString(t.getCliente().getCurp(), x + 8, y + 52);
            g2.drawString("Hora: " + t.getHoraLlegada(), x + 8, y + 66);

            // Flecha hacia el siguiente nodo
            int ax1 = x + ANCHO_TARJETA;
            int ay = y + ALTO_TARJETA / 2;
            int ax2 = ax1 + ESPACIO;
            g2.setStroke(new BasicStroke(2.0f));
            g2.setColor(new Color(70, 90, 105));
            g2.drawLine(ax1, ay, ax2 - 4, ay);
            int[] px = { ax2 - 2, ax2 - 10, ax2 - 10 };
            int[] py = { ay, ay - 5, ay + 5 };
            g2.fillPolygon(px, py, 3);

            x += ANCHO_TARJETA + ESPACIO;
            aux = aux.getSiguiente();
        }

        // Etiqueta NULL al final
        g2.setColor(new Color(120, 125, 130));
        g2.setFont(new Font("Consolas", Font.BOLD, 12));
        g2.drawString("NULL", x + 2, y + ALTO_TARJETA / 2 + 4);

        g2.dispose();
    }
}
