# Modelo Entidad-Relación - Bar Altos de Chena

```mermaid
erDiagram
    PROVEEDOR ||--o{ BEBESTIBLE : abastece

    PROVEEDOR {
        VARCHAR(10) rut PK
        VARCHAR(100) razon_social
        CHAR(9) telefono
        VARCHAR(100) correo
    }

    BEBESTIBLE {
        CHAR(8) codigo PK
        VARCHAR(20) tipo
        VARCHAR(100) nombre
        VARCHAR(60) marca
        INT volumen_ml
        INT costo_base
        VARCHAR(20) estado
        DOUBLE grado_alcoholico
        VARCHAR(20) categoria
        VARCHAR(20) formato
        VARCHAR(20) variedad
        VARCHAR(20) endulzante
        VARCHAR(10) rut_proveedor FK
    }
```

La base de datos es MySQL 8, con tablas `InnoDB` (soportan claves foráneas) y juego de caracteres `utf8mb4`. El script `bar_altos_de_chena.sql` crea la base `bar_altos_de_chena`, las tablas y los datos de prueba.

## Entidades

**proveedor**: empresa o persona que vende los bebestibles al bar.
- `rut` es la clave primaria. Se guarda sin puntos y con guion, por ejemplo `76123456-0`.
- `razon_social`, `telefono` (9 dígitos) y `correo` son obligatorios.

**bebestible**: producto del inventario del bar.
- `codigo` es la clave primaria, con formato `AAA-0000` (por ejemplo `DES-0001`).
- `tipo` indica el subtipo: `DESTILADO`, `CERVEZA` o `BEBIDA_SIN_ALCOHOL`.
- `nombre`, `marca`, `volumen_ml` (200 a 50000), `costo_base` (500 a 500000) y `estado` son comunes a todos los subtipos.
- `estado` puede ser `En bodega`, `En barra`, `Stock bajo` o `Agotado`, y por defecto es `En bodega`.
- `rut_proveedor` es la clave foránea hacia `proveedor(rut)`.

## Jerarquía de bebestibles

Los tres subtipos se guardan en una sola tabla y se distinguen por la columna `tipo`. Cada subtipo usa solo sus columnas propias y las demás quedan en `NULL`:

| tipo | Columnas propias |
|---|---|
| DESTILADO | `grado_alcoholico` (16.0 a 70.0), `categoria` (Pisco, Ron, Vodka, Gin, Whisky, Tequila) |
| CERVEZA | `grado_alcoholico` (0.0 a 15.0), `formato` (Lata, Botella, Barril) |
| BEBIDA_SIN_ALCOHOL | `variedad` (Gaseosa, Jugo, Agua, Energética), `endulzante` (Con azúcar, Sin azúcar) |

Esto se controla con restricciones `CHECK` en la tabla (MySQL las aplica desde la versión 8.0.16), para que no se pueda guardar, por ejemplo, una cerveza con categoría o una bebida con grado alcohólico.

## Relación

Un proveedor abastece cero o muchos bebestibles, y cada bebestible tiene exactamente un proveedor (relación 1 a N). Por eso la clave foránea `rut_proveedor` queda en la tabla `bebestible`, que es el lado N.

## Normalización (3FN)

- **1FN**: todas las columnas guardan un solo valor y cada tabla tiene clave primaria.
- **2FN**: las claves primarias son de una sola columna, así que no hay dependencias parciales.
- **3FN**: ninguna columna depende de otra columna que no sea la clave. Los datos del proveedor (razón social, teléfono, correo) no se repiten en `bebestible`: solo se guarda el `rut_proveedor` y el resto se obtiene con un `JOIN`.
