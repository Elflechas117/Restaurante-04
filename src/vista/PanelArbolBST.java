// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package vista;

import estructuras.ArbolBST;
import estructuras.NodoArbol;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import modelo.Comanda;

/**
 * Lienzo grafico vectorial (JPanel) que dibuja en tiempo real los nodos y ramas
 * del Arbol Binario de Busqueda (BST) de Comandas del Cliente seleccionado.
 * Construido sin java.util.*.
 */
public class PanelArbolBST extends JPanel {

    private static final int ANCHO_NODO = 90;
    private static final int ALTO_NODO = 38;
    private static final int PASO_Y = 60;
    private static final int MARGEN_Y = 30;

    private ArbolBST<Comanda> arbol;
    private String tituloCliente = "Seleccione un cliente";
    private String folioResaltado = null;

    public PanelArbolBST() {
        setBackground(new Color(250, 252, 255));
        setPreferredSize(new Dimension(540, 230));
    }

    public void actualizarArbol(ArbolBST<Comanda> arbol, String tituloCliente, String folioResaltado) {
        this.arbol = arbol;
        this.tituloCliente = (tituloCliente == null) ? "Sin cliente" : tituloCliente;
        this.folioResaltado = folioResaltado;
        int prof = (arbol == null) ? 0 : arbol.profundidad();
        int ancho = (prof <= 3) ? 540 : Math.max(540, (1 << Math.min(prof, 4)) * 75);
        int alto = Math.max(220, MARGEN_Y + prof * PASO_Y + 18);
        setPreferredSize(new Dimension(ancho, alto));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Encabezado del lienzo
        g2.setColor(new Color(30, 58, 95));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        int nodos = (arbol == null) ? 0 : arbol.getTamano();
        int prof = (arbol == null) ? 0 : arbol.profundidad();
        g2.drawString("BST Comandas de: " + tituloCliente + "  |  Nodos: " + nodos + "  |  Niveles: " + prof, 12, 20);

        if (arbol == null || arbol.estaVacio()) {
            g2.setColor(new Color(120, 130, 145));
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            g2.drawString("(El cliente seleccionado no tiene comandas en el Arbol BST)", 18, 65);
            g2.dispose();
            return;
        }

        int anchoDibujo = Math.max(getWidth(), getPreferredSize().width);
        dibujarRamas(g2, arbol.getRaiz(), 20, anchoDibujo - 20, 0);
        dibujarNodos(g2, arbol.getRaiz(), 20, anchoDibujo - 20, 0);
        g2.dispose();
    }

    private void dibujarRamas(Graphics2D g2, NodoArbol<Comanda> nodo, int xMin, int xMax, int nivel) {
        if (nodo == null) {
            return;
        }
        int x = (xMin + xMax) / 2;
        int y = MARGEN_Y + nivel * PASO_Y + ALTO_NODO / 2;

        g2.setStroke(new BasicStroke(2.0f));
        g2.setColor(new Color(95, 115, 140));

        if (nodo.getIzquierdo() != null) {
            int xIzq = (xMin + x) / 2;
            int yHijo = MARGEN_Y + (nivel + 1) * PASO_Y + ALTO_NODO / 2;
            g2.drawLine(x, y, xIzq, yHijo);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(new Color(40, 110, 70));
            g2.drawString("<", (x + xIzq) / 2 - 10, (y + yHijo) / 2);
            dibujarRamas(g2, nodo.getIzquierdo(), xMin, x, nivel + 1);
        }
        if (nodo.getDerecho() != null) {
            int xDer = (x + xMax) / 2;
            int yHijo = MARGEN_Y + (nivel + 1) * PASO_Y + ALTO_NODO / 2;
            g2.setColor(new Color(95, 115, 140));
            g2.drawLine(x, y, xDer, yHijo);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(new Color(150, 70, 40));
            g2.drawString(">", (x + xDer) / 2 + 4, (y + yHijo) / 2);
            dibujarRamas(g2, nodo.getDerecho(), x, xMax, nivel + 1);
        }
    }

    private void dibujarNodos(Graphics2D g2, NodoArbol<Comanda> nodo, int xMin, int xMax, int nivel) {
        if (nodo == null) {
            return;
        }
        int x = (xMin + xMax) / 2;
        int yTop = MARGEN_Y + nivel * PASO_Y;
        int xLeft = x - ANCHO_NODO / 2;

        Comanda c = nodo.getDato();
        boolean resaltado = folioResaltado != null && folioResaltado.equals(c.getFolio());

        Color fondo;
        if (resaltado) {
            fondo = new Color(255, 214, 102);
        } else if (c.getSaldoPendiente() > 0.0) {
            fondo = new Color(215, 236, 255);
        } else {
            fondo = new Color(214, 245, 224);
        }

        // Sombra suave
        g2.setColor(new Color(200, 210, 222));
        g2.fillRoundRect(xLeft + 2, yTop + 2, ANCHO_NODO, ALTO_NODO, 14, 14);

        // Caja del nodo
        g2.setColor(fondo);
        g2.fillRoundRect(xLeft, yTop, ANCHO_NODO, ALTO_NODO, 14, 14);
        g2.setStroke(new BasicStroke(resaltado ? 2.4f : 1.5f));
        g2.setColor(resaltado ? new Color(190, 110, 0) : new Color(45, 85, 130));
        g2.drawRoundRect(xLeft, yTop, ANCHO_NODO, ALTO_NODO, 14, 14);

        // Texto: Folio 10 digitos arriba, Mesa + Saldo abajo
        g2.setColor(new Color(20, 30, 45));
        g2.setFont(new Font("Consolas", Font.BOLD, 10));
        FontMetrics fm1 = g2.getFontMetrics();
        String linea1 = c.getFolio();
        g2.drawString(linea1, x - fm1.stringWidth(linea1) / 2, yTop + 15);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        FontMetrics fm2 = g2.getFontMetrics();
        String linea2 = "M" + c.getMesaAsignada() + " | $" + String.format("%.2f", c.getSaldoPendiente());
        g2.drawString(linea2, x - fm2.stringWidth(linea2) / 2, yTop + 30);

        dibujarNodos(g2, nodo.getIzquierdo(), xMin, x, nivel + 1);
        dibujarNodos(g2, nodo.getDerecho(), x, xMax, nivel + 1);
    }
}
