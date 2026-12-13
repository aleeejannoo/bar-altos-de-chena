CREATE DATABASE IF NOT EXISTS bar_altos_de_chena
    DEFAULT CHARACTER SET utf8mb4;

USE bar_altos_de_chena;

-- REGEXP_LIKE con 'c' compara distinguiendo mayusculas, porque la collation por defecto no lo hace
CREATE TABLE IF NOT EXISTS proveedor (
    rut           VARCHAR(10)  NOT NULL,
    razon_social  VARCHAR(100) NOT NULL,
    telefono      CHAR(9)      NOT NULL,
    correo        VARCHAR(100) NOT NULL,
    PRIMARY KEY (rut),
    CHECK (REGEXP_LIKE(rut, '^[0-9]{7,8}-[0-9K]$', 'c')),
    CHECK (CHAR_LENGTH(TRIM(razon_social)) > 0),
    CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$')),
    CHECK (correo LIKE '%_@_%._%' AND correo NOT LIKE '% %')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS bebestible (
    codigo            CHAR(8)      NOT NULL,
    tipo              VARCHAR(20)  NOT NULL,
    nombre            VARCHAR(100) NOT NULL,
    marca             VARCHAR(60)  NOT NULL,
    volumen_ml        INT          NOT NULL,
    costo_base        INT          NOT NULL,
    estado            VARCHAR(20)  NOT NULL DEFAULT 'En bodega',
    grado_alcoholico  DOUBLE,
    categoria         VARCHAR(20),
    formato           VARCHAR(20),
    variedad          VARCHAR(20),
    endulzante        VARCHAR(20),
    rut_proveedor     VARCHAR(10)  NOT NULL,
    PRIMARY KEY (codigo),
    FOREIGN KEY (rut_proveedor) REFERENCES proveedor(rut),
    CHECK (REGEXP_LIKE(codigo, '^[A-Z]{3}-[0-9]{4}$', 'c')),
    CHECK (tipo IN ('DESTILADO', 'CERVEZA', 'BEBIDA_SIN_ALCOHOL')),
    CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CHECK (CHAR_LENGTH(TRIM(marca)) > 0),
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO proveedor (rut, razon_social, telefono, correo) VALUES
    ('76123456-0', 'Distribuidora Valle Central SpA', '987654321', 'ventas@vallecentral.cl'),
    ('77845210-3', 'Cervecera del Sur Ltda.', '956781234', 'contacto@cerveceradelsur.cl'),
    ('96512300-8', 'Bebidas del Maipo S.A.', '932147856', 'pedidos@bebidasdelmaipo.cl');

INSERT IGNORE INTO bebestible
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
