// Equipo E03 Restaurante: Moreno Sotelo, Santiago | Pedraza Alvarez, Oscar Uriel | Piña Becerra, Victor Osvaldo

package vista;

import estructuras.GrafoDirigido;
import estructuras.GrafoDirigido.NodoArista;
import estructuras.GrafoDirigido.NodoVertice;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.QuadCurve2D;
import javax.swing.JPanel;

/**
 * Lienzo grafico vectorial (JPanel) que dibuja en tiempo real los vertices (folios de 10 digitos)
 * y las aristas dirigidas ponderadas ($ monto) del Grafo de Transferencias entre Comandas.
 * Construido sin java.util.*.
 */
public class PanelGrafoTransferencias extends JPanel {

    private static final int RADIO_VERTICE = 27;
    private GrafoDirigido<String> grafo;
    private String tituloFiltro = "Todas las comandas";

    public PanelGrafoTransferencias() {
        setBackground(new Color(252, 251, 255));
        setPreferredSize(new Dimension(520, 320));
    }

    public void actualizarGrafo(GrafoDirigido<String> grafo, String tituloFiltro) {
        this.grafo = grafo;
        this.tituloFiltro = (tituloFiltro == null || tituloFiltro.isEmpty()) ? "Todas las comandas" : tituloFiltro;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int vCount = (grafo == null) ? 0 : grafo.getNumVertices();
        int aCount = (grafo == null) ? 0 : grafo.getNumAristas();

        g2.setColor(new Color(65, 35, 110));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.drawString("Grafo Dirigido de Transferencias (" + tituloFiltro + ")  |  Vertices: "
                + vCount + "  |  Aristas: " + aCount, 12, 20);

        if (grafo == null || grafo.estaVacio()) {
            g2.setColor(new Color(120, 125, 140));
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            g2.drawString("(No hay transferencias registradas para graficar)", 18, 65);
            g2.dispose();
            return;
        }

        // Guardamos vertices y sus coordenadas en arreglos paralelos propios (sin java.util)
        String[] etiquetas = new String[vCount];
        int[] xs = new int[vCount];
        int[] ys = new int[vCount];

        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;
        int cy = 28 + (h - 28) / 2;
        int radioX = Math.max(70, Math.min(w / 2 - RADIO_VERTICE - 40, 210));
        int radioY = Math.max(40, (h - 28) / 2 - RADIO_VERTICE - 12);

        NodoVertice<String> aux = grafo.getPrimerVertice();
        int idx = 0;
        while (aux != null && idx < vCount) {
            etiquetas[idx] = aux.getDato();
            if (vCount == 1) {
                xs[idx] = cx;
                ys[idx] = cy;
            } else {
                double ang = -Math.PI / 2.0 + (2.0 * Math.PI * idx) / vCount;
                xs[idx] = (int) Math.round(cx + radioX * Math.cos(ang));
                ys[idx] = (int) Math.round(cy + radioY * Math.sin(ang));
            }
            aux = aux.getSiguiente();
            idx++;
        }

        // 1. Dibujar aristas dirigidas ponderadas con ligera curvatura y punta de flecha
        aux = grafo.getPrimerVertice();
        int iOrig = 0;
        while (aux != null && iOrig < vCount) {
            NodoArista<String> arista = aux.getPrimeraArista();
            while (arista != null) {
                int iDest = buscarIndice(etiquetas, arista.getDestino().getDato());
                if (iDest >= 0) {
                    dibujarAristaCurva(g2, xs[iOrig], ys[iOrig], xs[iDest], ys[iDest], arista.getPeso());
                }
                arista = arista.getSiguiente();
            }
            aux = aux.getSiguiente();
            iOrig++;
        }

        // 2. Dibujar vertices
        for (int i = 0; i < vCount; i++) {
            int x = xs[i];
            int y = ys[i];

            g2.setColor(new Color(210, 200, 230));
            g2.fillOval(x - RADIO_VERTICE + 2, y - RADIO_VERTICE + 2, RADIO_VERTICE * 2, RADIO_VERTICE * 2);

            g2.setColor(new Color(235, 224, 255));
            g2.fillOval(x - RADIO_VERTICE, y - RADIO_VERTICE, RADIO_VERTICE * 2, RADIO_VERTICE * 2);

            g2.setStroke(new BasicStroke(2.0f));
            g2.setColor(new Color(85, 45, 145));
            g2.drawOval(x - RADIO_VERTICE, y - RADIO_VERTICE, RADIO_VERTICE * 2, RADIO_VERTICE * 2);

            // Dividir el folio de 10 digitos en 2 lineas de 5 digitos para lectura nitida dentro del circulo
            String folio = etiquetas[i];
            g2.setColor(new Color(25, 20, 45));
            g2.setFont(new Font("Consolas", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            if (folio.length() == 10) {
                String p1 = folio.substring(0, 5);
                String p2 = folio.substring(5);
                g2.drawString(p1, x - fm.stringWidth(p1) / 2, y - 1);
                g2.drawString(p2, x - fm.stringWidth(p2) / 2, y + 11);
            } else {
                g2.drawString(folio, x - fm.stringWidth(folio) / 2, y + 4);
            }
        }

        g2.dispose();
    }

    private int buscarIndice(String[] etiquetas, String valor) {
        for (int i = 0; i < etiquetas.length; i++) {
            if (etiquetas[i].equals(valor)) {
                return i;
            }
        }
        return -1;
    }

    private void dibujarAristaCurva(Graphics2D g2, int x1, int y1, int x2, int y2, double peso) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dist = Math.hypot(dx, dy);
        if (dist < 1.0) {
            return;
        }
        double ux = dx / dist;
        double uy = dy / dist;

        // Desplazamiento perpendicular para curvar suavemente la flecha (evita solapamiento bidireccional)
        double px = -uy;
        double py = ux;
        double curvatura = 16.0;

        double mx = (x1 + x2) / 2.0 + px * curvatura;
        double my = (y1 + y2) / 2.0 + py * curvatura;

        // Punto de llegada sobre el borde del circulo destino siguiendo la tangente desde (mx, my)
        double tdx = x2 - mx;
        double tdy = y2 - my;
        double tdist = Math.hypot(tdx, tdy);
        double tx = tdx / tdist;
        double ty = tdy / tdist;

        double finX = x2 - tx * (RADIO_VERTICE + 3);
        double finY = y2 - ty * (RADIO_VERTICE + 3);

        // Punto de salida sobre el borde del circulo origen
        double sdx = mx - x1;
        double sdy = my - y1;
        double sdist = Math.hypot(sdx, sdy);
        double iniX = x1 + (sdx / sdist) * (RADIO_VERTICE + 2);
        double iniY = y1 + (sdy / sdist) * (RADIO_VERTICE + 2);

        g2.setStroke(new BasicStroke(2.0f));
        g2.setColor(new Color(180, 65, 35));
        QuadCurve2D.Double curva = new QuadCurve2D.Double(iniX, iniY, mx, my, finX, finY);
        g2.draw(curva);

        // Punta de flecha dirigida
        double tamFlecha = 10.0;
        double ang = Math.atan2(ty, tx);
        int fx1 = (int) Math.round(finX - tamFlecha * Math.cos(ang - Math.PI / 6.0));
        int fy1 = (int) Math.round(finY - tamFlecha * Math.sin(ang - Math.PI / 6.0));
        int fx2 = (int) Math.round(finX - tamFlecha * Math.cos(ang + Math.PI / 6.0));
        int fy2 = (int) Math.round(finY - tamFlecha * Math.sin(ang + Math.PI / 6.0));
        int[] polyX = { (int) Math.round(finX), fx1, fx2 };
        int[] polyY = { (int) Math.round(finY), fy1, fy2 };
        g2.fillPolygon(polyX, polyY, 3);

        // Etiqueta de peso ($ monto) en el punto medio de la curva (t = 0.5)
        double labelX = 0.25 * iniX + 0.5 * mx + 0.25 * finX;
        double labelY = 0.25 * iniY + 0.5 * my + 0.25 * finY;
        String textoPeso = "$" + String.format("%.2f", peso);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(textoPeso) + 8;
        int th = fm.getHeight() + 2;
        int lx = (int) Math.round(labelX - tw / 2.0);
        int ly = (int) Math.round(labelY - th / 2.0);

        g2.setColor(new Color(255, 250, 235));
        g2.fillRoundRect(lx, ly, tw, th, 8, 8);
        g2.setStroke(new BasicStroke(1.0f));
        g2.setColor(new Color(190, 95, 40));
        g2.drawRoundRect(lx, ly, tw, th, 8, 8);
        g2.setColor(new Color(130, 35, 10));
        g2.drawString(textoPeso, lx + 4, ly + fm.getAscent() + 1);
    }
}
