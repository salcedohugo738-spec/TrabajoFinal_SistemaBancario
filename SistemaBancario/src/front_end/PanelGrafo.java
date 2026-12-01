/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package front_end;

import Nodos.AristaGrafo;
import back_end.GrafoTransacciones;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Panel que dibuja el grafo de transacciones: cuentas como circulos
 * distribuidos en una circunferencia y transferencias como flechas
 * dirigidas con su monto acumulado como peso.
 */
public class PanelGrafo extends JPanel {

    private static final int RADIO_NODO = 26;
    private GrafoTransacciones<String> grafo;

    public PanelGrafo() {
        setBackground(Color.WHITE);
    }

    public void setGrafo(GrafoTransacciones<String> grafo) {
        this.grafo = grafo;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int n = (grafo == null) ? 0 : grafo.getNumVertices();
        return new Dimension(Math.max(520, 60 * n), Math.max(330, 50 * n));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (grafo == null || grafo.estaVacio()) {
            g2.setColor(Color.GRAY);
            FontMetrics fm = g2.getFontMetrics();
            String texto = "Sin transferencias registradas. El grafo aparecera al registrar una.";
            g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2, getHeight() / 2);
        } else {
            dibujar(g2);
        }
        g2.dispose();
    }

    private int indiceDe(String[] ids, String id) {
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private void dibujar(Graphics2D g2) {
        String[] ids = grafo.obtenerVertices();
        int n = ids.length;
        double cx = getWidth() / 2.0;
        double cy = getHeight() / 2.0;
        double radio = Math.max(0, Math.min(cx, cy) - RADIO_NODO - 34);
        double[] px = new double[n];
        double[] py = new double[n];
        for (int i = 0; i < n; i++) {
            double ang = -Math.PI / 2 + 2 * Math.PI * i / n;
            px[i] = (n == 1) ? cx : cx + radio * Math.cos(ang);
            py[i] = (n == 1) ? cy : cy + radio * Math.sin(ang);
        }
        g2.setStroke(new BasicStroke(1.6f));
        AristaGrafo<String>[] aristas = grafo.obtenerAristas();
        for (int k = 0; k < aristas.length; k++) {
            AristaGrafo<String> a = aristas[k];
            int i = indiceDe(ids, a.getOrigen());
            int j = indiceDe(ids, a.getDestino());
            if (i < 0 || j < 0) {
                continue;
            }
            boolean opuesto = grafo.existeArista(a.getDestino(), a.getOrigen());
            dibujarArista(g2, px[i], py[i], px[j], py[j], a.getPeso(), opuesto);
        }
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < n; i++) {
            int x = (int) Math.round(px[i]);
            int y = (int) Math.round(py[i]);
            g2.setColor(new Color(0xD6E6FA));
            g2.fillOval(x - RADIO_NODO, y - RADIO_NODO, 2 * RADIO_NODO, 2 * RADIO_NODO);
            g2.setColor(new Color(0x2F5D8C));
            g2.drawOval(x - RADIO_NODO, y - RADIO_NODO, 2 * RADIO_NODO, 2 * RADIO_NODO);
            String ultimos = ids[i].substring(6);
            g2.setColor(Color.BLACK);
            g2.drawString(ultimos, x - fm.stringWidth(ultimos) / 2, y + fm.getAscent() / 2 - 1);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(ids[i], x - fm.stringWidth(ids[i]) / 2, y + RADIO_NODO + fm.getAscent() + 1);
        }
    }

    private void dibujarArista(Graphics2D g2, double ax, double ay, double bx, double by,
            double peso, boolean desplazar) {
        double dx = bx - ax;
        double dy = by - ay;
        double largo = Math.hypot(dx, dy);
        if (largo < 1) {
            return;
        }
        double ux = dx / largo;
        double uy = dy / largo;
        double nx = -uy;
        double ny = ux;
        double off = desplazar ? 9 : 0;
        double x1 = ax + ux * RADIO_NODO + nx * off;
        double y1 = ay + uy * RADIO_NODO + ny * off;
        double x2 = bx - ux * RADIO_NODO + nx * off;
        double y2 = by - uy * RADIO_NODO + ny * off;
        g2.setColor(new Color(0x555555));
        g2.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
        double tam = 9;
        Point p1 = new Point((int) (x2 - ux * tam + nx * tam / 2.5), (int) (y2 - uy * tam + ny * tam / 2.5));
        Point p2 = new Point((int) (x2 - ux * tam - nx * tam / 2.5), (int) (y2 - uy * tam - ny * tam / 2.5));
        g2.fillPolygon(new int[]{(int) x2, p1.x, p2.x}, new int[]{(int) y2, p1.y, p2.y}, 3);
        String texto = "$" + String.format("%.2f", peso);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (int) ((x1 + x2) / 2 + nx * (desplazar ? 8 : 10)) - fm.stringWidth(texto) / 2;
        int ty = (int) ((y1 + y2) / 2 + ny * (desplazar ? 8 : 10)) + fm.getAscent() / 2;
        g2.setColor(new Color(0xB03A2E));
        g2.drawString(texto, tx, ty);
    }
}
