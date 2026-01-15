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

    // Bottom Form
    private JTextField txtUsuario, txtRol;
    private JLabel lblId, lblActivo;

    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color TABLE_HEADER_BG = ACCENT_ORANGE;
    private final Color TABLE_BG = Color.WHITE;
    private final Color TABLE_FG = Color.BLACK;

    public EmpleadoPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // HEADER
        JLabel lblTitulo = new JLabel("GESTIÓN DE EMPLEADOS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(ACCENT_ORANGE);
        add(lblTitulo, BorderLayout.NORTH);

        // TABLE
        model = new DefaultTableModel(new String[] { "ID", "Usuario", "Rol", "Activo" }, 0) {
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
                "Datos de Empleado", 0, 0, new Font("Segoe UI", Font.BOLD, 14), ACCENT_ORANGE));

        JPanel pnlInputs = new JPanel(new GridLayout(1, 8, 10, 10));
        pnlInputs.setBackground(BG_MAIN);
        pnlInputs.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblId = new JLabel("-");
        lblId.setForeground(Color.GRAY);
        txtUsuario = new JTextField();
        txtRol = new JTextField();
        lblActivo = new JLabel("-");
        lblActivo.setForeground(Color.WHITE);

        addInput(pnlInputs, "ID:", lblId);
        addInput(pnlInputs, "Usuario:", txtUsuario);
        addInput(pnlInputs, "Rol:", txtRol);
        addInput(pnlInputs, "Estado:", lblActivo);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBtns.setBackground(BG_MAIN);

        JButton btnSave = new JButton("Guardar / Actualizar");
        JButton btnToggle = new JButton("Activar/Desactivar");
        JButton btnClear = new JButton("Limpiar");

        styleBtn(btnSave);
        styleBtn(btnToggle);
        styleBtn(btnClear);

        btnSave.setIcon(loadIcon("Agregar.png"));
        btnClear.setIcon(loadIcon("limpiar.png"));

        btnSave.addActionListener(e -> guardar());
        btnToggle.addActionListener(e -> toggleActivo());
        btnClear.addActionListener(e -> limpiar());

        pnlBtns.add(btnClear);
        pnlBtns.add(btnToggle);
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
        String sql = "SELECT u.id_usuario, u.usuario, r.nombre as rol, u.activo " +
                "FROM usuarios u LEFT JOIN roles r ON u.id_rol = r.id_rol";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("id_usuario"), rs.getString("usuario"), rs.getString("rol"),
                        rs.getBoolean("activo") ? "Sí" : "No"
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarFormulario() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            lblId.setText(String.valueOf(model.getValueAt(row, 0)));
            txtUsuario.setText((String) model.getValueAt(row, 1));
            txtRol.setText((String) model.getValueAt(row, 2));
            lblActivo.setText((String) model.getValueAt(row, 3));
        }
    }

    private void limpiar() {
        tabla.clearSelection();
        lblId.setText("-");
        txtUsuario.setText("");
        txtRol.setText("");
        lblActivo.setText("-");
    }

    private void guardar() {
        String idStr = lblId.getText();
        String rolName = txtRol.getText().trim();
        String userName = txtUsuario.getText().trim();

        if (rolName.isEmpty() || userName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Campos vacíos.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get/Create Role first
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

            if (!idStr.equals("-")) {
                PreparedStatement pstmt = conn
                        .prepareStatement("UPDATE usuarios SET usuario=?, nombre=?, id_rol=? WHERE id_usuario=?");
                pstmt.setString(1, userName);
                pstmt.setString(2, userName); // Name = User
                pstmt.setInt(3, idRol);
                pstmt.setInt(4, Integer.parseInt(idStr));
                pstmt.executeUpdate();
            } else {
                PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO usuarios (nombre, usuario, password, id_rol, activo) VALUES (?, ?, ?, ?, 1)");
                pstmt.setString(1, userName);
                pstmt.setString(2, userName);
                pstmt.setString(3, "1234");
                pstmt.setInt(4, idRol);
                pstmt.executeUpdate();
            }
            cargar();
            limpiar();
            JOptionPane.showMessageDialog(this, "Guardado correctamente.");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void toggleActivo() {
        String idStr = lblId.getText();
        if (!idStr.equals("-")) {
            boolean estado = lblActivo.getText().equals("Sí");
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement pstmt = conn
                            .prepareStatement("UPDATE usuarios SET activo = ? WHERE id_usuario = ?")) {
                pstmt.setInt(1, estado ? 0 : 1);
                pstmt.setInt(2, Integer.parseInt(idStr));
                pstmt.executeUpdate();
                cargar();
                limpiar();
            } catch (Exception e) {
                e.printStackTrace();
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
