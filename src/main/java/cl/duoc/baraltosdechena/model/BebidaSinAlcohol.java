package cl.duoc.baraltosdechena.model;

public class BebidaSinAlcohol extends Bebestible {

    public static final String[] VARIEDADES = {"Gaseosa", "Jugo", "Agua", "Energética"};
    public static final String[] ENDULZANTES = {"Con azúcar", "Sin azúcar"};
    private static final int MARGEN_PORCENTAJE = 40;

    private String variedad;
    private String endulzante;

    public BebidaSinAlcohol(String codigo, String nombre, String marca, int volumenMl, int costoBase,
                            String estado, String rutProveedor, String variedad, String endulzante) {
        super(codigo, nombre, marca, volumenMl, costoBase, estado, rutProveedor);
        setVariedad(variedad);
        setEndulzante(endulzante);
    }

    public String getVariedad() {
        return variedad;
    }

    public void setVariedad(String variedad) {
        if (!estaEnLista(variedad, VARIEDADES)) {
            throw new IllegalArgumentException("La variedad debe ser Gaseosa, Jugo, Agua o Energética");
        }
        this.variedad = variedad;
    }

    public String getEndulzante() {
        return endulzante;
    }

    public void setEndulzante(String endulzante) {
        if (!estaEnLista(endulzante, ENDULZANTES)) {
            throw new IllegalArgumentException("El endulzante debe ser Con azúcar o Sin azúcar");
        }
        this.endulzante = endulzante;
    }

    @Override
    public String getTipo() {
        return "BEBIDA_SIN_ALCOHOL";
    }

    @Override
    public int calcularPrecioVenta() {
        return getCostoBase() + getCostoBase() * MARGEN_PORCENTAJE / 100;
    }
}
