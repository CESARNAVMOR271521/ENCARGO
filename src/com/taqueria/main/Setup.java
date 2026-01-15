package com.taqueria.main;

import com.taqueria.db.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class Setup {
    public static void checkAndInitData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null)
                return;

            // 1. Roles
            checkOrInsert(conn, "roles", "id_rol", "nombre", "Admin");
            checkOrInsert(conn, "roles", "id_rol", "nombre", "Mesero");

            // 2. Metodos Pago (CORRECTED COLUMN NAME 'metodo' -> 'nombre')
            checkOrInsert(conn, "metodos_pago", "id_metodo", "nombre", "Efectivo");
            checkOrInsert(conn, "metodos_pago", "id_metodo", "nombre", "Tarjeta");

            // 3. Categorias Default
            checkOrInsert(conn, "categorias", "id_categoria", "nombre", "Tacos");
            checkOrInsert(conn, "categorias", "id_categoria", "nombre", "Bebidas");

            // 4. Cliente Publico General
            try (PreparedStatement ps = conn.prepareStatement("SELECT id_cliente FROM clientes WHERE id_cliente = 1")) {
                if (!ps.executeQuery().next()) {
                    conn.createStatement().executeUpdate(
                            "INSERT INTO clientes (id_cliente, nombre, telefono) VALUES (1, 'Publico General', '0000000000')");
                }
            } catch (Exception e) {
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void checkOrInsert(Connection conn, String table, String idCol, String valCol, String value) {
        try {
            PreparedStatement ps = conn
                    .prepareStatement("SELECT " + idCol + " FROM " + table + " WHERE " + valCol + " = ?");
            ps.setString(1, value);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                PreparedStatement psIns = conn
                        .prepareStatement("INSERT INTO " + table + " (" + valCol + ") VALUES (?)");
                psIns.setString(1, value);
                psIns.executeUpdate();
                System.out.println("Inserted " + value + " into " + table);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
