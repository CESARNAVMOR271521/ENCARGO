package com.taqueria.view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class PantallaInicio {

    private JFrame frmPrimeraPrueba;
    private CardLayout cardLayout;
    private JPanel panelContenedor;

    // Panels
    private VentasPanel ventasPanel;
    private DashboardPanel dashboardPanel;

    // Buttons
    private JButton btnDash, btnProductos, btnEmpleado, btnClientes, btnVenta, btnCategorias, btnConfiguracion;

    // Colors
    private final Color BG_DARK = new Color(0, 0, 0);
    private final Color BG_PANEL = new Color(20, 20, 20);
    private final Color ACCENT_ORANGE = new Color(255, 140, 0);

    public PantallaInicio() {
        initialize();
    }

    public JFrame getFrame() {
        return frmPrimeraPrueba;
    }

    private void initialize() {
        frmPrimeraPrueba = new JFrame();
        frmPrimeraPrueba.setUndecorated(true);
        frmPrimeraPrueba.setBounds(100, 100, 1280, 720);
        frmPrimeraPrueba.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frmPrimeraPrueba.setExtendedState(JFrame.MAXIMIZED_BOTH); // Start Maximized
        frmPrimeraPrueba.setLayout(new BorderLayout());
        frmPrimeraPrueba.getContentPane().setBackground(BG_DARK);

        // --- TITLE BAR ---
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(BG_PANEL);
        barraSuperior.setBorder(new LineBorder(ACCENT_ORANGE, 1));

        JPanel barraMovimiento = new JPanel();
        barraMovimiento.setOpaque(false);
        final Point[] pos = { null };
        barraMovimiento.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                pos[0] = e.getPoint();
            }
        });
        barraMovimiento.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                // Only allow drag if not maximized (optional, simplified here)
                if (frmPrimeraPrueba.getExtendedState() != JFrame.MAXIMIZED_BOTH) {
                    Point p = e.getLocationOnScreen();
                    frmPrimeraPrueba.setLocation(p.x - pos[0].x, p.y - pos[0].y);
                }
            }
        });

        JPanel pnlWinControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pnlWinControls.setOpaque(false);

        JButton btnMin = new JButton("—"); // Em dash or underscore
        btnMin.setPreferredSize(new Dimension(50, 30));
        styleBtnTitle(btnMin);
        btnMin.addActionListener(e -> frmPrimeraPrueba.setState(Frame.ICONIFIED));

        JButton btnCerrar = new JButton("✕");
        btnCerrar.setPreferredSize(new Dimension(50, 30));
        styleBtnTitle(btnCerrar);
        btnCerrar.addActionListener(e -> System.exit(0));

        pnlWinControls.add(btnMin);
        pnlWinControls.add(btnCerrar);

        barraSuperior.add(barraMovimiento, BorderLayout.CENTER);
        barraSuperior.add(pnlWinControls, BorderLayout.EAST);
        frmPrimeraPrueba.add(barraSuperior, BorderLayout.NORTH);

        // --- SIDEBAR ---
        JPanel panelLateral = new JPanel(new GridLayout(12, 1, 10, 10));
        panelLateral.setPreferredSize(new Dimension(220, 0));
        panelLateral.setBackground(BG_PANEL);
        panelLateral.setBorder(new EmptyBorder(20, 10, 20, 10));
        frmPrimeraPrueba.add(panelLateral, BorderLayout.WEST);

        btnDash = crearBotonMenu("INICIO (F1)");
        btnVenta = crearBotonMenu("VENTAS (F2)");
        btnProductos = crearBotonMenu("PRODUCTOS (F3)");
        btnClientes = crearBotonMenu("CLIENTES (F4)");
        btnEmpleado = crearBotonMenu("EMPLEADOS (F5)");
        btnCategorias = crearBotonMenu("CATEGORIAS (F6)");
        btnConfiguracion = crearBotonMenu("CONFIGURACIÓN (F7)");

        panelLateral.add(btnDash);
        panelLateral.add(btnVenta);
        panelLateral.add(btnProductos);
        panelLateral.add(btnClientes);
        panelLateral.add(btnEmpleado);
        panelLateral.add(btnCategorias);
        panelLateral.add(btnConfiguracion);

        // --- CONTENT ---
        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);
        panelContenedor.setBackground(BG_DARK);

        dashboardPanel = new DashboardPanel();
        ventasPanel = new VentasPanel();

        panelContenedor.add(dashboardPanel, "INICIO");
        panelContenedor.add(ventasPanel, "VENTA");
        panelContenedor.add(new ProductosPanel(), "PRODUCTOS");
        panelContenedor.add(new ClientesPanel(), "CLIENTES");
        panelContenedor.add(new EmpleadoPanel(), "EMPLEADOS");
        panelContenedor.add(new CategoriasPanel(), "CATEGORIAS");
        panelContenedor.add(new ConfiguracionPanel(), "CONFIGURACION");

        frmPrimeraPrueba.add(panelContenedor, BorderLayout.CENTER);

        // Listeners for Buttons
        btnDash.addActionListener(e -> showCard("INICIO", btnDash));
        btnVenta.addActionListener(e -> {
            showCard("VENTA", btnVenta);
            ventasPanel.refresh();
        });
        btnProductos.addActionListener(e -> showCard("PRODUCTOS", btnProductos));
        btnClientes.addActionListener(e -> showCard("CLIENTES", btnClientes));
        btnEmpleado.addActionListener(e -> showCard("EMPLEADOS", btnEmpleado));
        btnCategorias.addActionListener(e -> showCard("CATEGORIAS", btnCategorias));
        btnConfiguracion.addActionListener(e -> showCard("CONFIGURACION", btnConfiguracion));

        showCard("INICIO", btnDash);

        // --- SHORTCUTS ---
        setupKeyBinding("F1", "INICIO", btnDash);
        setupKeyBinding("F2", "VENTA", btnVenta);
        setupKeyBinding("F3", "PRODUCTOS", btnProductos);
        setupKeyBinding("F4", "CLIENTES", btnClientes);
        setupKeyBinding("F5", "EMPLEADOS", btnEmpleado);
        setupKeyBinding("F6", "CATEGORIAS", btnCategorias);
        setupKeyBinding("F7", "CONFIGURACION", btnConfiguracion);
    }

    private void setupKeyBinding(String key, String card, JButton btn) {
        InputMap im = panelContenedor.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = panelContenedor.getActionMap();
        im.put(KeyStroke.getKeyStroke(key), key);
        am.put(key, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                showCard(card, btn);
                if (card.equals("VENTA"))
                    ventasPanel.refresh();
            }
        });
    }

    private void showCard(String name, JButton btn) {
        cardLayout.show(panelContenedor, name);
        resetBotones();
        marcarBoton(btn);
    }

    private void resetBotones() {
        JButton[] botones = { btnDash, btnProductos, btnEmpleado, btnClientes, btnVenta, btnCategorias,
                btnConfiguracion };
        for (JButton btn : botones) {
            btn.setBackground(BG_PANEL);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 0, ACCENT_ORANGE));
        }
    }

    private void styleBtnTitle(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setForeground(ACCENT_ORANGE);
        b.setBackground(BG_PANEL);
        b.setBorder(null);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void marcarBoton(JButton btn) {
        btn.setBackground(BG_DARK);
        btn.setForeground(ACCENT_ORANGE);
        btn.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT_ORANGE));
    }

    private JButton crearBotonMenu(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(BG_PANEL);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}
