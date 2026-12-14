package cl.duoc.baraltosdechena.model;

public class Destilado extends Bebestible implements BebidaAlcoholica {

    public static final String[] CATEGORIAS = {"Pisco", "Ron", "Vodka", "Gin", "Whisky", "Tequila"};
    private static final int MARGEN_PORCENTAJE = 60;

    private double gradoAlcoholico;
    private String categoria;

    public Destilado(String codigo, String nombre, String marca, int volumenMl, int costoBase,
                     String estado, String rutProveedor, double gradoAlcoholico, String categoria) {
        super(codigo, nombre, marca, volumenMl, costoBase, estado, rutProveedor);
        setGradoAlcoholico(gradoAlcoholico);
        setCategoria(categoria);
    }

    @Override
    public double getGradoAlcoholico() {
        return gradoAlcoholico;
    }

    @Override
    public boolean esAltaGraduacion() {
        return gradoAlcoholico >= 35.0;
    }

    public void setGradoAlcoholico(double gradoAlcoholico) {
        if (gradoAlcoholico < 16.0 || gradoAlcoholico > 70.0) {
            throw new IllegalArgumentException("El grado alcoholico de un destilado debe estar entre 16.0 y 70.0");
        }
        this.gradoAlcoholico = gradoAlcoholico;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (!estaEnLista(categoria, CATEGORIAS)) {
            throw new IllegalArgumentException("La categoria debe ser Pisco, Ron, Vodka, Gin, Whisky o Tequila");
        }
        this.categoria = categoria;
    }

    @Override
    public String getTipo() {
        return "DESTILADO";
    }

    @Override
    public int calcularPrecioVenta() {
        return getCostoBase() + getCostoBase() * MARGEN_PORCENTAJE / 100;
    }
}
