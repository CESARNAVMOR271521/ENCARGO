package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.math.BigDecimal;
import java.sql.*;
import javax.imageio.ImageIO;

public class ProductosPanel extends JPanel {
    private JTable tabla;
    private DefaultTableModel model;
    private File imagenSeleccionada;
    private JLabel lblRutaImagen;

    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color TABLE_HEADER_BG = ACCENT_ORANGE;
    private final Color TABLE_BG = Color.WHITE;
    private final Color TABLE_FG = Color.BLACK;

    public ProductosPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("GESTIÓN DE PRODUCTOS");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(ACCENT_ORANGE);
        add(lblTitulo, BorderLayout.NORTH);

        String[] cols = { "ID", "Nombre", "Precio", "Stock", "ID Cat", "Imagen" };
        model = new DefaultTableModel(cols, 0) {
            public Class<?> getColumnClass(int column) {
                if (column == 5)
                    return ImageIcon.class;
                return Object.class;
            }

            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tabla = new JTable(model);
        styleTable(tabla);
        tabla.setRowHeight(60);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel(new FlowLayout());
        pnlBtns.setBackground(BG_MAIN);

        JButton btnAdd = new JButton("Nuevo");
        JButton btnDel = new JButton("Eliminar");
        JButton btnRef = new JButton("Actualizar");

        styleBtn(btnAdd);
        styleBtn(btnDel);
        styleBtn(btnRef);

        btnAdd.addActionListener(e -> nuevoProducto());
        btnDel.addActionListener(e -> eliminarProducto());
        btnRef.addActionListener(e -> cargarDatos());

        pnlBtns.add(btnAdd);
        pnlBtns.add(btnDel);
        pnlBtns.add(btnRef);
        add(pnlBtns, BorderLayout.SOUTH);

        cargarDatos();
    }

    private void styleTable(JTable t) {
        t.setBackground(TABLE_BG);
        t.setForeground(TABLE_FG);
        t.setSelectionBackground(new Color(255, 200, 100));
        t.setSelectionForeground(Color.BLACK);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JTableHeader h = t.getTableHeader();
        h.setBackground(TABLE_HEADER_BG);
        h.setForeground(Color.WHITE);
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private void styleBtn(JButton b) {
        b.setBackground(ACCENT_ORANGE);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
    }

    private void cargarDatos() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT id_producto, nombre, precio, stock, id_categoria, imagen FROM productos WHERE activo = 1")) {
            while (rs.next()) {
                ImageIcon icon = null;
                byte[] imgBytes = rs.getBytes("imagen");
                if (imgBytes != null && imgBytes.length > 0) {
                    ImageIcon temp = new ImageIcon(imgBytes);
                    Image img = temp.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                    icon = new ImageIcon(img);
                }

                model.addRow(new Object[] {
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getBigDecimal("precio"),
                        rs.getInt("stock"),
                        rs.getInt("id_categoria"),
                        icon
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void nuevoProducto() {
        JTextField txtNom = new JTextField();
        JTextField txtPrec = new JTextField();
        JTextField txtStock = new JTextField();
        JTextField txtCat = new JTextField();
        JButton btnImg = new JButton("Seleccionar Imagen");
        lblRutaImagen = new JLabel("Ninguna");

        btnImg.addActionListener(e -> seleccionarImagen());

        Object[] message = {
                "Nombre:", txtNom,
                "Precio:", txtPrec,
                "Stock:", txtStock,
                "ID Categoría:", txtCat,
                "Imagen:", btnImg, lblRutaImagen
        };

        if (JOptionPane.showConfirmDialog(this, message, "Nuevo Producto",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement pstmt = conn.prepareStatement(
                            "INSERT INTO productos (nombre, precio, stock, id_categoria, imagen, activo) VALUES (?, ?, ?, ?, ?, 1)")) {

                pstmt.setString(1, txtNom.getText());
                pstmt.setBigDecimal(2, new BigDecimal(txtPrec.getText().isEmpty() ? "0" : txtPrec.getText()));
                pstmt.setInt(3, Integer.parseInt(txtStock.getText().isEmpty() ? "0" : txtStock.getText()));
                pstmt.setInt(4, Integer.parseInt(txtCat.getText().isEmpty() ? "1" : txtCat.getText()));

                if (imagenSeleccionada != null) {
                    // RESIZE IMAGE BEFORE SAVING
                    try {
                        BufferedImage original = ImageIO.read(imagenSeleccionada);
                        // Resize to max 500px width/height while keeping aspect ratio
                        int w = original.getWidth();
                        int h = original.getHeight();
                        int max = 500;
                        if (w > max || h > max) {
                            if (w > h) {
                                h = (max * h) / w;
                                w = max;
                            } else {
                                w = (max * w) / h;
                                h = max;
                            }
                        }
                        Image scaled = original.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                        BufferedImage bufferedScaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                        Graphics2D g2 = bufferedScaled.createGraphics();
                        g2.drawImage(scaled, 0, 0, null);
                        g2.dispose();

                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        ImageIO.write(bufferedScaled, "jpg", baos);
                        byte[] imageBytes = baos.toByteArray();

                        pstmt.setBinaryStream(5, new ByteArrayInputStream(imageBytes), imageBytes.length);

                    } catch (Exception eRes) {
                        // Fallback
                        pstmt.setNull(5, Types.BLOB);
                    }
                } else {
                    pstmt.setNull(5, Types.BLOB);
                }

                pstmt.executeUpdate();
                cargarDatos();
                imagenSeleccionada = null;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void seleccionarImagen() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "png", "jpeg"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            imagenSeleccionada = fc.getSelectedFile();
            lblRutaImagen.setText(imagenSeleccionada.getName());
        }
    }

    private void eliminarProducto() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseConnection.getConnection();
                        PreparedStatement pstmt = conn
                                .prepareStatement("UPDATE productos SET activo = 0 WHERE id_producto = ?")) {
                    pstmt.setInt(1, id);
                    pstmt.executeUpdate();
                    cargarDatos();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
