package cl.duoc.baraltosdechena.model;

public class Cerveza extends Bebestible implements BebidaAlcoholica {

    public static final String[] FORMATOS = {"Lata", "Botella", "Barril"};
    private static final int MARGEN_PORCENTAJE = 50;

    private double gradoAlcoholico;
    private String formato;

    public Cerveza(String codigo, String nombre, String marca, int volumenMl, int costoBase,
                   String estado, String rutProveedor, double gradoAlcoholico, String formato) {
        super(codigo, nombre, marca, volumenMl, costoBase, estado, rutProveedor);
        setGradoAlcoholico(gradoAlcoholico);
        setFormato(formato);
    }

    @Override
    public double getGradoAlcoholico() {
        return gradoAlcoholico;
    }

    @Override
    public boolean esAltaGraduacion() {
        return gradoAlcoholico >= 6.0;
    }

    public void setGradoAlcoholico(double gradoAlcoholico) {
        if (gradoAlcoholico < 0.0 || gradoAlcoholico > 15.0) {
            throw new IllegalArgumentException("El grado alcoholico de una cerveza debe estar entre 0.0 y 15.0");
        }
        this.gradoAlcoholico = gradoAlcoholico;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        if (!estaEnLista(formato, FORMATOS)) {
            throw new IllegalArgumentException("El formato debe ser Lata, Botella o Barril");
        }
        this.formato = formato;
    }

    @Override
    public String getTipo() {
        return "CERVEZA";
    }

    @Override
    public int calcularPrecioVenta() {
        return getCostoBase() + getCostoBase() * MARGEN_PORCENTAJE / 100;
    }
}
