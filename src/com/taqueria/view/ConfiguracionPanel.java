package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Properties;

public class ConfiguracionPanel extends JPanel {

    private JTextField txtNombreEmpresa;
    private JTextField txtDireccion;
    private JTextField txtTelefono;
    private JTextField txtMensajeTicket;

    private final Color BG_DARK = new Color(18, 18, 18);
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);

    public ConfiguracionPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_DARK);

        JLabel lblTitulo = new JLabel("  CONFIGURACIÓN DEL SISTEMA");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ACCENT_ORANGE);
        headerPanel.add(lblTitulo, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNombreEmpresa = createStyledField();
        txtDireccion = createStyledField();
        txtTelefono = createStyledField();
        txtMensajeTicket = createStyledField();

        addFormRow(centerPanel, gbc, 0, "Nombre de la Empresa:", txtNombreEmpresa);
        addFormRow(centerPanel, gbc, 1, "Dirección:", txtDireccion);
        addFormRow(centerPanel, gbc, 2, "Teléfono:", txtTelefono);
        addFormRow(centerPanel, gbc, 3, "Mensaje Final (Ticket):", txtMensajeTicket);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        btnPanel.setBackground(BG_DARK);

        JButton btnGuardar = new JButton("GUARDAR CAMBIOS");
        styleBtn(btnGuardar);
        btnGuardar.setPreferredSize(new Dimension(200, 45));
        btnGuardar.addActionListener(e -> guardarConfig());

        JButton btnBackup = new JButton("REALIZAR RESPALDO");
        styleBtn(btnBackup);
        btnBackup.setBackground(new Color(0, 150, 136)); // Teal color for backup
        btnBackup.setPreferredSize(new Dimension(200, 45));
        btnBackup.addActionListener(e -> backupDatabase());

        btnPanel.add(btnGuardar);
        btnPanel.add(btnBackup);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.add(centerPanel, BorderLayout.CENTER);
        wrapper.add(btnPanel, BorderLayout.SOUTH);

        add(wrapper, BorderLayout.CENTER);
        cargarConfig();
    }

    private void addFormRow(JPanel p, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(ACCENT_ORANGE);
        p.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        p.add(field, gbc);
    }

    private JTextField createStyledField() {
        JTextField tf = new JTextField(20);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(new Color(40, 40, 40));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return tf;
    }

    private void styleBtn(JButton b) {
        b.setBackground(ACCENT_ORANGE);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void guardarConfig() {
        try {
            Properties prop = new Properties();
            prop.setProperty("empresa", txtNombreEmpresa.getText());
            prop.setProperty("direccion", txtDireccion.getText());
            prop.setProperty("telefono", txtTelefono.getText());
            prop.setProperty("mensaje", txtMensajeTicket.getText());

            prop.store(new FileOutputStream("config.properties"), "Configuracion POS");
            JOptionPane.showMessageDialog(this, "Datos guardados correctamente.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage());
        }
    }

    private void cargarConfig() {
        try {
            Properties prop = new Properties();
            if (new File("config.properties").exists()) {
                prop.load(new java.io.FileInputStream("config.properties"));
                txtNombreEmpresa.setText(prop.getProperty("empresa"));
                txtDireccion.setText(prop.getProperty("direccion"));
                txtTelefono.setText(prop.getProperty("telefono"));
                txtMensajeTicket.setText(prop.getProperty("mensaje"));
            }
        } catch (Exception e) {
        }
    }

    private void backupDatabase() {
        try {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("respaldo_" + System.currentTimeMillis() + ".sql"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = fc.getSelectedFile().getAbsolutePath();
                // Simple Backup Command (Requires mysqldump in PATH)
                // Using ProcessBuilder for better arg handling
                ProcessBuilder pb = new ProcessBuilder("mysqldump", "-u", "root", "pos_taqueria", "-r", path);
                pb.redirectErrorStream(true);
                Process p = pb.start();
                int exitCode = p.waitFor();

                if (exitCode == 0) {
                    JOptionPane.showMessageDialog(this, "Respaldo creado: " + path);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Error al crear respaldo. Verifica que 'mysqldump' esté instalado y en el PATH.\nVer consola para más detalles.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}
