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
import java.awt.event.ActionEvent;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

public class VentasPanel extends JPanel {

    // Components
    private JTable tableProductos, tableVenta;
    private DefaultTableModel modelProductos, modelVenta;
    private JLabel lblTotal;
    private JTextField txtCantidad, txtBusqueda;
    private JComboBox<ItemCombo> cmbCliente, cmbUsuario, cmbMetodo;
    private DecimalFormat formato = new DecimalFormat("#.##");

    // Colors
    private final Color BG_MAIN = Color.BLACK;
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);
    private final Color TABLE_BG = Color.WHITE;
    private final Color TABLE_FG = Color.BLACK;

    public VentasPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- HEADER ---
        JLabel titulo = new JLabel("PUNTO DE VENTA");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(ACCENT_ORANGE);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        add(titulo, BorderLayout.NORTH);

        // --- SPLIT PANE ---
        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPrincipal.setDividerLocation(600);
        splitPrincipal.setBackground(BG_MAIN);
        splitPrincipal.setDividerSize(5);

        // === LEFT PANEL (PRODUCTS) ===
        JPanel panelProductos = new JPanel(new BorderLayout());
        panelProductos.setBackground(BG_MAIN);

        // Search Bar
        JPanel pnlBusqueda = new JPanel(new BorderLayout());
        pnlBusqueda.setBackground(BG_MAIN);
        pnlBusqueda.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        txtBusqueda = new JTextField();
        txtBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBusqueda.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    tableProductos.requestFocusInWindow();
                    if (tableProductos.getRowCount() > 0) {
                        tableProductos.setRowSelectionInterval(0, 0);
                    }
                } else {
                    filtrarProductos(txtBusqueda.getText());
                }
            }

            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_ENTER) {
                    // Prevent default action if needed, or let keyReleased handle common logic
                    // Actually, moving focus on Pressed is better for navigation
                    if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                        tableProductos.requestFocusInWindow();
                        if (tableProductos.getRowCount() > 0) {
                            tableProductos.setRowSelectionInterval(0, 0);
                        }
                        e.consume(); // Prevent caret move
                    }
                }
            }
        });

        JButton btnSearch = new JButton();
        btnSearch.setBackground(ACCENT_ORANGE);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setToolTipText("Buscar producto");
        // Icon Buscar
        btnSearch.setIcon(loadIcon("Buscar.png"));
        btnSearch.addActionListener(e -> refresh());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_MAIN);
        JLabel lblLupa = new JLabel(" Buscar: ");
        lblLupa.setForeground(Color.WHITE);
        lblLupa.setFont(new Font("Segoe UI", Font.BOLD, 14));
        topBar.add(lblLupa, BorderLayout.WEST);
        topBar.add(txtBusqueda, BorderLayout.CENTER);
        topBar.add(btnSearch, BorderLayout.EAST);

        pnlBusqueda.add(topBar, BorderLayout.CENTER);
        panelProductos.add(pnlBusqueda, BorderLayout.NORTH);

        // Products Table
        modelProductos = new DefaultTableModel(new String[] { "ID", "Nombre", "Precio", "Stock", "Categoria" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableProductos = new JTable(modelProductos);
        styleTable(tableProductos);

        // ENTER KEY HANDLER
        tableProductos.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    e.consume();
                    agregar();
                }
            }
        });

        panelProductos.add(new JScrollPane(tableProductos), BorderLayout.CENTER);

        // Controls (Qty + Add Btn)
        JPanel pnlCtrl = new JPanel();
        pnlCtrl.setBackground(BG_MAIN);
        txtCantidad = new JTextField("1", 5);
        JButton btnAdd = new JButton("AGREGAR AL CARRITO");
        styleBtn(btnAdd);
        btnAdd.setIcon(loadIcon("Agregar.png"));
        btnAdd.addActionListener(e -> agregar());

        pnlCtrl.add(new JLabel("Cantidad:") {
            {
                setForeground(Color.WHITE);
            }
        });
        pnlCtrl.add(txtCantidad);
        pnlCtrl.add(btnAdd);
        panelProductos.add(pnlCtrl, BorderLayout.SOUTH);

        // === RIGHT PANEL (TICKET) ===
        JPanel panelVenta = new JPanel(new BorderLayout());
        panelVenta.setBackground(BG_MAIN);
        panelVenta.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(ACCENT_ORANGE),
                "Ticket de Venta", 0, 0, new Font("Segoe UI", Font.BOLD, 14), ACCENT_ORANGE));

        // Form Data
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

        // Cart Table
        modelVenta = new DefaultTableModel(new String[] { "ID", "Prod", "Cant", "$ Unit", "Subtotal" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tableVenta = new JTable(modelVenta);
        styleTable(tableVenta);
        panelVenta.add(new JScrollPane(tableVenta), BorderLayout.CENTER);

        // Bottom Info (Total + Pay)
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

        // Auto Refresh
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent e) {
                refresh();
            }
        });

        // Start load
        refresh();
        setupShortcuts();
    }

    private void setupShortcuts() {
        InputMap im = this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = this.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F10, 0), "F10_SEARCH");
        am.put("F10_SEARCH", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtBusqueda.requestFocusInWindow();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0), "F12_PAY");
        am.put("F12_PAY", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cobrar();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0), "PLUS_QTY");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_PLUS, 0), "PLUS_QTY");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, 0), "PLUS_QTY"); // Support for standard + key (Shift+=)
                                                                           // without Shift or as fallback
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, java.awt.event.InputEvent.SHIFT_DOWN_MASK), "PLUS_QTY");
        am.put("PLUS_QTY", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                adjustQuantity(1);
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0), "MINUS_QTY");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, 0), "MINUS_QTY");
        am.put("MINUS_QTY", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                adjustQuantity(-1);
            }
        });
    }

    private void adjustQuantity(int delta) {
        int row = tableVenta.getSelectedRow();
        if (row < 0)
            return;

        int currentQty = (int) modelVenta.getValueAt(row, 2);
        int newQty = currentQty + delta;

        int idProducto = (int) modelVenta.getValueAt(row, 0);
        BigDecimal precio = (BigDecimal) modelVenta.getValueAt(row, 3);

        if (newQty <= 0) {
            modelVenta.removeRow(row);
        } else {
            if (delta > 0) {
                int stockDisponible = getStockForProduct(idProducto);
                if (stockDisponible != -1 && newQty > stockDisponible) {
                    JOptionPane.showMessageDialog(VentasPanel.this, "Stock insuficiente.");
                    return;
                }
            }
            modelVenta.setValueAt(newQty, row, 2);
            modelVenta.setValueAt(precio.multiply(new BigDecimal(newQty)), row, 4);
        }
        calcTotal();
    }

    private int getStockForProduct(int idProducto) {
        for (int i = 0; i < modelProductos.getRowCount(); i++) {
            if ((int) modelProductos.getValueAt(i, 0) == idProducto) {
                return (int) modelProductos.getValueAt(i, 3);
            }
        }
        return -1;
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
        filtrarProductos(txtBusqueda.getText());
        cargarCombos();
    }

    private void cargarCombos() {
        cmbCliente.removeAllItems();
        cmbUsuario.removeAllItems();
        cmbMetodo.removeAllItems();

        try (Connection conn = DatabaseConnection.getConnection()) {
            // FORCE INIT - CORRECTED COLUMN NAME 'nombre'
            try (Statement s = conn.createStatement()) {
                ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM metodos_pago");
                if (rs.next() && rs.getInt(1) == 0) {
                    s.executeUpdate("INSERT INTO metodos_pago (nombre) VALUES ('Efectivo'), ('Tarjeta')");
                }
            }

            try (Statement s = conn.createStatement();
                    ResultSet r = s.executeQuery("SELECT id_cliente, nombre FROM clientes")) {
                while (r.next())
                    cmbCliente.addItem(new ItemCombo(r.getInt(1), r.getString(2)));
            }
            try (Statement s = conn.createStatement();
                    ResultSet r = s.executeQuery("SELECT id_usuario, usuario FROM usuarios WHERE activo=1")) {
                while (r.next())
                    cmbUsuario.addItem(new ItemCombo(r.getInt(1), r.getString(2)));
            }
            // CORRECTED COLUMN NAME 'nombre' HERE TOO
            try (Statement s = conn.createStatement();
                    ResultSet r = s.executeQuery("SELECT id_metodo, nombre FROM metodos_pago")) {
                while (r.next())
                    cmbMetodo.addItem(new ItemCombo(r.getInt(1), r.getString(2)));
            }
        } catch (Exception e) {
            e.printStackTrace();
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
            // Auto-select single result
            if (modelProductos.getRowCount() == 1) {
                row = 0;
                tableProductos.setRowSelectionInterval(0, 0);
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona un producto.");
                return;
            }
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
                txtBusqueda.setText("");
                txtBusqueda.requestFocus();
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

        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < modelVenta.getRowCount(); i++)
            total = total.add((BigDecimal) modelVenta.getValueAt(i, 4));

        BigDecimal pago = total;
        BigDecimal cambio = BigDecimal.ZERO;

        if (met.nom.equalsIgnoreCase("Efectivo")) {
            String input = JOptionPane.showInputDialog(this,
                    "Total: $" + formato.format(total) + "\nIngrese Monto Pagado:", "Pago en Efectivo",
                    JOptionPane.QUESTION_MESSAGE);
            if (input == null)
                return;
            try {
                pago = new BigDecimal(input);
                if (pago.compareTo(total) < 0) {
                    JOptionPane.showMessageDialog(this, "El monto pagado es insuficiente.");
                    return;
                }
                cambio = pago.subtract(total);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Monto inválido");
                return;
            }
        }

        // Show Preview
        mostrarPreviewTicket(cli, usu, met, total, pago, cambio);
    }

    private void mostrarPreviewTicket(ItemCombo cli, ItemCombo usu, ItemCombo met, BigDecimal total, BigDecimal pago,
            BigDecimal cambio) {
        JDialog preview = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Vista Previa del Ticket", true);
        preview.setSize(350, 600);
        preview.setLocationRelativeTo(this);
        preview.setLayout(new BorderLayout());

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setMargin(new Insets(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder();
        String line = "--------------------------------\n";
        String space = "           ";

        sb.append(space).append("POS TAQUERIA\n");
        sb.append(line);
        sb.append("Cliente: ").append(cli.nom).append("\n");
        sb.append("Atiende: ").append(usu.nom).append("\n");
        sb.append("Metodo:  ").append(met.nom).append("\n");
        sb.append(line);
        sb.append(String.format("%-15s %5s %8s\n", "Producto", "Cant", "Total"));
        for (int i = 0; i < modelVenta.getRowCount(); i++) {
            String n = (String) modelVenta.getValueAt(i, 1);
            if (n.length() > 15)
                n = n.substring(0, 15);
            sb.append(String.format("%-15s %5s %8s\n",
                    n,
                    modelVenta.getValueAt(i, 2),
                    formato.format(modelVenta.getValueAt(i, 4))));
        }
        sb.append(line);
        sb.append("TOTAL:   $").append(formato.format(total)).append("\n");
        sb.append("PAGO:    $").append(formato.format(pago)).append("\n");
        sb.append("CAMBIO:  $").append(formato.format(cambio)).append("\n");
        sb.append(line);
        sb.append("\n").append(space).append("Gracias por\n").append(space).append(" su compra\n");

        area.setText(sb.toString());
        preview.add(new JScrollPane(area), BorderLayout.CENTER);

        JButton btnPrint = new JButton("IMPRIMIR / FINALIZAR");
        btnPrint.setBackground(ACCENT_ORANGE);
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.addActionListener(e -> {
            preview.dispose();
            finalizarVenta(cli, usu, met, total, pago, cambio);
        });

        preview.add(btnPrint, BorderLayout.SOUTH);
        preview.setVisible(true);
    }

    private void finalizarVenta(ItemCombo cli, ItemCombo usu, ItemCombo met, BigDecimal total, BigDecimal pago,
            BigDecimal cambio) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            PreparedStatement pv = conn.prepareStatement(
                    "INSERT INTO ventas (id_usuario, id_cliente, id_metodo, total, fecha_venta) VALUES (?, ?, ?, ?, NOW())",
                    Statement.RETURN_GENERATED_KEYS);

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
            generarPDF(total, pago, cambio, idVenta);
            modelVenta.setRowCount(0);
            calcTotal();
            filtrarProductos(txtBusqueda.getText());
            JOptionPane.showMessageDialog(this, "Venta Exitosa");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void generarPDF(BigDecimal total, BigDecimal pago, BigDecimal cambio, int folio) {
        try {
            String fileName = "ticket_folio_" + folio + ".pdf";
            Document d = new Document();
            PdfWriter.getInstance(d, new FileOutputStream(fileName));
            d.open();

            // Fonts
            com.itextpdf.text.Font fontBold = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.COURIER, 12,
                    com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontNormal = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.COURIER,
                    10, com.itextpdf.text.Font.NORMAL);

            java.util.Properties prop = new java.util.Properties();
            try {
                prop.load(new java.io.FileInputStream("config.properties"));
            } catch (Exception ex) {
            }
            String empresa = prop.getProperty("empresa", "POS TAQUERIA");
            String footer = prop.getProperty("mensaje", "Gracias por su compra");

            Paragraph p1 = new Paragraph(empresa, fontBold);
            p1.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            d.add(p1);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            String fechaStr = sdf.format(new java.util.Date());

            Paragraph p2 = new Paragraph("Folio: " + folio + "\n" + fechaStr, fontNormal);
            p2.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            d.add(p2);

            d.add(new Paragraph("--------------------------------", fontNormal));

            for (int i = 0; i < modelVenta.getRowCount(); i++) {
                String line = modelVenta.getValueAt(i, 2) + " x " + modelVenta.getValueAt(i, 1) + "  $"
                        + modelVenta.getValueAt(i, 4);
                d.add(new Paragraph(line, fontNormal));
            }

            d.add(new Paragraph("--------------------------------", fontNormal));

            Paragraph pTotal = new Paragraph("TOTAL:  $" + total, fontBold);
            pTotal.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            d.add(pTotal);

            Paragraph pPago = new Paragraph("PAGO:   $" + pago, fontNormal);
            pPago.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            d.add(pPago);

            Paragraph pCambio = new Paragraph("CAMBIO: $" + cambio, fontNormal);
            pCambio.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            d.add(pCambio);

            d.add(new Paragraph("\n"));

            Paragraph pFooter = new Paragraph(footer, fontNormal);
            pFooter.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            d.add(pFooter);

            d.close();
            try {
                Desktop.getDesktop().open(new java.io.File(fileName));
            } catch (Exception ex) {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class ItemCombo {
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
