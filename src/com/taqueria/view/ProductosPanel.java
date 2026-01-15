package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.math.BigDecimal;
import java.sql.*;
import javax.imageio.ImageIO;

public class ProductosPanel extends JPanel {

    // UI Elements
    private JTable tabla;
    private DefaultTableModel model;

    // Form Elements (Bottom Panel)
    private JTextField txtNombre, txtPrecio, txtStock, txtCategoria;
    private JLabel lblRutaImagen, lblId;
    private File imagenSeleccionada;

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

        // TABLE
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

        // SELECTION LISTENER -> Populate Form
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                cargarFormulario();
        });

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // FORM (BOTTOM PANEL)
        JPanel pnlForm = new JPanel(new BorderLayout());
        pnlForm.setBackground(BG_MAIN);
        pnlForm.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(ACCENT_ORANGE),
                "Datos del Producto", 0, 0, new Font("Segoe UI", Font.BOLD, 14), ACCENT_ORANGE));

        JPanel pnlInputs = new JPanel(new GridLayout(2, 6, 10, 10));
        pnlInputs.setBackground(BG_MAIN);
        pnlInputs.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtNombre = new JTextField();
        txtPrecio = new JTextField();
        txtStock = new JTextField();
        txtCategoria = new JTextField();
        lblId = new JLabel("-");
        lblId.setForeground(Color.GRAY);
        lblRutaImagen = new JLabel("Sin imagen");
        lblRutaImagen.setForeground(Color.WHITE);

        // Labels
        addInput(pnlInputs, "ID:", lblId);
        addInput(pnlInputs, "Nombre:", txtNombre);
        addInput(pnlInputs, "Precio:", txtPrecio);
        addInput(pnlInputs, "Stock:", txtStock);
        addInput(pnlInputs, "ID Cat:", txtCategoria);

        JButton btnImg = new JButton("Subir Img");
        styleBtn(btnImg);
        btnImg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnImg.setIcon(loadIcon("Cargar.png"));
        btnImg.addActionListener(e -> seleccionarImagen());

        JPanel pnlImg = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlImg.setBackground(BG_MAIN);
        pnlImg.add(btnImg);
        pnlImg.add(lblRutaImagen);

        pnlInputs.add(new JLabel("Imagen:") {
            {
                setForeground(Color.WHITE);
            }
        });
        pnlInputs.add(pnlImg);

        // Buttons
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

        JButton btnResetTacos = new JButton("Restock Tacos");
        styleBtn(btnResetTacos);
        btnResetTacos.setBackground(new Color(0, 100, 200));
        btnResetTacos.addActionListener(e -> resetStockTacos());
        pnlBtns.add(btnResetTacos);

        pnlForm.add(pnlInputs, BorderLayout.CENTER);
        pnlForm.add(pnlBtns, BorderLayout.SOUTH);
        pnlForm.setPreferredSize(new Dimension(0, 180));

        add(pnlForm, BorderLayout.SOUTH);

        cargarDatos();
    }

    private void resetStockTacos() {
        if (JOptionPane.showConfirmDialog(this, "¿Restablecer stock de todos los Tacos a 50?", "Confirmar Restock",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement pstmt = conn
                            .prepareStatement("UPDATE productos SET stock = 50 WHERE nombre LIKE '%Taco%'")) {
                int afectados = pstmt.executeUpdate();
                cargarDatos();
                JOptionPane.showMessageDialog(this, "Stock restablecido (" + afectados + " productos actualizados).");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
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

    private void cargarFormulario() {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            lblId.setText(String.valueOf(model.getValueAt(row, 0)));
            txtNombre.setText((String) model.getValueAt(row, 1));
            txtPrecio.setText(String.valueOf(model.getValueAt(row, 2)));
            txtStock.setText(String.valueOf(model.getValueAt(row, 3)));
            txtCategoria.setText(String.valueOf(model.getValueAt(row, 4)));
            lblRutaImagen.setText("Imagen Cargada");
            imagenSeleccionada = null; // Don't replace unless user selects new
        }
    }

    private void limpiar() {
        tabla.clearSelection();
        lblId.setText("-");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtCategoria.setText("");
        lblRutaImagen.setText("Sin imagen");
        imagenSeleccionada = null;
    }

    private void guardar() {
        String idStr = lblId.getText();
        boolean isUpdate = !idStr.equals("-");

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt;
            if (isUpdate) {
                String sql = "UPDATE productos SET nombre=?, precio=?, stock=?, id_categoria=? "
                        + (imagenSeleccionada != null ? ", imagen=? " : "") + " WHERE id_producto=?";
                pstmt = conn.prepareStatement(sql);
            } else {
                pstmt = conn.prepareStatement(
                        "INSERT INTO productos (nombre, precio, stock, id_categoria, imagen, activo) VALUES (?, ?, ?, ?, ?, 1)");
            }

            pstmt.setString(1, txtNombre.getText());
            pstmt.setBigDecimal(2, new BigDecimal(txtPrecio.getText().isEmpty() ? "0" : txtPrecio.getText()));
            pstmt.setInt(3, Integer.parseInt(txtStock.getText().isEmpty() ? "0" : txtStock.getText()));
            pstmt.setInt(4, Integer.parseInt(txtCategoria.getText().isEmpty() ? "1" : txtCategoria.getText()));

            int pIndex = 5;
            if (isUpdate) {
                if (imagenSeleccionada != null) {
                    setBlob(pstmt, 5);
                    pstmt.setInt(6, Integer.parseInt(idStr));
                } else {
                    pstmt.setInt(5, Integer.parseInt(idStr));
                }
            } else {
                if (imagenSeleccionada != null)
                    setBlob(pstmt, 5);
                else
                    pstmt.setNull(5, Types.BLOB);
            }

            pstmt.executeUpdate();
            cargarDatos();
            limpiar();
            JOptionPane.showMessageDialog(this, "Guardado correctamente.");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void setBlob(PreparedStatement pstmt, int index) throws Exception {
        BufferedImage original = ImageIO.read(imagenSeleccionada);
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
        pstmt.setBinaryStream(index, new ByteArrayInputStream(imageBytes), imageBytes.length);
    }

    private void seleccionImagen() {
        seleccionarImagen();
    } // wrapper

    private void seleccionarImagen() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "png", "jpeg"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            imagenSeleccionada = fc.getSelectedFile();
            lblRutaImagen.setText(imagenSeleccionada.getName());
        }
    }

    private void eliminar() {
        String idStr = lblId.getText();
        if (!idStr.equals("-")) {
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseConnection.getConnection();
                        PreparedStatement pstmt = conn
                                .prepareStatement("UPDATE productos SET activo = 0 WHERE id_producto = ?")) {
                    pstmt.setInt(1, Integer.parseInt(idStr));
                    pstmt.executeUpdate();
                    cargarDatos();
                    limpiar();
                } catch (Exception e) {
                    e.printStackTrace();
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
