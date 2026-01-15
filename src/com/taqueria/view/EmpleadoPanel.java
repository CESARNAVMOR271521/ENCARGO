package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class EmpleadoPanel extends JPanel {
    private JTable tabla;
    private DefaultTableModel model;

    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color TABLE_HEADER_BG = ACCENT_ORANGE;
    private final Color TABLE_BG = Color.WHITE;
    private final Color TABLE_FG = Color.BLACK;

    public EmpleadoPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("GESTIÓN DE EMPLEADOS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(ACCENT_ORANGE);
        add(lblTitulo, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[] { "ID", "Usuario", "Rol", "Activo" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabla = new JTable(model);
        styleTable(tabla);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel();
        pnlBtns.setBackground(BG_MAIN);
        JButton btnAdd = new JButton("Nuevo Empleado");
        JButton btnToggle = new JButton("Activar/Desactivar");

        styleBtn(btnAdd);
        styleBtn(btnToggle);

        btnAdd.addActionListener(e -> nuevo());
        btnToggle.addActionListener(e -> toggleActivo());

        pnlBtns.add(btnAdd);
        pnlBtns.add(btnToggle);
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
        String sql = "SELECT u.id_usuario, u.usuario, r.nombre as rol, u.activo " +
                "FROM usuarios u LEFT JOIN roles r ON u.id_rol = r.id_rol";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getString("rol"),
                        rs.getBoolean("activo") ? "Sí" : "No"
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void nuevo() {
        JTextField txtUser = new JTextField();
        JTextField txtRol = new JTextField(); // Changed to Text Field

        Object[] msg = {
                "Usuario:", txtUser,
                "Rol (ej. Mesero, Taquero):", txtRol
        };

        if (JOptionPane.showConfirmDialog(this, msg, "Nuevo Empleado",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String rolName = txtRol.getText().trim();
            String userName = txtUser.getText().trim();

            if (rolName.isEmpty() || userName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Campos vacíos.");
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                // 1. Get or Create ID ROL
                int idRol = -1;
                PreparedStatement psCheck = conn.prepareStatement("SELECT id_rol FROM roles WHERE nombre = ?");
                psCheck.setString(1, rolName);
                ResultSet rs = psCheck.executeQuery();
                if (rs.next()) {
                    idRol = rs.getInt(1);
                } else {
                    PreparedStatement psInsRol = conn.prepareStatement("INSERT INTO roles (nombre) VALUES (?)",
                            Statement.RETURN_GENERATED_KEYS);
                    psInsRol.setString(1, rolName);
                    psInsRol.executeUpdate();
                    ResultSet rsKey = psInsRol.getGeneratedKeys();
                    if (rsKey.next())
                        idRol = rsKey.getInt(1);
                }

                // 2. Insert User
                PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO usuarios (nombre, usuario, password, id_rol, activo) VALUES (?, ?, ?, ?, 1)");
                pstmt.setString(1, userName); // Name = User
                pstmt.setString(2, userName); // User = User
                pstmt.setString(3, "1234");
                pstmt.setInt(4, idRol);
                pstmt.executeUpdate();
                cargar();

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void toggleActivo() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            int id = (int) model.getValueAt(row, 0);
            String current = (String) model.getValueAt(row, 3);
            boolean estado = current.equals("Sí");
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement pstmt = conn
                            .prepareStatement("UPDATE usuarios SET activo = ? WHERE id_usuario = ?")) {
                pstmt.setInt(1, estado ? 0 : 1);
                pstmt.setInt(2, id);
                pstmt.executeUpdate();
                cargar();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
