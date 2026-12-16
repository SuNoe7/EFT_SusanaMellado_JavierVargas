
DROP DATABASE cleanlab;
CREATE DATABASE cleanlab CHARACTER SET utf8mb4;

USE cleanlab;

CREATE TABLE cliente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    direccion VARCHAR(150) NOT NULL
);

CREATE TABLE tipo_orden (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL
);


CREATE TABLE orden (
    codigo VARCHAR(9) PRIMARY KEY,
    rut_cliente VARCHAR(12) NOT NULL,
    id_tipo INT NOT NULL,
    entrega VARCHAR(20) NOT NULL,
    tela VARCHAR(10) NOT NULL,
    estado VARCHAR(10) NOT NULL,
    peso_kg INT,
    suavizante BOOLEAN,
    prendas INT,
    tipo_prenda VARCHAR(20),
    piezas INT,
    tamano VARCHAR(20)
);


ALTER TABLE orden ADD CONSTRAINT fk_orden_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut);
ALTER TABLE orden ADD CONSTRAINT fk_orden_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_orden(id);


INSERT INTO tipo_orden (nombre) VALUES ('LAVADO POR KILO');
INSERT INTO tipo_orden (nombre) VALUES ('TINTORERIA EN SECO');
INSERT INTO tipo_orden (nombre) VALUES ('ROPA DE CAMA');


INSERT INTO cliente (rut, nombre, telefono, direccion) VALUES
('12345678-5', 'María González Pérez', '987654321', 'Av. Providencia 1234, Santiago'),
('9876543-2', 'Juan Soto Rivas', '912345678', 'Los Aromos 456, Ñuñoa'),
('15111222-K', 'Camila Rojas Díaz', '956781234', 'Calle Nueva 78, Maipú');

INSERT INTO orden (codigo, rut_cliente, id_tipo, entrega, tela, estado, peso_kg, suavizante, prendas, tipo_prenda, piezas, tamano) VALUES
('LAV-101-A', '12345678-5', 1, 'Retiro en local',     'Normal',   'RECIBIDO',  5,    TRUE, NULL, NULL,              NULL, NULL),
('LAV-102-B', '9876543-2',  2, 'Despacho a domicilio', 'Delicada', 'LAVANDO',   NULL, NULL, 2,    'Vestido de fiesta', NULL, NULL),
('LAV-348-Z', '15111222-K', 3, 'Retiro en local',     'Normal',   'LISTO',     NULL, NULL, NULL, NULL,              2,    'King');
