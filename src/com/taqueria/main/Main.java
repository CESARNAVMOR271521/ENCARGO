package com.taqueria.main;

import com.taqueria.view.PantallaInicio;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Ensure data exists before UI loads
        Setup.checkAndInitData();

        SwingUtilities.invokeLater(() -> {
            try {
                PantallaInicio window = new PantallaInicio();
                window.getFrame().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
