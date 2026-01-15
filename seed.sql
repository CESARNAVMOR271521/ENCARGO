-- Initial Data

-- Roles
INSERT INTO roles (id_rol, nombre) VALUES (1, 'Administrador');
INSERT INTO roles (id_rol, nombre) VALUES (2, 'Empleado');

-- Usuarios (Password: admin)
INSERT INTO usuarios (nombre, usuario, password, id_rol, activo) VALUES 
('Administrador', 'admin', 'admin', 1, 1);

-- Categorias
INSERT INTO categorias (nombre) VALUES ('Tacos');
INSERT INTO categorias (nombre) VALUES ('Bebidas');
INSERT INTO categorias (nombre) VALUES ('Extras');

-- Metodos de Pago
INSERT INTO metodos_pago (id_metodo, nombre) VALUES (1, 'Efectivo');
INSERT INTO metodos_pago (id_metodo, nombre) VALUES (2, 'Tarjeta');

-- Clientes
INSERT INTO clientes (id_cliente, nombre, telefono) VALUES (1, 'Publico General', '0000000000');

-- Productos
INSERT INTO productos (nombre, precio, stock, id_categoria, activo) VALUES 
('Taco de Pastor', 15.00, 100, 1, 1),
('Taco de Asada', 18.00, 100, 1, 1),
('Coca Cola 600ml', 25.00, 50, 2, 1),
('Agua de Horchata', 20.00, 40, 2, 1),
('Gringa de Pastor', 35.00, 30, 1, 1);
