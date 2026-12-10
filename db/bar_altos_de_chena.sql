-- SQLite trae las claves foraneas desactivadas por defecto, hay que activarlas en cada conexion
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS proveedor (
    rut           TEXT PRIMARY KEY,
    razon_social  TEXT NOT NULL,
    telefono      TEXT NOT NULL,
    correo        TEXT NOT NULL,
    CHECK (rut GLOB '[0-9][0-9][0-9][0-9][0-9][0-9][0-9]-[0-9K]'
        OR rut GLOB '[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]-[0-9K]'),
    CHECK (length(trim(razon_social)) > 0),
    CHECK (telefono GLOB '[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'),
    CHECK (correo LIKE '%_@_%._%' AND correo NOT LIKE '% %')
);

CREATE TABLE IF NOT EXISTS bebestible (
    codigo            TEXT PRIMARY KEY,
    tipo              TEXT NOT NULL,
    nombre            TEXT NOT NULL,
    marca             TEXT NOT NULL,
    volumen_ml        INTEGER NOT NULL,
    costo_base        INTEGER NOT NULL,
    estado            TEXT NOT NULL DEFAULT 'En bodega',
    grado_alcoholico  REAL,
    categoria         TEXT,
    formato           TEXT,
    variedad          TEXT,
    endulzante        TEXT,
    rut_proveedor     TEXT NOT NULL REFERENCES proveedor(rut),
    CHECK (codigo GLOB '[A-Z][A-Z][A-Z]-[0-9][0-9][0-9][0-9]'),
    CHECK (tipo IN ('DESTILADO', 'CERVEZA', 'BEBIDA_SIN_ALCOHOL')),
    CHECK (length(trim(nombre)) > 0),
    CHECK (length(trim(marca)) > 0),
    CHECK (volumen_ml BETWEEN 200 AND 50000),
    CHECK (costo_base BETWEEN 500 AND 500000),
    CHECK (estado IN ('En bodega', 'En barra', 'Stock bajo', 'Agotado')),
    CHECK (tipo <> 'DESTILADO' OR (
        grado_alcoholico IS NOT NULL AND grado_alcoholico BETWEEN 16.0 AND 70.0
        AND categoria IS NOT NULL AND categoria IN ('Pisco', 'Ron', 'Vodka', 'Gin', 'Whisky', 'Tequila')
        AND formato IS NULL AND variedad IS NULL AND endulzante IS NULL
    )),
    CHECK (tipo <> 'CERVEZA' OR (
        grado_alcoholico IS NOT NULL AND grado_alcoholico BETWEEN 0.0 AND 15.0
        AND formato IS NOT NULL AND formato IN ('Lata', 'Botella', 'Barril')
        AND categoria IS NULL AND variedad IS NULL AND endulzante IS NULL
    )),
    CHECK (tipo <> 'BEBIDA_SIN_ALCOHOL' OR (
        variedad IS NOT NULL AND variedad IN ('Gaseosa', 'Jugo', 'Agua', 'Energética')
        AND endulzante IS NOT NULL AND endulzante IN ('Con azúcar', 'Sin azúcar')
        AND grado_alcoholico IS NULL AND categoria IS NULL AND formato IS NULL
    ))
);

INSERT OR IGNORE INTO proveedor (rut, razon_social, telefono, correo) VALUES
    ('76123456-0', 'Distribuidora Valle Central SpA', '987654321', 'ventas@vallecentral.cl'),
    ('77845210-3', 'Cervecera del Sur Ltda.', '956781234', 'contacto@cerveceradelsur.cl'),
    ('96512300-8', 'Bebidas del Maipo S.A.', '932147856', 'pedidos@bebidasdelmaipo.cl');

INSERT OR IGNORE INTO bebestible
    (codigo, tipo, nombre, marca, volumen_ml, costo_base, estado,
     grado_alcoholico, categoria, formato, variedad, endulzante, rut_proveedor) VALUES
    ('DES-0001', 'DESTILADO', 'Pisco Reservado', 'Alto del Carmen', 750, 7990, 'En barra',
     35.0, 'Pisco', NULL, NULL, NULL, '76123456-0'),
    ('DES-0002', 'DESTILADO', 'Ron Añejo 3 Años', 'Havana Club', 750, 9490, 'En bodega',
     40.0, 'Ron', NULL, NULL, NULL, '76123456-0'),
    ('CER-0001', 'CERVEZA', 'Torobayo', 'Kunstmann', 330, 1290, 'En barra',
     5.0, NULL, 'Botella', NULL, NULL, '77845210-3'),
    ('CER-0002', 'CERVEZA', 'Lager Barril 30 litros', 'Cristal', 30000, 89000, 'Stock bajo',
     4.6, NULL, 'Barril', NULL, NULL, '77845210-3'),
    ('BSA-0001', 'BEBIDA_SIN_ALCOHOL', 'Coca-Cola Sin Azúcar', 'Coca-Cola', 350, 890, 'En barra',
     NULL, NULL, NULL, 'Gaseosa', 'Sin azúcar', '96512300-8'),
    ('BSA-0002', 'BEBIDA_SIN_ALCOHOL', 'Néctar de Durazno', 'Watts', 1000, 1490, 'Agotado',
     NULL, NULL, NULL, 'Jugo', 'Con azúcar', '96512300-8');
