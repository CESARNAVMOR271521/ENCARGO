package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color ACCENT_BLUE = new Color(0, 150, 255);
    private final Color ACCENT_GREEN = new Color(0, 200, 100);

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("DASHBOARD DE EVENTOS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(Color.WHITE);
        add(lblTitulo, BorderLayout.NORTH);

        JPanel pnlContent = new JPanel(new GridLayout(1, 3, 20, 20));
        pnlContent.setBackground(BG_MAIN);

        pnlContent.add(createChartPanel("Ventas por Método",
                "SELECT m.metodo, COUNT(*) as val FROM ventas v JOIN metodos_pago m ON v.id_metodo = m.id_metodo GROUP BY m.metodo",
                ACCENT_ORANGE));
        pnlContent.add(createChartPanel("Stock por Categoría",
                "SELECT c.nombre, SUM(p.stock) as val FROM productos p JOIN categorias c ON p.id_categoria = c.id_categoria GROUP BY c.nombre",
                ACCENT_BLUE));
        pnlContent.add(createStatPanel());

        add(pnlContent, BorderLayout.CENTER);

        // Refresh Timer
        new Timer(5000, e -> {
            pnlContent.removeAll();
            pnlContent.add(createChartPanel("Ventas por Método",
                    "SELECT m.metodo, COUNT(*) as val FROM ventas v JOIN metodos_pago m ON v.id_metodo = m.id_metodo GROUP BY m.metodo",
                    ACCENT_ORANGE));
            pnlContent.add(createChartPanel("Stock por Categoría",
                    "SELECT c.nombre, SUM(p.stock) as val FROM productos p JOIN categorias c ON p.id_categoria = c.id_categoria GROUP BY c.nombre",
                    ACCENT_BLUE));
            pnlContent.add(createStatPanel());
            pnlContent.revalidate();
            pnlContent.repaint();
        }).start();
    }

    // Custom Pie Chart Component
    private JPanel createChartPanel(String title, String query, Color baseColor) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight() - 30; // space for title
                int d = Math.min(w, h) - 40;
                int x = (w - d) / 2;
                int y = (h - d) / 2 + 30;

                List<Double> values = new ArrayList<>();
                List<String> labels = new ArrayList<>();
                double total = 0;

                try (Connection conn = DatabaseConnection.getConnection();
                        Statement stmt = conn.createStatement();
                        ResultSet rs = stmt.executeQuery(query)) {
                    while (rs.next()) {
                        double v = rs.getDouble("val");
                        values.add(v);
                        labels.add(rs.getString(1));
                        total += v;
                    }
                } catch (Exception e) {
                }

                if (total == 0) {
                    g2.setColor(Color.DARK_GRAY);
                    g2.fillOval(x, y, d, d);
                    return;
                }

                double startAngle = 0;
                Color[] cols = { baseColor, baseColor.darker(), baseColor.brighter(), new Color(255, 255, 255) };

                for (int i = 0; i < values.size(); i++) {
                    double angle = (values.get(i) / total) * 360;
                    g2.setColor(cols[i % cols.length]);
                    g2.fillArc(x, y, d, d, (int) startAngle, (int) angle);

                    // Simple Legend
                    g2.drawString(labels.get(i) + " (" + (int) values.get(i).doubleValue() + ")", 10, 50 + (i * 20));

                    startAngle += angle;
                }
            }
        };
        p.setBackground(new Color(30, 30, 30));
        p.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        JLabel l = new JLabel(title);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(l, BorderLayout.NORTH);

        return p;
    }

    private JPanel createStatPanel() {
        JPanel p = new JPanel(new GridLayout(3, 1, 10, 10));
        p.setBackground(new Color(30, 30, 30));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        addStat(p, "Total Ventas Hoy", "SELECT COUNT(*) FROM ventas WHERE DATE(fecha_venta) = CURDATE()", ACCENT_GREEN);
        addStat(p, "Productos Activos", "SELECT COUNT(*) FROM productos WHERE activo=1", ACCENT_ORANGE);
        addStat(p, "Clientes Registrados", "SELECT COUNT(*) FROM clientes", ACCENT_BLUE);

        return p;
    }

    private void addStat(JPanel p, String title, String sql, Color c) {
        String val = "0";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next())
                val = String.valueOf(rs.getInt(1));
        } catch (Exception e) {
        }

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_MAIN);
        card.setBorder(BorderFactory.createMatteBorder(0, 5, 0, 0, c));

        JLabel lt = new JLabel(" " + title);
        lt.setForeground(Color.LIGHT_GRAY);
        lt.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lv = new JLabel(" " + val);
        lv.setForeground(Color.WHITE);
        lv.setFont(new Font("Segoe UI", Font.BOLD, 32));

        card.add(lt, BorderLayout.NORTH);
        card.add(lv, BorderLayout.CENTER);
        p.add(card);
    }
}
