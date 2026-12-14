# Bar Altos de Chena

Aplicacion de escritorio para gestionar el inventario de bebestibles del Bar Altos de Chena: destilados, cervezas y bebidas sin alcohol, junto con sus proveedores. Esta hecha en Java con JavaFX y guarda los datos en MySQL usando JDBC.

## Integrantes

- Alejandro Céspedes
- Bruno Godoy

## Requisitos

- JDK 21 o superior
- Maven (el que trae IntelliJ IDEA sirve)
- MySQL 8.0.16 o superior, corriendo en `localhost:3306`

## Configurar la conexion

Los datos de conexion estan en `src/main/java/cl/duoc/baraltosdechena/conexion/ConexionBD.java`:

```java
private static final String USUARIO = "root";
private static final String CLAVE = "";
```

Si tu usuario de MySQL tiene otra clave, cambiala ahi antes de ejecutar.

No hace falta crear la base a mano: al iniciar, la aplicacion ejecuta `db/bar_altos_de_chena.sql`, que crea la base `bar_altos_de_chena`, las tablas y los datos de prueba. El script se puede ejecutar varias veces sin duplicar datos.

## Como ejecutar

Siempre desde la raiz del proyecto, para que la aplicacion encuentre `db/bar_altos_de_chena.sql`.

- **IntelliJ IDEA:** abrir el proyecto como proyecto Maven y ejecutar la clase `Launcher`.
- **Consola:**

```
mvn javafx:run
```

## Estructura

```
src/main/java/cl/duoc/baraltosdechena/
    App.java, Launcher.java   arranque de JavaFX
    model/                    Proveedor, Bebestible y sus subclases, interfaz BebidaAlcoholica
    conexion/                 ConexionBD e InicializadorBD
    dao/                      interfaces DAO y sus implementaciones JDBC
    repository/               InventarioRepository, reglas de negocio
    controller/               controladores de las vistas
src/main/resources/cl/duoc/baraltosdechena/
    vista-principal.fxml, vista-formulario.fxml, estilos.css
db/
    bar_altos_de_chena.sql    script de la base de datos
    MER.md                    modelo entidad-relacion
```

## Variantes elegidas

- **R1:** todo bebestible nuevo parte en estado `En bodega` y solo puede avanzar de a un paso (`En bodega` -> `En barra` -> `Stock bajo` -> `Agotado`). Cuando esta `Agotado` ya no se puede editar ni eliminar.
- **I4:** la pantalla principal tiene busqueda en tiempo real por codigo o proveedor, y muestra siempre la cantidad total de bebestibles y la suma de sus precios de venta. El formulario habilita solo los campos del tipo elegido y permite registrar un proveedor nuevo sin salir.
