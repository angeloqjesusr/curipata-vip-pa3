DROP TABLE IF EXISTS ordenes_trabajo CASCADE;
DROP TABLE IF EXISTS vehiculos CASCADE;
DROP TABLE IF EXISTS clientes CASCADE;

-- 1. Creación de tablas normalizadas (3FN)
CREATE TABLE clientes (
    id_cliente SERIAL PRIMARY KEY,
    dni VARCHAR(15) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vehiculos (
    id_vehiculo SERIAL PRIMARY KEY,
    placa VARCHAR(15) NOT NULL UNIQUE,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(60) NOT NULL,
    anio INT NOT NULL,
    color VARCHAR(30) NOT NULL,
    id_cliente INT NOT NULL,
    CONSTRAINT fk_vehiculo_cliente FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente) ON DELETE CASCADE
);

CREATE TABLE ordenes_trabajo (
    id_orden SERIAL PRIMARY KEY,
    codigo_orden VARCHAR(20) NOT NULL UNIQUE,
    servicio VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    precio NUMERIC(10,2) NOT NULL,
    estado VARCHAR(25) NOT NULL,
    fecha_ingreso TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observaciones TEXT,
    id_vehiculo INT NOT NULL,
    CONSTRAINT fk_orden_vehiculo FOREIGN KEY (id_vehiculo)
        REFERENCES vehiculos(id_vehiculo) ON DELETE CASCADE
);

-- 2. Carga masiva de datos (5,000 clientes + 5,000 vehículos + 15,000 órdenes = 25,000 filas)
INSERT INTO clientes (dni, nombre_completo, telefono, email)
SELECT 
    (10000000 + g)::TEXT,
    'Cliente Detailing ' || g,
    '9' || LPAD(g::TEXT, 8, '0'),
    'cliente' || g || '@curipatavip.com'
FROM generate_series(1, 5000) AS g;

INSERT INTO vehiculos (placa, marca, modelo, anio, color, id_cliente)
SELECT 
    (ARRAY['A1B','B2C','C3D','D4E','E5F'])[((g - 1) / 1000) + 1] || '-' || LPAD(((g - 1) % 1000)::text, 3, '0'),
    'Toyota',
    'Land Cruiser Prado',
    2015 + (g % 11),
    CASE (g % 4) WHEN 0 THEN 'Negro' WHEN 1 THEN 'Blanco' WHEN 2 THEN 'Plata' ELSE 'Rojo' END,
    g
FROM generate_series(1, 5000) AS g;

INSERT INTO ordenes_trabajo (codigo_orden, servicio, categoria, precio, estado, fecha_ingreso, observaciones, id_vehiculo)
SELECT 
    'ORD-' || LPAD(g::TEXT, 6, '0'),
    CASE (g % 3)
        WHEN 0 THEN 'Lavado Detailing VIP + Descontaminado'
        WHEN 1 THEN 'Tratamiento Cerámico 9H'
        ELSE 'Limpieza Profunda de Salón y Extracción'
    END,
    CASE (g % 3) WHEN 0 THEN 'EXTERIOR' WHEN 1 THEN 'PROTECCION' ELSE 'INTERIOR' END,
    120.00 + ((g % 3) * 130.00),
    CASE (g % 3) WHEN 0 THEN 'PENDIENTE' WHEN 1 THEN 'EN_PROCESO' ELSE 'COMPLETADO' END,
    CURRENT_TIMESTAMP - (g || ' minutes')::INTERVAL,
    'Inspección técnica registrada en taller Curipata VIP',
    ((g - 1) % 5000) + 1
FROM generate_series(1, 15000) AS g;

-- 3. Estrategias de optimización (Índices B-Tree y estadísticas)
CREATE INDEX idx_vehiculos_cliente ON vehiculos(id_cliente);
CREATE INDEX idx_ordenes_vehiculo ON ordenes_trabajo(id_vehiculo);
CREATE INDEX idx_ordenes_estado_fecha ON ordenes_trabajo(estado, fecha_ingreso DESC);

ANALYZE clientes;
ANALYZE vehiculos;
ANALYZE ordenes_trabajo;

-- 4. Consulta optimizada con proyección explícita (sin SELECT *)
EXPLAIN ANALYZE
SELECT o.id_orden, o.codigo_orden, o.servicio, o.precio, o.estado, o.fecha_ingreso,
       v.placa, v.marca, v.modelo, c.nombre_completo, c.dni
FROM ordenes_trabajo o
INNER JOIN vehiculos v ON o.id_vehiculo = v.id_vehiculo
INNER JOIN clientes c ON v.id_cliente = c.id_cliente
WHERE o.estado = 'EN_PROCESO'
  AND v.placa = 'ABC-4990';