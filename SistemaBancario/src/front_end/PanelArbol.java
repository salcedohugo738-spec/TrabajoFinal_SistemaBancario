/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package front_end;

import Nodos.NodoArbol;
import back_end.ArbolCuentas;
import back_end.Cuenta;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Panel que dibuja el arbol BST de cuentas, ordenado por saldo:
 * la posicion x la da el indice inorden (de menor a mayor saldo)
 * y la posicion y la profundidad del nodo.
 */
public class PanelArbol extends JPanel {

    private ArbolCuentas<Cuenta> arbol;
    private String modoRecorrido = "Inorden";
    private Cuenta[] ordenRecorrido = null;

    public PanelArbol() {
        setBackground(Color.WHITE);
    }

    /** Recorrido que numera los nodos: Inorden, Preorden o Postorden. */
    public void setRecorrido(String modo, Cuenta[] orden) {
        this.modoRecorrido = modo;
        this.ordenRecorrido = orden;
        repaint();
    }

    public String getModoRecorrido() {
        return modoRecorrido;
    }

    public void setArbol(ArbolCuentas<Cuenta> arbol) {
        this.arbol = arbol;
        if (arbol != null && !arbol.estaVacio()) {
            if ("Preorden".equals(modoRecorrido)) {
                ordenRecorrido = arbol.getPreordenCuentas();
            } else if ("Postorden".equals(modoRecorrido)) {
                ordenRecorrido = arbol.getPostordenCuentas();
            } else {
                ordenRecorrido = arbol.getInordenCuentas();
            }
        } else {
            ordenRecorrido = null;
        }
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int n = (arbol == null) ? 0 : arbol.getTamano();
        return new Dimension(Math.max(520, 90 * n + 60), 330);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (arbol == null || arbol.estaVacio()) {
            g2.setColor(Color.GRAY);
            FontMetrics fm = g2.getFontMetrics();
            String texto = "Sin cuentas para este cliente. Cree una cuenta o elija otra CURP.";
            g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2, getHeight() / 2);
        } else {
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Recorrido: " + modoRecorrido + " - ordenado por saldo (numeros dorados = orden de visita)", 10, 16);
            dibujar(g2);
        }
        g2.dispose();
    }

    private void dibujar(Graphics2D g2) {
        Cuenta[] inorden = arbol.getInordenCuentas();
        int n = inorden.length;
        int ancho = Math.max(getWidth(), 90 * n + 60);
        int[] xs = new int[n];
        int[] ys = new int[n];
        int[] prof = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = 45 + i * 90;
            if (n == 1) {
                xs[i] = ancho / 2;
            }
            prof[i] = profundidad(arbol.getRaiz(), inorden[i].getNumeroCuenta(), 0);
            ys[i] = 45 + prof[i] * 70;
        }
        g2.setStroke(new BasicStroke(1.6f));
        dibujarAristas(g2, arbol.getRaiz(), xs, ys, inorden);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < n; i++) {
            int x = xs[i];
            int y = ys[i];
            g2.setColor(new Color(0xD6E6FA));
            g2.fillOval(x - 26, y - 26, 52, 52);
            g2.setColor(new Color(0x2F5D8C));
            g2.drawOval(x - 26, y - 26, 52, 52);
            String ultimos = inorden[i].getNumeroCuenta().substring(6);
            g2.setColor(Color.BLACK);
            g2.drawString(ultimos, x - fm.stringWidth(ultimos) / 2, y + fm.getAscent() / 2 - 1);
            g2.setColor(Color.DARK_GRAY);
            String num = inorden[i].getNumeroCuenta();
            g2.drawString(num, x - fm.stringWidth(num) / 2, y + 42);
            String saldo = "$" + String.format("%.2f", inorden[i].getSaldo());
            g2.setColor(new Color(0x1E7A34));
            g2.drawString(saldo, x - fm.stringWidth(saldo) / 2, y + 56);
            int pos = indiceEnOrden(inorden[i].getNumeroCuenta());
            if (pos >= 0) {
                String etiqueta = String.valueOf(pos + 1);
                g2.setColor(new Color(0xC9A227));
                g2.fillOval(x + 14, y - 38, 22, 22);
                g2.setColor(Color.BLACK);
                g2.drawOval(x + 14, y - 38, 22, 22);
                g2.drawString(etiqueta, x + 25 - fm.stringWidth(etiqueta) / 2, y - 23);
            }
        }
    }

    private int profundidad(NodoArbol<Cuenta> nodo, String numero, int nivel) {
        if (nodo == null) {
            return 0;
        }
        if (nodo.getDato().getNumeroCuenta().equals(numero)) {
            return nivel;
        }
        int izq = profundidad(nodo.getIzquierda(), numero, nivel + 1);
        if (izq > nivel) {
            return izq;
        }
        return profundidad(nodo.getDerecha(), numero, nivel + 1);
    }

    private int indiceEnOrden(String numero) {
        if (ordenRecorrido == null) {
            return -1;
        }
        for (int i = 0; i < ordenRecorrido.length; i++) {
            if (ordenRecorrido[i] != null && ordenRecorrido[i].getNumeroCuenta().equals(numero)) {
                return i;
            }
        }
        return -1;
    }

    private int indiceDe(Cuenta[] inorden, String numero) {
        for (int i = 0; i < inorden.length; i++) {
            if (inorden[i].getNumeroCuenta().equals(numero)) {
                return i;
            }
        }
        return -1;
    }

    private void dibujarAristas(Graphics2D g2, NodoArbol<Cuenta> nodo, int[] xs, int[] ys, Cuenta[] inorden) {
        if (nodo == null) {
            return;
        }
        int i = indiceDe(inorden, nodo.getDato().getNumeroCuenta());
        if (i < 0) {
            return;
        }
        g2.setColor(new Color(0x555555));
        if (nodo.getIzquierda() != null) {
            int j = indiceDe(inorden, nodo.getIzquierda().getDato().getNumeroCuenta());
            if (j >= 0) {
                g2.drawLine(xs[i], ys[i] + 26, xs[j], ys[j] - 26);
            }
        }
        if (nodo.getDerecha() != null) {
            int j = indiceDe(inorden, nodo.getDerecha().getDato().getNumeroCuenta());
            if (j >= 0) {
                g2.drawLine(xs[i], ys[i] + 26, xs[j], ys[j] - 26);
            }
        }
        dibujarAristas(g2, nodo.getIzquierda(), xs, ys, inorden);
        dibujarAristas(g2, nodo.getDerecha(), xs, ys, inorden);
    }
}
