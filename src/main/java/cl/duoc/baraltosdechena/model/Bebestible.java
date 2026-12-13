package cl.duoc.baraltosdechena.model;

public abstract class Bebestible {

    public static final String ESTADO_POR_DEFECTO = "En bodega";
    public static final String[] ESTADOS = {"En bodega", "En barra", "Stock bajo", "Agotado"};

    private String codigo;
    private String nombre;
    private String marca;
    private int volumenMl;
    private int costoBase;
    private String estado;
    private String rutProveedor;

    public Bebestible(String codigo, String nombre, String marca, int volumenMl, int costoBase,
                      String estado, String rutProveedor) {
        setCodigo(codigo);
        setNombre(nombre);
        setMarca(marca);
        setVolumenMl(volumenMl);
        setCostoBase(costoBase);
        setEstado(estado);
        setRutProveedor(rutProveedor);
    }

    public abstract String getTipo();

    public abstract int calcularPrecioVenta();

    protected static boolean estaEnLista(String valor, String[] lista) {
        if (valor == null) {
            return false;
        }
        for (int i = 0; i < lista.length; i++) {
            if (lista[i].equals(valor)) {
                return true;
            }
        }
        return false;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("[A-Z]{3}-\\d{4}")) {
            throw new IllegalArgumentException("El codigo debe tener el formato AAA-0000, por ejemplo DES-0001");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca no puede estar vacia");
        }
        this.marca = marca.trim();
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {
        if (volumenMl < 200 || volumenMl > 50000) {
            throw new IllegalArgumentException("El volumen debe estar entre 200 y 50000 ml");
        }
        this.volumenMl = volumenMl;
    }

    public int getCostoBase() {
        return costoBase;
    }

    public void setCostoBase(int costoBase) {
        if (costoBase < 500 || costoBase > 500000) {
            throw new IllegalArgumentException("El costo base debe estar entre $500 y $500000");
        }
        this.costoBase = costoBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            this.estado = ESTADO_POR_DEFECTO;
            return;
        }
        if (!estaEnLista(estado.trim(), ESTADOS)) {
            throw new IllegalArgumentException("El estado debe ser En bodega, En barra, Stock bajo o Agotado");
        }
        this.estado = estado.trim();
    }

    public String getRutProveedor() {
        return rutProveedor;
    }

    public void setRutProveedor(String rutProveedor) {
        if (!Proveedor.esRutValido(rutProveedor)) {
            throw new IllegalArgumentException("El RUT del proveedor no es valido");
        }
        this.rutProveedor = Proveedor.normalizarRut(rutProveedor);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " " + marca + " (" + volumenMl + " ml)";
    }
}
