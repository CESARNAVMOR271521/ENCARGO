package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.Element;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public class ConfiguracionPanel extends JPanel {

    private final Color BG_MAIN = Color.BLACK;
    private final Color COLOR_CARD_BORDER = new Color(0, 191, 255); // Cyan-ish blue like image
    private final Color COLOR_TEXT_ORANGE = new Color(255, 140, 0);
    private final Color COLOR_BTN_BLUE = new Color(100, 149, 237);

    private JTextField txtEmpresa, txtDireccion, txtTelefono, txtMensaje;

    public ConfiguracionPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("PANEL DE CONFIGURACIÓN");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(COLOR_TEXT_ORANGE);
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblTitulo, BorderLayout.NORTH);

        JPanel pnlGrid = new JPanel(new GridLayout(3, 2, 20, 20));
        pnlGrid.setBackground(BG_MAIN);
        pnlGrid.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // Create 6 Cards based on image
        pnlGrid.add(createCard("Base de Datos", "Configurar conexión a la base de datos", "Configurar", "store.png",
                e -> configDB()));
        pnlGrid.add(
                createCard("Backup y Restauración", "Realizar backup o restaurar datos del sistema", "Respaldar",
                        "Cargar.png",
                        e -> realizarBackup()));
        pnlGrid.add(createCard("Usuarios", "Gestionar usuarios y permisos del sistema", "Configurar", "users.png",
                e -> JOptionPane.showMessageDialog(this, "Gestionar usuarios desde el módulo Empleados.")));
        pnlGrid.add(createCard("Apariencia", "Personalizar tema y colores de la interfaz", "Configurar", null,
                e -> JOptionPane.showMessageDialog(this, "Tema oscuro activo por defecto.")));
        pnlGrid.add(createCard("Reportes", "Configurar formato y destino de reportes", "Configurar", "report.png",
                e -> configReportes()));
        pnlGrid.add(
                createCard("Sistema", "Información del sistema y actualizaciones", "Configurar", "home.png",
                        e -> configSistema()));

        add(pnlGrid, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, String desc, String btnText, String iconName,
            java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(20, 20, 20)); // Slightly lighter black
        card.setBorder(new LineBorder(COLOR_CARD_BORDER, 2));

        JPanel pnlText = new JPanel(new GridLayout(2, 1));
        pnlText.setOpaque(false);
        pnlText.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));

        JLabel lblTitle = new JLabel("📂 " + title); // Using unicode icon simulation
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(COLOR_TEXT_ORANGE);

        JTextArea txtDesc = new JTextArea(desc);
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDesc.setForeground(Color.LIGHT_GRAY);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setLineWrap(true);
        txtDesc.setOpaque(false);
        txtDesc.setEditable(false);

        pnlText.add(lblTitle);
        pnlText.add(txtDesc);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBtn.setOpaque(false);
        pnlBtn.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 10));

        JButton btn = new JButton(btnText);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(new Color(60, 60, 60));
        btn.setForeground(Color.WHITE);

        // Load and set icon if provided
        if (iconName != null) {
            try {
                ImageIcon icon = null;
                java.net.URL url = getClass().getResource("/img/" + iconName);
                if (url != null) {
                    icon = new ImageIcon(url);
                }

                // Fallback or check error
                if (icon == null || icon.getImageLoadStatus() == MediaTracker.ERRORED) {
                    icon = new ImageIcon("src/img/" + iconName);
                }

                if (icon.getImageLoadStatus() != MediaTracker.ERRORED) {
                    Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                    btn.setIcon(new ImageIcon(img));
                }
            } catch (Exception ex) {
                // Ignore icon load error
                System.err.println("Error loading icon " + iconName + ": " + ex.getMessage());
            }
        }

        if (title.contains("Guardar") || title.contains("Backup"))
            btn.setForeground(COLOR_TEXT_ORANGE);
        if (title.contains("Usuarios"))
            btn.setForeground(Color.GREEN);

        btn.setFocusPainted(false);
        btn.addActionListener(action);

        pnlBtn.add(btn);

        card.add(pnlText, BorderLayout.CENTER);
        card.add(pnlBtn, BorderLayout.SOUTH);

        return card;
    }

    private void configDB() {
        JPanel p = new JPanel(new GridLayout(5, 2, 5, 5));
        txtEmpresa = new JTextField();
        txtDireccion = new JTextField();
        txtTelefono = new JTextField();
        txtMensaje = new JTextField();

        Properties prop = new Properties();
        try {
            prop.load(new java.io.FileInputStream("config.properties"));
            txtEmpresa.setText(prop.getProperty("empresa", ""));
            txtDireccion.setText(prop.getProperty("direccion", ""));
            txtTelefono.setText(prop.getProperty("telefono", ""));
            txtMensaje.setText(prop.getProperty("mensaje", ""));
        } catch (Exception e) {
        }

        p.add(new JLabel("Nombre Empresa:"));
        p.add(txtEmpresa);
        p.add(new JLabel("Dirección:"));
        p.add(txtDireccion);
        p.add(new JLabel("Teléfono:"));
        p.add(txtTelefono);
        p.add(new JLabel("Mensaje Ticket:"));
        p.add(txtMensaje);

        JButton btnTest = new JButton("Probar Conexión");
        btnTest.addActionListener(e -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                if (conn != null)
                    JOptionPane.showMessageDialog(this, "Conexión Exitosa!", "DB Check",
                            JOptionPane.INFORMATION_MESSAGE);
                else
                    JOptionPane.showMessageDialog(this, "Error de Conexión", "DB Check", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "DB Check", JOptionPane.ERROR_MESSAGE);
            }
        });
        p.add(new JLabel(""));
        p.add(btnTest);

        if (JOptionPane.showConfirmDialog(this, p, "Configurar Datos Empresa",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                prop.setProperty("empresa", txtEmpresa.getText());
                prop.setProperty("direccion", txtDireccion.getText());
                prop.setProperty("telefono", txtTelefono.getText());
                prop.setProperty("mensaje", txtMensaje.getText());
                prop.store(new FileOutputStream("config.properties"), "Taqueria Config");
                JOptionPane.showMessageDialog(this, "Guardado.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void realizarBackup() {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String path = System.getProperty("user.home") + File.separator + "backup_" + timeStamp + ".sql";
            String cmd = "mysqldump -u root pos_taqueria -r " + path;
            Runtime.getRuntime().exec(cmd);
            JOptionPane.showMessageDialog(this, "Respaldo creado en:\n" + path);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error (Asegúrate que mysqldump está en el PATH): " + e.getMessage());
        }
    }

    private void configReportes() {
        JPanel p = new JPanel(new GridLayout(3, 2, 5, 5));
        JTextField txtInicio = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        JTextField txtFin = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));

        p.add(new JLabel("Fecha Inicio (YYYY-MM-DD):"));
        p.add(txtInicio);
        p.add(new JLabel("Fecha Fin (YYYY-MM-DD):"));
        p.add(txtFin);

        if (JOptionPane.showConfirmDialog(this, p, "Generar Reporte de Ventas",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            generarReporte(txtInicio.getText(), txtFin.getText());
        }
    }

    private void generarReporte(String f1, String f2) {
        try {
            String fileName = "Reporte_Ventas_" + f1 + "_a_" + f2 + ".pdf";
            Document d = new Document();
            PdfWriter.getInstance(d, new FileOutputStream(fileName));
            d.open();

            d.add(new Paragraph("REPORTE DE VENTAS"));
            d.add(new Paragraph("Periodo: " + f1 + " al " + f2));
            d.add(new Paragraph("--------------------------------------------------"));
            d.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.addCell("ID Venta");
            table.addCell("Fecha");
            table.addCell("Metodo");
            table.addCell("Total");

            BigDecimal totalPeriodo = BigDecimal.ZERO;

            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement pst = conn.prepareStatement(
                            "SELECT v.id_venta, v.fecha, m.metodo, v.total FROM ventas v JOIN metodos_pago m ON v.id_metodo = m.id_metodo WHERE DATE(v.fecha) BETWEEN ? AND ?")) {
                pst.setString(1, f1);
                pst.setString(2, f2);
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    table.addCell(String.valueOf(rs.getInt(1)));
                    table.addCell(String.valueOf(rs.getTimestamp(2)));
                    table.addCell(rs.getString(3));
                    table.addCell("$" + rs.getBigDecimal(4));
                    totalPeriodo = totalPeriodo.add(rs.getBigDecimal(4));
                }
            }

            d.add(table);
            d.add(new Paragraph(" "));
            d.add(new Paragraph("TOTAL PERIODO: $" + totalPeriodo));

            d.close();
            Desktop.getDesktop().open(new File(fileName));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar reporte: " + e.getMessage());
        }
    }

    private void configSistema() {
        JOptionPane.showMessageDialog(this, "Versión 1.0\nJava + Swing + MySQL");
    }
}
