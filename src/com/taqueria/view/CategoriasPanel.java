package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class CategoriasPanel extends JPanel {
    private JTable tabla;
    private DefaultTableModel model;

    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color TABLE_HEADER_BG = ACCENT_ORANGE;
    private final Color TABLE_BG = Color.WHITE;
    private final Color TABLE_FG = Color.BLACK;

    public CategoriasPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("GESTIÓN DE CATEGORÍAS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(ACCENT_ORANGE);
        add(lblTitulo, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[] { "ID", "Nombre" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabla = new JTable(model);
        styleTable(tabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel();
        pnlBtns.setBackground(BG_MAIN);

        JButton btnAdd = new JButton("Nueva");
        JButton btnEdit = new JButton("Editar");
        JButton btnDel = new JButton("Eliminar");

        styleBtn(btnAdd);
        styleBtn(btnEdit);
        styleBtn(btnDel);

        btnAdd.addActionListener(e -> nuevaCat());
        btnEdit.addActionListener(e -> editarCat());
        btnDel.addActionListener(e -> eliminarCat());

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
                ResultSet rs = stmt.executeQuery("SELECT id_categoria, nombre FROM categorias")) {
            while (rs.next()) {
                model.addRow(new Object[] { rs.getInt("id_categoria"), rs.getString("nombre") });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void nuevaCat() {
        String nom = JOptionPane.showInputDialog(this, "Nombre Categoría:");
        if (nom != null && !nom.isEmpty()) {
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement pstmt = conn.prepareStatement("INSERT INTO categorias (nombre) VALUES (?)")) {
                pstmt.setString(1, nom);
                pstmt.executeUpdate();
                cargar();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void editarCat() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            int id = (int) model.getValueAt(row, 0);
            String oldNom = (String) model.getValueAt(row, 1);
            String newNom = JOptionPane.showInputDialog(this, "Nuevo Nombre:", oldNom);
            if (newNom != null && !newNom.isEmpty()) {
                try (Connection conn = DatabaseConnection.getConnection();
                        PreparedStatement pstmt = conn
                                .prepareStatement("UPDATE categorias SET nombre = ? WHERE id_categoria = ?")) {
                    pstmt.setString(1, newNom);
                    pstmt.setInt(2, id);
                    pstmt.executeUpdate();
                    cargar();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona una categoría.");
        }
    }

    private void eliminarCat() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseConnection.getConnection();
                        PreparedStatement pstmt = conn
                                .prepareStatement("DELETE FROM categorias WHERE id_categoria = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                    cargar();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "No se puede eliminar (Tiene productos).");
                }
            }
        }
    }
}
