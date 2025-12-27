/*
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

public class GraphGUI {

    private final boolean showIndividualBCCs;

    public GraphGUI(boolean showIndividualBCCs) {
        this.showIndividualBCCs = showIndividualBCCs;
    }

    public void visualiseBCC(
            Graph<Vertex> graph,
            List<Graph<Vertex>> bccList,
            Set<Vertex> articulationPoints
    ) {

        // Overview window (ALWAYS shown)
        SwingUtilities.invokeLater(() ->
                createOverviewFrame(graph, bccList, articulationPoints)
        );

        // Individual BCC windows (OPTIONAL)
        if (showIndividualBCCs) {
            Color[] colors = {
                    Color.RED, Color.BLUE, Color.GREEN,
                    Color.MAGENTA, Color.ORANGE, Color.CYAN
            };

            int i = 1;
            for (Graph<Vertex> bcc : bccList) {
                Color c = colors[i % colors.length];
                int index = i++;
                SwingUtilities.invokeLater(() ->
                        createBCCFrame(bcc, "BCC " + index, c)
                );
            }
        }
    }

    private void createBCCFrame(
            Graph<Vertex> graph,
            String title,
            Color edgeColor
    ) {
        JFrame frame = baseFrame(title);
        GraphPanel panel = new GraphPanel(graph, edgeColor);
        frame.add(panel, BorderLayout.CENTER);
        frame.add(toolbar(panel), BorderLayout.NORTH);
        frame.setVisible(true);
    }

    private void createOverviewFrame(
            Graph<Vertex> graph,
            List<Graph<Vertex>> bccList,
            Set<Vertex> articulationPoints
    ) {
        JFrame frame = baseFrame("Overview (Original + All BCCs)");
        OverviewPanel panel =
                new OverviewPanel(graph, bccList, articulationPoints);
        frame.add(panel, BorderLayout.CENTER);
        frame.add(toolbar(panel), BorderLayout.NORTH);
        frame.setVisible(true);
    }

    private JFrame baseFrame(String title) {
        JFrame frame = new JFrame(title);
        frame.setSize(900, 900);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        return frame;
    }

    private JToolBar toolbar(JPanel panel) {
        JToolBar bar = new JToolBar();
        JButton save = new JButton("Save as PNG");
        save.addActionListener(e -> savePanel(panel));
        bar.add(save);
        return bar;
    }

    private void savePanel(JPanel panel) {
        BufferedImage img = new BufferedImage(
                panel.getWidth(),
                panel.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g2 = img.createGraphics();
        panel.paint(g2);
        g2.dispose();

        try {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(panel) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                ImageIO.write(img, "png",
                        new File(f.getAbsolutePath() + ".png"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static class GraphPanel extends JPanel {

        protected Graph<Vertex> graph;
        protected Map<Vertex, Point> pos = new HashMap<>();
        protected int radius = 25;
        protected Color edgeColor;

        private Vertex dragged = null;

        GraphPanel(Graph<Vertex> graph, Color edgeColor) {
            this.graph = graph;
            this.edgeColor = edgeColor;
            setBackground(Color.WHITE);
            layoutVertices();
            enableDrag();
        }

        protected void layoutVertices() {
            int n = graph.vertexCount();
            int cx = 450, cy = 450;
            int r = 320;
            int i = 0;

            for (Vertex v : graph.getVertices()) {
                double a = 2 * Math.PI * i / n;
                pos.put(v, new Point(
                        (int) (cx + r * Math.cos(a)),
                        (int) (cy + r * Math.sin(a))
                ));
                i++;
            }
        }

        private void enableDrag() {
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    for (Vertex v : pos.keySet()) {
                        if (pos.get(v).distance(e.getPoint()) <= radius) {
                            dragged = v;
                            break;
                        }
                    }
                }
                public void mouseReleased(MouseEvent e) {
                    dragged = null;
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) {
                    if (dragged != null) {
                        pos.put(dragged, e.getPoint());
                        repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            drawEdges(g2);
            drawVertices(g2);
        }

        protected void drawEdges(Graphics2D g2) {
            g2.setColor(edgeColor);
            g2.setStroke(new BasicStroke(2));
            for (Edge<Vertex> e : graph.getEdges()) {
                Point a = pos.get(e.u);
                Point b = pos.get(e.v);
                if (a != null && b != null)
                    g2.drawLine(a.x, a.y, b.x, b.y);
            }
        }

        protected void drawVertices(Graphics2D g2) {
            for (Vertex v : graph.getVertices()) {
                Point p = pos.get(v);
                if (p == null) continue;

                g2.setColor(new Color(173, 216, 230));
                g2.fillOval(p.x - radius, p.y - radius,
                        2 * radius, 2 * radius);

                g2.setColor(Color.BLACK);
                g2.drawOval(p.x - radius, p.y - radius,
                        2 * radius, 2 * radius);

                String s = v.toString();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(s,
                        p.x - fm.stringWidth(s) / 2,
                        p.y + 5);
            }
        }
    }

    private static class OverviewPanel extends GraphPanel {

        private final List<Graph<Vertex>> bccList;
        private final Set<Vertex> articulation;
        private final Color[] colors = {
                Color.RED, Color.BLUE, Color.GREEN,
                Color.MAGENTA, Color.ORANGE, Color.CYAN
        };

        OverviewPanel(
                Graph<Vertex> graph,
                List<Graph<Vertex>> bccList,
                Set<Vertex> articulation
        ) {
            super(graph, Color.LIGHT_GRAY);
            this.bccList = bccList;
            this.articulation = articulation;
        }

        @Override
        protected void drawEdges(Graphics2D g2) {

            // Original graph
            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1));
            for (Edge<Vertex> e : graph.getEdges()) {
                Point a = pos.get(e.u);
                Point b = pos.get(e.v);
                if (a != null && b != null)
                    g2.drawLine(a.x, a.y, b.x, b.y);
            }

            // BCC overlays
            int i = 0;
            for (Graph<Vertex> bcc : bccList) {
                g2.setColor(colors[i % colors.length]);
                g2.setStroke(new BasicStroke(3));
                for (Edge<Vertex> e : bcc.getEdges()) {
                    Point a = pos.get(e.u);
                    Point b = pos.get(e.v);
                    if (a != null && b != null)
                        g2.drawLine(a.x, a.y, b.x, b.y);
                }
                i++;
            }
        }

        @Override
        protected void drawVertices(Graphics2D g2) {
            for (Vertex v : graph.getVertices()) {
                Point p = pos.get(v);
                if (p == null) continue;

                if (articulation.contains(v))
                    g2.setColor(Color.RED);
                else
                    g2.setColor(new Color(173, 216, 230));

                g2.fillOval(p.x - radius, p.y - radius,
                        2 * radius, 2 * radius);

                g2.setColor(Color.BLACK);
                g2.drawOval(p.x - radius, p.y - radius,
                        2 * radius, 2 * radius);

                String s = v.toString();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(s,
                        p.x - fm.stringWidth(s) / 2,
                        p.y + 5);
            }
        }
    }
}
*/


import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

public class GraphGUI {

    private final boolean showIndividualBCCs;

    public GraphGUI(boolean showIndividualBCCs) {
        this.showIndividualBCCs = showIndividualBCCs;
    }

    /* =========================================================
       PUBLIC ENTRY
       ========================================================= */
    public void visualiseBCC(
            Graph<Vertex> graph,
            List<Graph<Vertex>> bccList,
            Set<Vertex> articulationPoints,
            Map<Vertex, Long> dfsNo,
            Map<Vertex, Long> lowPt
    ) {
        SwingUtilities.invokeLater(() ->
                createOverviewFrame(graph, bccList, articulationPoints, dfsNo, lowPt)
        );

        if (showIndividualBCCs) {
            int i = 1;
            for (Graph<Vertex> bcc : bccList) {

                final int index = i;                 // ← final copy
                final Color color = ColorPalette.get(index);

                SwingUtilities.invokeLater(() ->
                    createBCCFrame(bcc, "BCC " + index, color, dfsNo, lowPt)
                );

                i++;
            }

        }
    }

    /* =========================================================
       FRAME CREATION
       ========================================================= */
    private JFrame baseFrame(String title) {
        JFrame f = new JFrame(title);
        f.setSize(1000, 1000);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        return f;
    }

    private void createBCCFrame(
            Graph<Vertex> graph,
            String title,
            Color edgeColor,
            Map<Vertex, Long> dfsNo,
            Map<Vertex, Long> lowPt
    ) {
        JFrame f = baseFrame(title);
        GraphPanel p = new GraphPanel(graph, edgeColor, dfsNo, lowPt, null);
        f.add(p, BorderLayout.CENTER);
        f.add(toolbar(p), BorderLayout.NORTH);
        f.setVisible(true);
    }

    private void createOverviewFrame(
            Graph<Vertex> graph,
            List<Graph<Vertex>> bccList,
            Set<Vertex> articulation,
            Map<Vertex, Long> dfsNo,
            Map<Vertex, Long> lowPt
    ) {
        JFrame f = baseFrame("Overview (Original + All BCCs)");
        OverviewPanel p = new OverviewPanel(graph, bccList, articulation, dfsNo, lowPt);
        f.add(p, BorderLayout.CENTER);
        f.add(toolbar(p), BorderLayout.NORTH);
        f.setVisible(true);
    }

    /* =========================================================
       TOOLBAR
       ========================================================= */
    private JToolBar toolbar(JPanel panel) {
        JToolBar bar = new JToolBar();
        JButton save = new JButton("Save as PNG");
        save.addActionListener(e -> savePanel(panel));
        bar.add(save);
        return bar;
    }

    private void savePanel(JPanel panel) {
        BufferedImage img = new BufferedImage(
                panel.getWidth(),
                panel.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g = img.createGraphics();
        panel.paint(g);
        g.dispose();

        try {
            JFileChooser ch = new JFileChooser();
            if (ch.showSaveDialog(panel) == JFileChooser.APPROVE_OPTION) {
                ImageIO.write(img, "png",
                        new File(ch.getSelectedFile() + ".png"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /* =========================================================
       BASE GRAPH PANEL
       ========================================================= */
    private static class GraphPanel extends JPanel {

        protected Graph<Vertex> graph;
        protected Color edgeColor;
        protected Map<Vertex, Point> pos = new HashMap<>();
        protected Map<Vertex, Long> dfsNo, lowPt;
        protected Set<Vertex> articulation;
        protected Map<Vertex, Color> vertexColors = new HashMap<>();

        private Vertex dragged;

        GraphPanel(
                Graph<Vertex> graph,
                Color edgeColor,
                Map<Vertex, Long> dfsNo,
                Map<Vertex, Long> lowPt,
                Set<Vertex> articulation
        ) {
            this.graph = graph;
            this.edgeColor = edgeColor;
            this.dfsNo = dfsNo;
            this.lowPt = lowPt;
            this.articulation = articulation;
            setBackground(Color.WHITE);
            layoutVertices();
            assignVertexColors();
            enableDrag();
        }

        protected void layoutVertices() {
            int n = graph.vertexCount();
            int cx = 500, cy = 500, r = 380;
            int i = 0;
            for (Vertex v : graph.getVertices()) {
                double a = 2 * Math.PI * i++ / n;
                pos.put(v, new Point(
                        (int) (cx + r * Math.cos(a)),
                        (int) (cy + r * Math.sin(a))
                ));
            }
        }

        protected void assignVertexColors() {
            int i = 0;
            for (Vertex v : graph.getVertices()) {
                vertexColors.put(v, ColorPalette.get(i++));
            }
        }

        protected void enableDrag() {
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    for (Vertex v : pos.keySet()) {
                        if (pos.get(v).distance(e.getPoint()) <= computeRadius(v, getGraphics())) {
                            dragged = v;
                            break;
                        }
                    }
                }
                public void mouseReleased(MouseEvent e) {
                    dragged = null;
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) {
                    if (dragged != null) {
                        pos.put(dragged, e.getPoint());
                        repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            drawEdges(g2);
            drawVertices(g2);
        }

        protected void drawEdges(Graphics2D g2) {
            g2.setColor(edgeColor);
            g2.setStroke(new BasicStroke(3));
            for (Edge<Vertex> e : graph.getEdges()) {
                Point a = pos.get(e.u);
                Point b = pos.get(e.v);
                if (a != null && b != null)
                    g2.drawLine(a.x, a.y, b.x, b.y);
            }
        }

        protected void drawVertices(Graphics2D g2) {
            FontMetrics fm = g2.getFontMetrics();

            for (Vertex v : graph.getVertices()) {
                Point p = pos.get(v);
                if (p == null) continue;

                String l1 = v.toString();
                String l2 = "dfs=" + dfsNo.get(v);
                String l3 = "low=" + lowPt.get(v);

                int w = Math.max(
                        fm.stringWidth(l1),
                        Math.max(fm.stringWidth(l2), fm.stringWidth(l3))
                );
                int h = fm.getHeight() * 3;
                int r = Math.max(w / 2, h / 2) + 12;

                Color fill =
                        articulation != null && articulation.contains(v)
                                ? (new Color(220, 80, 80))
                                : vertexColors.get(v);

                g2.setColor(fill);
                g2.fillOval(p.x - r, p.y - r, 2 * r, 2 * r);
                //g2.setColor(Color.BLACK);
                g2.setColor(new Color(80, 80, 80));
                g2.drawOval(p.x - r, p.y - r, 2 * r, 2 * r);

                int y = p.y - fm.getHeight();
                g2.drawString(l1, p.x - fm.stringWidth(l1) / 2, y);
                y += fm.getHeight();
                g2.drawString(l2, p.x - fm.stringWidth(l2) / 2, y);
                y += fm.getHeight();
                g2.drawString(l3, p.x - fm.stringWidth(l3) / 2, y);
            }
        }

        protected int computeRadius(Vertex v, Graphics g) {
            if (g == null) return 30;
            FontMetrics fm = g.getFontMetrics();
            int w = Math.max(
                    fm.stringWidth(v.toString()),
                    Math.max(
                            fm.stringWidth("dfs=" + dfsNo.get(v)),
                            fm.stringWidth("low=" + lowPt.get(v))
                    )
            );
            return Math.max(w / 2, fm.getHeight() * 3 / 2) + 12;
        }
    }

    /* =========================================================
       OVERVIEW PANEL
       ========================================================= */
    private static class OverviewPanel extends GraphPanel {

        private final List<Graph<Vertex>> bccList;

        OverviewPanel(
                Graph<Vertex> graph,
                List<Graph<Vertex>> bccList,
                Set<Vertex> articulation,
                Map<Vertex, Long> dfsNo,
                Map<Vertex, Long> lowPt
        ) {
            super(graph, Color.LIGHT_GRAY, dfsNo, lowPt, articulation);
            this.bccList = bccList;
        }

        @Override
        protected void drawEdges(Graphics2D g2) {

            // background graph
            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1));
            for (Edge<Vertex> e : graph.getEdges()) {
                Point a = pos.get(e.u);
                Point b = pos.get(e.v);
                if (a != null && b != null)
                    g2.drawLine(a.x, a.y, b.x, b.y);
            }

            // BCC overlays
            int i = 0;
            for (Graph<Vertex> bcc : bccList) {
                g2.setColor(ColorPalette.get(i));
                g2.setStroke(new BasicStroke(3));
                for (Edge<Vertex> e : bcc.getEdges()) {
                    Point a = pos.get(e.u);
                    Point b = pos.get(e.v);
                    if (a != null && b != null)
                        g2.drawLine(a.x, a.y, b.x, b.y);
                }
                i++;
            }
        }
    }

    /* =========================================================
       COLOR PALETTE
       ========================================================= */
    private static class ColorPalette {
        static Color get(int i) {
            float hue = (i * 0.6180339887f) % 1;
            //return Color.getHSBColor(hue, 0.55f, 0.9f);
            return Color.getHSBColor(hue, 0.35f, 0.97f);

        }
    }
}
