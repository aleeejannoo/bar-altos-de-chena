package cl.duoc.baraltosdechena.model;

public class Proveedor {

    private String rut;
    private String razonSocial;
    private String telefono;
    private String correo;

    public Proveedor(String rut, String razonSocial, String telefono, String correo) {
        setRut(rut);
        setRazonSocial(razonSocial);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (!esRutValido(rut)) {
            throw new IllegalArgumentException("El RUT no es valido. Use el formato 12345678-9 con digito verificador correcto");
        }
        this.rut = normalizarRut(rut);
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.trim().isEmpty()) {
            throw new IllegalArgumentException("La razon social no puede estar vacia");
        }
        this.razonSocial = razonSocial.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El telefono debe tener exactamente 9 digitos numericos");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("El correo no tiene un formato valido. Ejemplo: contacto@empresa.cl");
        }
        this.correo = correo.trim();
    }

    public static String normalizarRut(String rut) {
        if (rut == null) {
            return null;
        }
        return rut.trim().replace(".", "").toUpperCase();
    }

    public static boolean esRutValido(String rut) {
        String limpio = normalizarRut(rut);
        if (limpio == null || !limpio.matches("\\d{7,8}-[0-9K]")) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 2);
        char dv = limpio.charAt(limpio.length() - 1);
        return dv == calcularDigitoVerificador(cuerpo);
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            int digito = cuerpo.charAt(i) - '0';
            suma = suma + digito * multiplicador;
            multiplicador++;
            if (multiplicador > 7) {
                multiplicador = 2;
            }
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Proveedor otro = (Proveedor) o;
        return rut.equals(otro.rut);
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }

    @Override
    public String toString() {
        return razonSocial + " (" + rut + ")";
    }
}
