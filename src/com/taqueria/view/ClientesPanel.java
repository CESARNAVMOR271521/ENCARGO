package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class ClientesPanel extends JPanel {
    private JTable tabla;
    private DefaultTableModel model;

    // Bottom Form
    private JTextField txtNombre, txtTelefono;
    private JLabel lblId;

    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color TABLE_HEADER_BG = ACCENT_ORANGE;
    private final Color TABLE_BG = Color.WHITE;
    private final Color TABLE_FG = Color.BLACK;

    public ClientesPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // HEADER
        JLabel lblTitulo = new JLabel("GESTIÓN DE CLIENTES");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(ACCENT_ORANGE);
        add(lblTitulo, BorderLayout.NORTH);

        // TABLE
        model = new DefaultTableModel(new String[] { "ID", "Nombre", "Teléfono" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabla = new JTable(model);
        styleTable(tabla);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                cargarFormulario();
        });

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // FORM
        JPanel pnlForm = new JPanel(new BorderLayout());
        pnlForm.setBackground(BG_MAIN);
        pnlForm.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(ACCENT_ORANGE),
                "Datos del Cliente", 0, 0, new Font("Segoe UI", Font.BOLD, 14), ACCENT_ORANGE));

        JPanel pnlInputs = new JPanel(new GridLayout(1, 6, 10, 10));
        pnlInputs.setBackground(BG_MAIN);
        pnlInputs.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblId = new JLabel("-");
        lblId.setForeground(Color.GRAY);
        txtNombre = new JTextField();
        txtTelefono = new JTextField();

        addInput(pnlInputs, "ID:", lblId);
        addInput(pnlInputs, "Nombre:", txtNombre);
        addInput(pnlInputs, "Teléfono:", txtTelefono);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBtns.setBackground(BG_MAIN);

        JButton btnSave = new JButton("Guardar / Actualizar");
        JButton btnDel = new JButton("Eliminar");
        JButton btnClear = new JButton("Limpiar");

        styleBtn(btnSave);
        styleBtn(btnDel);
        styleBtn(btnClear);

        btnSave.setIcon(loadIcon("Agregar.png"));
        btnDel.setIcon(loadIcon("eliminar.png"));
        btnClear.setIcon(loadIcon("limpiar.png"));

        btnSave.addActionListener(e -> guardar());
        btnDel.addActionListener(e -> eliminar());
        btnClear.addActionListener(e -> limpiar());

        pnlBtns.add(btnClear);
        pnlBtns.add(btnDel);
        pnlBtns.add(btnSave);

        pnlForm.add(pnlInputs, BorderLayout.CENTER);
        pnlForm.add(pnlBtns, BorderLayout.SOUTH);
        pnlForm.setPreferredSize(new Dimension(0, 120));
        add(pnlForm, BorderLayout.SOUTH);

        cargar();
    }

    private void addInput(JPanel p, String l, JComponent c) {
        JLabel fl = new JLabel(l);
        fl.setForeground(Color.WHITE);
        p.add(fl);
        p.add(c);
    }

    private void styleTable(JTable t) {
        t.setBackground(TABLE_BG);
        t.setForeground(TABLE_FG);
        t.setSelectionBackground(new Color(255, 200, 100));
        t.setSelectionForeground(Color.BLACK);
        t.setRowHeight(30);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTableHeader h = t.getTableHeader();
        h.setBackground(TABLE_HEADER_BG);
        h.setForeground(Color.WHITE);
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private void styleBtn(JButton b) {
        b.setBackground(ACCENT_ORANGE);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
    }

    private void cargar() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT id_cliente, nombre, telefono FROM clientes")) {
            while (rs.next()) {
                model.addRow(
                        new Object[] { rs.getInt("id_cliente"), rs.getString("nombre"), rs.getString("telefono") });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarFormulario() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            lblId.setText(String.valueOf(model.getValueAt(row, 0)));
            txtNombre.setText((String) model.getValueAt(row, 1));
            txtTelefono.setText((String) model.getValueAt(row, 2));
        }
    }

    private void cleaning() {
        limpiar();
    }

    private void limpiar() {
        tabla.clearSelection();
        lblId.setText("-");
        txtNombre.setText("");
        txtTelefono.setText("");
    }

    private void guardar() {
        String idStr = lblId.getText();
        boolean isUpdate = !idStr.equals("-");

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt;
            if (isUpdate) {
                pstmt = conn.prepareStatement("UPDATE clientes SET nombre=?, telefono=? WHERE id_cliente=?");
                pstmt.setString(1, txtNombre.getText());
                pstmt.setString(2, txtTelefono.getText());
                pstmt.setInt(3, Integer.parseInt(idStr));
            } else {
                pstmt = conn.prepareStatement("INSERT INTO clientes (nombre, telefono) VALUES (?, ?)");
                pstmt.setString(1, txtNombre.getText());
                pstmt.setString(2, txtTelefono.getText());
            }
            pstmt.executeUpdate();
            cargar();
            limpiar();
            JOptionPane.showMessageDialog(this, "Guardado correctamente.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void eliminar() {
        String idStr = lblId.getText();
        if (!idStr.equals("-")) {
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseConnection.getConnection();
                        PreparedStatement pstmt = conn.prepareStatement("DELETE FROM clientes WHERE id_cliente = ?")) {
                    pstmt.setInt(1, Integer.parseInt(idStr));
                    pstmt.executeUpdate();
                    cargar();
                    limpiar();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "No se puede eliminar (Usado en ventas).");
                }
            }
        }
    }

    private Icon loadIcon(String name) {
        try {
            java.net.URL url = getClass().getResource("/img/" + name);
            if (url == null)
                url = new java.io.File("src/img/" + name).toURI().toURL();
            if (url != null) {
                return new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
            }
        } catch (Exception e) {
        }
        return null;
    }
}
