package cl.duoc.baraltosdechena.controller;

import cl.duoc.baraltosdechena.model.Bebestible;
import cl.duoc.baraltosdechena.model.BebidaSinAlcohol;
import cl.duoc.baraltosdechena.model.Cerveza;
import cl.duoc.baraltosdechena.model.Destilado;
import cl.duoc.baraltosdechena.model.Proveedor;
import cl.duoc.baraltosdechena.repository.InventarioRepository;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;

public class FormularioController {

    private static final String TIPO_DESTILADO = "Destilado";
    private static final String TIPO_CERVEZA = "Cerveza";
    private static final String TIPO_SIN_ALCOHOL = "Bebida sin alcohol";

    @FXML
    private Label lblTituloFormulario;

    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtMarca;

    @FXML
    private TextField txtVolumenMl;

    @FXML
    private TextField txtCostoBase;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private ComboBox<Proveedor> cmbProveedor;

    @FXML
    private Button btnToggleNuevoProveedor;

    @FXML
    private VBox panelNuevoProveedor;

    @FXML
    private TextField txtProvRut;

    @FXML
    private TextField txtProvRazonSocial;

    @FXML
    private TextField txtProvTelefono;

    @FXML
    private TextField txtProvCorreo;

    @FXML
    private Button btnCancelarProveedor;

    @FXML
    private Button btnGuardarProveedor;

    @FXML
    private TextField txtGradoDestilado;

    @FXML
    private ComboBox<String> cmbCategoria;

    @FXML
    private TextField txtGradoCerveza;

    @FXML
    private ComboBox<String> cmbFormato;

    @FXML
    private ComboBox<String> cmbVariedad;

    @FXML
    private ComboBox<String> cmbEndulzante;

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnGuardar;

    private InventarioRepository repository;
    private Bebestible bebestibleEditar;
    private boolean guardado;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_DESTILADO, TIPO_CERVEZA, TIPO_SIN_ALCOHOL));
        cmbCategoria.setItems(FXCollections.observableArrayList(Destilado.CATEGORIAS));
        cmbFormato.setItems(FXCollections.observableArrayList(Cerveza.FORMATOS));
        cmbVariedad.setItems(FXCollections.observableArrayList(BebidaSinAlcohol.VARIEDADES));
        cmbEndulzante.setItems(FXCollections.observableArrayList(BebidaSinAlcohol.ENDULZANTES));

        cmbTipo.valueProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String anterior, String nuevo) {
                actualizarCamposPorTipo(nuevo);
            }
        });

        mostrarPanelNuevoProveedor(false);
    }

    public void aplicarEstilos(Scene escena) {
        URL rutaCss = getClass().getResource("/cl/duoc/baraltosdechena/estilos.css");
        if (rutaCss != null) {
            escena.getStylesheets().add(rutaCss.toExternalForm());
        }
    }

    public void inicializarDatos(InventarioRepository repository, Bebestible bebestibleEditar) {
        this.repository = repository;
        this.bebestibleEditar = bebestibleEditar;
        this.guardado = false;

        cargarProveedores(null);

        if (bebestibleEditar == null) {
            lblTituloFormulario.setText("Nuevo bebestible");
            cmbEstado.setItems(FXCollections.observableArrayList(Bebestible.ESTADO_POR_DEFECTO));
            cmbEstado.setValue(Bebestible.ESTADO_POR_DEFECTO);
            cmbEstado.setDisable(true);
            cmbTipo.setValue(TIPO_DESTILADO);
            actualizarCamposPorTipo(TIPO_DESTILADO);
        } else {
            cargarBebestibleParaEdicion(bebestibleEditar);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onToggleNuevoProveedor() {
        boolean estaVisible = panelNuevoProveedor.isVisible();
        mostrarPanelNuevoProveedor(!estaVisible);
    }

    @FXML
    private void onCancelarProveedor() {
        limpiarCamposProveedor();
        mostrarPanelNuevoProveedor(false);
    }

    @FXML
    private void onGuardarProveedor() {
        String rut = txtProvRut.getText();
        String razonSocial = txtProvRazonSocial.getText();
        String telefono = txtProvTelefono.getText();
        String correo = txtProvCorreo.getText();

        if (rut == null || rut.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingrese el RUT del proveedor.");
            return;
        }
        if (razonSocial == null || razonSocial.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingrese la razon social del proveedor.");
            return;
        }
        if (telefono == null || telefono.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingrese el telefono del proveedor (9 digitos).");
            return;
        }
        if (correo == null || correo.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingrese el correo electronico del proveedor.");
            return;
        }

        try {
            Proveedor nuevo = new Proveedor(rut, razonSocial, telefono, correo);
            repository.registrarProveedor(nuevo);
            cargarProveedores(nuevo.getRut());
            limpiarCamposProveedor();
            mostrarPanelNuevoProveedor(false);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Proveedor registrado",
                    "El proveedor " + nuevo.getRazonSocial() + " fue registrado y seleccionado.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos de proveedor invalidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo registrar el proveedor: " + e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        String codigo = txtCodigo.getText();
        String tipoSeleccionado = cmbTipo.getValue();
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        String textoVolumen = txtVolumenMl.getText();
        String textoCosto = txtCostoBase.getText();
        String estado = cmbEstado.getValue();
        Proveedor proveedor = cmbProveedor.getValue();

        if (codigo == null || codigo.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe ingresar el codigo (formato AAA-0000).");
            return;
        }
        if (tipoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe seleccionar el tipo de bebestible.");
            return;
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe ingresar el nombre del bebestible.");
            return;
        }
        if (marca == null || marca.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe ingresar la marca del bebestible.");
            return;
        }
        if (proveedor == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe seleccionar o registrar un proveedor.");
            return;
        }
        if (estado == null || estado.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe seleccionar el estado del bebestible.");
            return;
        }

        if (textoVolumen == null || textoVolumen.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "El campo Volumen (ml) es obligatorio.");
            return;
        }
        int volumenMl;
        try {
            volumenMl = Integer.parseInt(textoVolumen.trim());
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion",
                    "El campo Volumen (ml) debe ser un numero entero entre 200 y 50000.");
            return;
        }

        if (textoCosto == null || textoCosto.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "El campo Costo base es obligatorio.");
            return;
        }
        int costoBase;
        try {
            costoBase = Integer.parseInt(textoCosto.trim());
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion",
                    "El campo Costo base debe ser un numero entero entre 500 y 500000.");
            return;
        }

        try {
            Bebestible bebestible = construirBebestible(
                    tipoSeleccionado, codigo, nombre, marca, volumenMl, costoBase, estado, proveedor);
            if (bebestible == null) {
                return;
            }

            if (bebestibleEditar == null) {
                repository.registrarBebestible(bebestible);
            } else {
                repository.editarBebestible(bebestible);
            }

            guardado = true;
            cerrarVentana();
        } catch (IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operacion no permitida", e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos invalidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo guardar el bebestible: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private Bebestible construirBebestible(String tipoSeleccionado, String codigo, String nombre, String marca,
                                           int volumenMl, int costoBase, String estado, Proveedor proveedor) {
        Bebestible resultado;

        if (TIPO_DESTILADO.equals(tipoSeleccionado)) {
            double grado = leerDecimal(txtGradoDestilado.getText(), "Grado alcoholico de destilado",
                    "El campo Grado alcoholico de destilado debe ser un numero entre 16.0 y 70.0.");
            if (Double.isNaN(grado)) {
                return null;
            }
            String categoria = cmbCategoria.getValue();
            if (categoria == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe seleccionar la categoria del destilado.");
                return null;
            }
            resultado = new Destilado(codigo, nombre, marca, volumenMl, costoBase, estado,
                    proveedor.getRut(), grado, categoria);
        } else if (TIPO_CERVEZA.equals(tipoSeleccionado)) {
            double grado = leerDecimal(txtGradoCerveza.getText(), "Grado alcoholico de cerveza",
                    "El campo Grado alcoholico de cerveza debe ser un numero entre 0.0 y 15.0.");
            if (Double.isNaN(grado)) {
                return null;
            }
            String formato = cmbFormato.getValue();
            if (formato == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe seleccionar el formato de la cerveza.");
                return null;
            }
            resultado = new Cerveza(codigo, nombre, marca, volumenMl, costoBase, estado,
                    proveedor.getRut(), grado, formato);
        } else if (TIPO_SIN_ALCOHOL.equals(tipoSeleccionado)) {
            String variedad = cmbVariedad.getValue();
            if (variedad == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe seleccionar la variedad de la bebida.");
                return null;
            }
            String endulzante = cmbEndulzante.getValue();
            if (endulzante == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Debe seleccionar el tipo de endulzante.");
                return null;
            }
            resultado = new BebidaSinAlcohol(codigo, nombre, marca, volumenMl, costoBase, estado,
                    proveedor.getRut(), variedad, endulzante);
        } else {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "Tipo de bebestible no reconocido.");
            return null;
        }

        resultado.setProveedor(proveedor);
        return resultado;
    }

    private double leerDecimal(String texto, String nombreCampo, String mensajeError) {
        if (texto == null || texto.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", "El campo " + nombreCampo + " es obligatorio.");
            return Double.NaN;
        }
        double valor;
        try {
            valor = Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", mensajeError);
            return Double.NaN;
        }
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", mensajeError);
            return Double.NaN;
        }
        return valor;
    }

    private void cargarBebestibleParaEdicion(Bebestible b) {
        lblTituloFormulario.setText("Editar bebestible " + b.getCodigo());

        txtCodigo.setText(b.getCodigo());
        txtCodigo.setDisable(true);

        txtNombre.setText(b.getNombre());
        txtMarca.setText(b.getMarca());
        txtVolumenMl.setText(String.valueOf(b.getVolumenMl()));
        txtCostoBase.setText(String.valueOf(b.getCostoBase()));

        ObservableList<String> estadosPermitidos = FXCollections.observableArrayList();
        estadosPermitidos.add(b.getEstado());
        String siguienteEstado = Bebestible.obtenerSiguienteEstado(b.getEstado());
        if (siguienteEstado != null) {
            estadosPermitidos.add(siguienteEstado);
        }
        cmbEstado.setItems(estadosPermitidos);
        cmbEstado.setValue(b.getEstado());
        cmbEstado.setDisable(false);

        seleccionarProveedorPorRut(b.getRutProveedor());

        if (b instanceof Destilado) {
            Destilado d = (Destilado) b;
            cmbTipo.setValue(TIPO_DESTILADO);
            txtGradoDestilado.setText(String.valueOf(d.getGradoAlcoholico()));
            cmbCategoria.setValue(d.getCategoria());
            actualizarCamposPorTipo(TIPO_DESTILADO);
        } else if (b instanceof Cerveza) {
            Cerveza c = (Cerveza) b;
            cmbTipo.setValue(TIPO_CERVEZA);
            txtGradoCerveza.setText(String.valueOf(c.getGradoAlcoholico()));
            cmbFormato.setValue(c.getFormato());
            actualizarCamposPorTipo(TIPO_CERVEZA);
        } else if (b instanceof BebidaSinAlcohol) {
            BebidaSinAlcohol s = (BebidaSinAlcohol) b;
            cmbTipo.setValue(TIPO_SIN_ALCOHOL);
            cmbVariedad.setValue(s.getVariedad());
            cmbEndulzante.setValue(s.getEndulzante());
            actualizarCamposPorTipo(TIPO_SIN_ALCOHOL);
        }

        cmbTipo.setDisable(true);
    }

    private void actualizarCamposPorTipo(String tipoSeleccionado) {
        boolean esDestilado = TIPO_DESTILADO.equals(tipoSeleccionado);
        boolean esCerveza = TIPO_CERVEZA.equals(tipoSeleccionado);
        boolean esSinAlcohol = TIPO_SIN_ALCOHOL.equals(tipoSeleccionado);

        txtGradoDestilado.setDisable(!esDestilado);
        cmbCategoria.setDisable(!esDestilado);

        txtGradoCerveza.setDisable(!esCerveza);
        cmbFormato.setDisable(!esCerveza);

        cmbVariedad.setDisable(!esSinAlcohol);
        cmbEndulzante.setDisable(!esSinAlcohol);
    }

    private void cargarProveedores(String rutASeleccionar) {
        try {
            List<Proveedor> proveedores = repository.listarProveedores();
            cmbProveedor.setItems(FXCollections.observableArrayList(proveedores));
            if (rutASeleccionar != null) {
                seleccionarProveedorPorRut(rutASeleccionar);
            } else if (!proveedores.isEmpty()) {
                cmbProveedor.setValue(proveedores.get(0));
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudieron cargar los proveedores: " + e.getMessage());
        }
    }

    private void seleccionarProveedorPorRut(String rut) {
        ObservableList<Proveedor> items = cmbProveedor.getItems();
        for (Proveedor p : items) {
            if (p.getRut().equals(rut)) {
                cmbProveedor.setValue(p);
                return;
            }
        }
    }

    private void mostrarPanelNuevoProveedor(boolean visible) {
        panelNuevoProveedor.setVisible(visible);
        panelNuevoProveedor.setManaged(visible);
    }

    private void limpiarCamposProveedor() {
        txtProvRut.clear();
        txtProvRazonSocial.clear();
        txtProvTelefono.clear();
        txtProvCorreo.clear();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
