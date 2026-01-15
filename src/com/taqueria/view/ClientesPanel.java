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

    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color TABLE_HEADER_BG = ACCENT_ORANGE;
    private final Color TABLE_BG = Color.WHITE;
    private final Color TABLE_FG = Color.BLACK;

    public ClientesPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("GESTIÓN DE CLIENTES");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(ACCENT_ORANGE);
        add(lblTitulo, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[] { "ID", "Nombre", "Teléfono" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabla = new JTable(model);
        styleTable(tabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel();
        pnlBtns.setBackground(BG_MAIN);

        JButton btnAdd = new JButton("Nuevo");
        JButton btnEdit = new JButton("Editar");
        JButton btnDel = new JButton("Eliminar");

        styleBtn(btnAdd);
        styleBtn(btnEdit);
        styleBtn(btnDel);

        btnAdd.addActionListener(e -> nuevo());
        btnEdit.addActionListener(e -> editar());
        btnDel.addActionListener(e -> eliminar());

        pnlBtns.add(btnAdd);
        pnlBtns.add(btnEdit);
        pnlBtns.add(btnDel);
        add(pnlBtns, BorderLayout.SOUTH);
        cargar();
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
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

    private void nuevo() {
        JTextField txtNom = new JTextField();
        JTextField txtTel = new JTextField();
        Object[] msg = { "Nombre:", txtNom, "Teléfono:", txtTel };

        if (JOptionPane.showConfirmDialog(this, msg, "Nuevo Cliente",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement pstmt = conn
                            .prepareStatement("INSERT INTO clientes (nombre, telefono) VALUES (?, ?)")) {
                pstmt.setString(1, txtNom.getText());
                pstmt.setString(2, txtTel.getText());
                pstmt.executeUpdate();
                cargar();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void editar() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            int id = (int) model.getValueAt(row, 0);
            String oldNom = (String) model.getValueAt(row, 1);
            String oldTel = (String) model.getValueAt(row, 2);

            JTextField txtNom = new JTextField(oldNom);
            JTextField txtTel = new JTextField(oldTel);
            Object[] msg = { "Nombre:", txtNom, "Teléfono:", txtTel };

            if (JOptionPane.showConfirmDialog(this, msg, "Editar Cliente",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try (Connection conn = DatabaseConnection.getConnection();
                        PreparedStatement pstmt = conn.prepareStatement(
                                "UPDATE clientes SET nombre = ?, telefono = ? WHERE id_cliente = ?")) {
                    pstmt.setString(1, txtNom.getText());
                    pstmt.setString(2, txtTel.getText());
                    pstmt.setInt(3, id);
                    pstmt.executeUpdate();
                    cargar();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente.");
        }
    }

    private void eliminar() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseConnection.getConnection();
                        PreparedStatement pstmt = conn.prepareStatement("DELETE FROM clientes WHERE id_cliente = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                    cargar();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "No se puede eliminar (Usado en ventas).");
                }
            }
        }
    }
}
