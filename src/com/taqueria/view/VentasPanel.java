package com.taqueria.view;

import com.taqueria.db.DatabaseConnection;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.text.DecimalFormat;

public class VentasPanel extends JPanel {

    private JTable tableProductos, tableVenta;
    private DefaultTableModel modelProductos, modelVenta;
    private JLabel lblTotal;
    private JTextField txtCantidad, txtBusqueda;
    private JComboBox<ItemCombo> cmbCliente, cmbUsuario, cmbMetodo;
    private DecimalFormat formato = new DecimalFormat("#.##");

    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color TABLE_BG = Color.WHITE;
    private final Color TABLE_FG = Color.BLACK;

    public VentasPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("PUNTO DE VENTA");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(ACCENT_ORANGE);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        add(titulo, BorderLayout.NORTH);

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPrincipal.setDividerLocation(600);
        splitPrincipal.setBackground(BG_MAIN);
        splitPrincipal.setDividerSize(5);

        // LEFT
        JPanel panelProductos = new JPanel(new BorderLayout());
        panelProductos.setBackground(BG_MAIN);

        JPanel pnlBusqueda = new JPanel(new BorderLayout());
        pnlBusqueda.setBackground(BG_MAIN);
        pnlBusqueda.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        txtBusqueda = new JTextField();
        txtBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBusqueda.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filtrarProductos(txtBusqueda.getText());
            }
        });

        JButton btnRefresh = new JButton("↻");
        btnRefresh.setBackground(ACCENT_ORANGE);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setToolTipText("Actualizar Lista");
        btnRefresh.addActionListener(e -> {
            filtrarProductos("");
            cargarCombos();
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_MAIN);
        JLabel lblLupa = new JLabel(" Buscar: ");
        lblLupa.setForeground(Color.WHITE);
        lblLupa.setFont(new Font("Segoe UI", Font.BOLD, 14));
        topBar.add(lblLupa, BorderLayout.WEST);
        topBar.add(txtBusqueda, BorderLayout.CENTER);
        topBar.add(btnRefresh, BorderLayout.EAST);

        pnlBusqueda.add(topBar, BorderLayout.CENTER);
        panelProductos.add(pnlBusqueda, BorderLayout.NORTH);

        modelProductos = new DefaultTableModel(new String[] { "ID", "Nombre", "Precio", "Stock", "Categoria" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableProductos = new JTable(modelProductos);
        styleTable(tableProductos);
        panelProductos.add(new JScrollPane(tableProductos), BorderLayout.CENTER);

        JPanel pnlCtrl = new JPanel();
        pnlCtrl.setBackground(BG_MAIN);
        txtCantidad = new JTextField("1", 5);
        JButton btnAdd = new JButton("AGREGAR AL CARRITO");
        styleBtn(btnAdd);
        btnAdd.addActionListener(e -> agregar());

        pnlCtrl.add(new JLabel("Cantidad:") {
            {
                setForeground(Color.WHITE);
            }
        });
        pnlCtrl.add(txtCantidad);
        pnlCtrl.add(btnAdd);
        panelProductos.add(pnlCtrl, BorderLayout.SOUTH);

        // RIGHT
        JPanel panelVenta = new JPanel(new BorderLayout());
        panelVenta.setBackground(BG_MAIN);
        panelVenta.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(ACCENT_ORANGE),
                "Ticket de Venta", 0, 0, new Font("Segoe UI", Font.BOLD, 14), ACCENT_ORANGE));

        JPanel pnlDatosVenta = new JPanel(new GridLayout(3, 2, 5, 5));
        pnlDatosVenta.setBackground(BG_MAIN);
        pnlDatosVenta.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        cmbCliente = new JComboBox<>();
        cmbUsuario = new JComboBox<>();
        cmbMetodo = new JComboBox<>();

        pnlDatosVenta.add(new JLabel("Cliente:") {
            {
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
            }
        });
        pnlDatosVenta.add(cmbCliente);
        pnlDatosVenta.add(new JLabel("Atiende:") {
            {
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
            }
        });
        pnlDatosVenta.add(cmbUsuario);
        pnlDatosVenta.add(new JLabel("Método Pago:") {
            {
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
            }
        });
        pnlDatosVenta.add(cmbMetodo);

        panelVenta.add(pnlDatosVenta, BorderLayout.NORTH);

        modelVenta = new DefaultTableModel(new String[] { "ID", "Prod", "Cant", "$ Unit", "Subtotal" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableVenta = new JTable(modelVenta);
        styleTable(tableVenta);
        panelVenta.add(new JScrollPane(tableVenta), BorderLayout.CENTER);

        JPanel pnlInf = new JPanel(new BorderLayout());
        pnlInf.setBackground(BG_MAIN);
        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setForeground(ACCENT_ORANGE);
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton btnPay = new JButton("COBRAR E IMPRIMIR");
        styleBtn(btnPay);
        btnPay.setBackground(new Color(0, 150, 0));
        btnPay.setPreferredSize(new Dimension(100, 50));
        btnPay.addActionListener(e -> cobrar());

        pnlInf.add(lblTotal, BorderLayout.NORTH);
        pnlInf.add(btnPay, BorderLayout.SOUTH);
        panelVenta.add(pnlInf, BorderLayout.SOUTH);

        splitPrincipal.setLeftComponent(panelProductos);
        splitPrincipal.setRightComponent(panelVenta);
        add(splitPrincipal, BorderLayout.CENTER);

        refresh();
    }

    private void styleTable(JTable t) {
        t.setBackground(TABLE_BG);
        t.setForeground(TABLE_FG);
        t.setSelectionBackground(new Color(255, 200, 100));
        t.setSelectionForeground(Color.BLACK);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        t.setRowHeight(25);
        JTableHeader h = t.getTableHeader();
        h.setBackground(ACCENT_ORANGE);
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

    public void refresh() {
        filtrarProductos("");
        cargarCombos();
    }

    private void cargarCombos() {
        cmbCliente.removeAllItems();
        cmbUsuario.removeAllItems();
        cmbMetodo.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection()) {

            // FORCE INIT METODOS if empty
            try (Statement s = conn.createStatement()) {
                ResultSet rsCount = s.executeQuery("SELECT COUNT(*) FROM metodos_pago");
                if (rsCount.next() && rsCount.getInt(1) == 0) {
                    s.executeUpdate("INSERT INTO metodos_pago (metodo) VALUES ('Efectivo'), ('Tarjeta')");
                }
            }

            try (Statement s = conn.createStatement();
                    ResultSet r = s.executeQuery("SELECT id_cliente, nombre FROM clientes")) {
                while (r.next())
                    cmbCliente.addItem(new ItemCombo(r.getInt(1), r.getString(2)));
            }
            try (Statement s = conn.createStatement();
                    ResultSet r = s.executeQuery("SELECT id_usuario, nombre FROM usuarios WHERE activo=1")) {
                while (r.next())
                    cmbUsuario.addItem(new ItemCombo(r.getInt(1), r.getString(2)));
            }
            try (Statement s = conn.createStatement();
                    ResultSet r = s.executeQuery("SELECT id_metodo, metodo FROM metodos_pago")) {
                while (r.next())
                    cmbMetodo.addItem(new ItemCombo(r.getInt(1), r.getString(2)));
            }
        } catch (Exception e) {
        }
    }

    private void filtrarProductos(String query) {
        modelProductos.setRowCount(0);
        String sql = "SELECT p.id_producto, p.nombre, p.precio, p.stock, c.nombre as cat FROM productos p JOIN categorias c ON p.id_categoria = c.id_categoria WHERE p.activo=1 AND (p.nombre LIKE ? OR c.nombre LIKE ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, "%" + query + "%");
            pst.setString(2, "%" + query + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                modelProductos.addRow(new Object[] {
                        rs.getInt("id_producto"), rs.getString("nombre"), rs.getBigDecimal("precio"),
                        rs.getInt("stock"), rs.getString("cat")
                });
            }
        } catch (Exception e) {
        }
    }

    private void agregar() {
        int row = tableProductos.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto.");
            return;
        }
        try {
            int cant = Integer.parseInt(txtCantidad.getText());
            int id = (int) tableProductos.getValueAt(row, 0);
            BigDecimal prec = (BigDecimal) tableProductos.getValueAt(row, 2);
            int stock = (int) tableProductos.getValueAt(row, 3);
            String nom = (String) tableProductos.getValueAt(row, 1);

            int enCarro = 0;
            int rowInCart = -1;
            for (int i = 0; i < modelVenta.getRowCount(); i++) {
                if ((int) modelVenta.getValueAt(i, 0) == id) {
                    enCarro += (int) modelVenta.getValueAt(i, 2);
                    rowInCart = i;
                }
            }

            if (cant > 0 && (cant + enCarro) <= stock) {
                if (rowInCart >= 0) {
                    int nueva = (int) modelVenta.getValueAt(rowInCart, 2) + cant;
                    modelVenta.setValueAt(nueva, rowInCart, 2);
                    modelVenta.setValueAt(prec.multiply(new BigDecimal(nueva)), rowInCart, 4);
                } else {
                    modelVenta.addRow(new Object[] { id, nom, cant, prec, prec.multiply(new BigDecimal(cant)) });
                }
                calcTotal();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Stock insuficiente.\nDisponible: " + stock + "\nEn Carrito: " + enCarro);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida");
        }
    }

    private void calcTotal() {
        BigDecimal t = BigDecimal.ZERO;
        for (int i = 0; i < modelVenta.getRowCount(); i++)
            t = t.add((BigDecimal) modelVenta.getValueAt(i, 4));
        lblTotal.setText("TOTAL: $" + formato.format(t));
    }

    private void cobrar() {
        if (modelVenta.getRowCount() == 0)
            return;
        ItemCombo cli = (ItemCombo) cmbCliente.getSelectedItem();
        ItemCombo usu = (ItemCombo) cmbUsuario.getSelectedItem();
        ItemCombo met = (ItemCombo) cmbMetodo.getSelectedItem();

        if (cli == null || usu == null || met == null) {
            JOptionPane.showMessageDialog(this, "Selecciona Cliente, Usuario y Método");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            PreparedStatement pv = conn.prepareStatement(
                    "INSERT INTO ventas (id_usuario, id_cliente, id_metodo, total) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            BigDecimal total = BigDecimal.ZERO;
            for (int i = 0; i < modelVenta.getRowCount(); i++)
                total = total.add((BigDecimal) modelVenta.getValueAt(i, 4));
            pv.setInt(1, usu.id);
            pv.setInt(2, cli.id);
            pv.setInt(3, met.id);
            pv.setBigDecimal(4, total);
            pv.executeUpdate();
            ResultSet rs = pv.getGeneratedKeys();
            rs.next();
            int idVenta = rs.getInt(1);

            PreparedStatement pd = conn.prepareStatement(
                    "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)");
            PreparedStatement ps = conn
                    .prepareStatement("UPDATE productos SET stock = stock - ? WHERE id_producto = ?");

            for (int i = 0; i < modelVenta.getRowCount(); i++) {
                int pid = (int) modelVenta.getValueAt(i, 0);
                int cant = (int) modelVenta.getValueAt(i, 2);
                BigDecimal pre = (BigDecimal) modelVenta.getValueAt(i, 3);
                BigDecimal sub = (BigDecimal) modelVenta.getValueAt(i, 4);

                pd.setInt(1, idVenta);
                pd.setInt(2, pid);
                pd.setInt(3, cant);
                pd.setBigDecimal(4, pre);
                pd.setBigDecimal(5, sub);
                pd.addBatch();
                ps.setInt(1, cant);
                ps.setInt(2, pid);
                ps.addBatch();
            }
            pd.executeBatch();
            ps.executeBatch();
            conn.commit();
            generarPDF(total, idVenta);
            modelVenta.setRowCount(0);
            calcTotal();
            filtrarProductos(txtBusqueda.getText());
            JOptionPane.showMessageDialog(this, "Venta Exitosa");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void generarPDF(BigDecimal total, int folio) {
        try {
            String fileName = "ticket_folio_" + folio + ".pdf";
            Document d = new Document();
            PdfWriter.getInstance(d, new FileOutputStream(fileName));
            d.open();
            java.util.Properties prop = new java.util.Properties();
            try {
                prop.load(new java.io.FileInputStream("config.properties"));
            } catch (Exception ex) {
            }
            String empresa = prop.getProperty("empresa", "POS TAQUERIA");
            String footer = prop.getProperty("mensaje", "Gracias por su compra");
            d.add(new Paragraph(empresa));
            d.add(new Paragraph("Ticket Folio: " + folio));
            d.add(new Paragraph("--------------------------------"));
            for (int i = 0; i < modelVenta.getRowCount(); i++)
                d.add(new Paragraph(modelVenta.getValueAt(i, 2) + " x " + modelVenta.getValueAt(i, 1) + "  $"
                        + modelVenta.getValueAt(i, 4)));
            d.add(new Paragraph("--------------------------------"));
            d.add(new Paragraph("TOTAL: $" + total));
            d.add(new Paragraph("\n" + footer));
            d.close();
            try {
                Desktop.getDesktop().open(new java.io.File(fileName));
            } catch (Exception ex) {
            }
        } catch (Exception e) {
        }
    }

    class ItemCombo {
        int id;
        String nom;

        public ItemCombo(int i, String n) {
            id = i;
            nom = n;
        }

        public String toString() {
            return nom;
        }
    }
}
