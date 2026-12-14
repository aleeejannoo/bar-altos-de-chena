package cl.duoc.baraltosdechena.controller;

import cl.duoc.baraltosdechena.model.Bebestible;
import cl.duoc.baraltosdechena.model.BebidaAlcoholica;
import cl.duoc.baraltosdechena.model.Proveedor;
import cl.duoc.baraltosdechena.repository.InventarioRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class PrincipalController {

    @FXML
    private Label lblTotalBebestibles;

    @FXML
    private Label lblTotalPrecioVenta;

    @FXML
    private Label lblResumenSeleccion;

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnNuevo;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private TableView<Bebestible> tablaBebestibles;

    @FXML
    private TableColumn<Bebestible, String> colCodigo;

    @FXML
    private TableColumn<Bebestible, String> colTipo;

    @FXML
    private TableColumn<Bebestible, String> colNombre;

    @FXML
    private TableColumn<Bebestible, String> colMarca;

    @FXML
    private TableColumn<Bebestible, String> colProveedor;

    @FXML
    private TableColumn<Bebestible, String> colEstado;

    @FXML
    private TableColumn<Bebestible, String> colPrecioVenta;

    private InventarioRepository repository;
    private ObservableList<Bebestible> listaCompleta;
    private ObservableList<Bebestible> listaMostrada;

    @FXML
    public void initialize() {
        listaCompleta = FXCollections.observableArrayList();
        listaMostrada = FXCollections.observableArrayList();

        configurarColumnas();
        tablaBebestibles.setItems(listaMostrada);
        tablaBebestibles.setPlaceholder(new Label("No hay bebestibles para mostrar."));
        tablaBebestibles.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        txtBuscar.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String anterior, String nuevo) {
                aplicarFiltro(nuevo);
            }
        });

        tablaBebestibles.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Bebestible>() {
            @Override
            public void changed(ObservableValue<? extends Bebestible> obs, Bebestible anterior, Bebestible nuevo) {
                mostrarResumen(nuevo);
            }
        });
    }

    public void setRepository(InventarioRepository repository) {
        this.repository = repository;
        recargarDatos();
    }

    @FXML
    private void onNuevoBebestible() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarSeleccionado() {
        Bebestible seleccionado = tablaBebestibles.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione un bebestible de la tabla para editar.");
            return;
        }
        if ("Agotado".equals(seleccionado.getEstado())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Edicion no permitida",
                    "No se puede editar un bebestible en estado Agotado.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarSeleccionado() {
        Bebestible seleccionado = tablaBebestibles.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione un bebestible de la tabla para eliminar.");
            return;
        }
        if ("Agotado".equals(seleccionado.getEstado())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Eliminacion no permitida",
                    "No se puede eliminar un bebestible en estado Agotado.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminacion");
        confirmacion.setHeaderText("Eliminar bebestible " + seleccionado.getCodigo());
        confirmacion.setContentText("Esta seguro de eliminar \"" + seleccionado.getNombre() + "\" ("
                + seleccionado.getMarca() + ")?");
        confirmacion.showAndWait();

        ButtonType respuesta = confirmacion.getResult();
        if (respuesta != ButtonType.OK) {
            return;
        }

        try {
            boolean eliminado = repository.eliminarBebestible(seleccionado.getCodigo());
            if (eliminado) {
                recargarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Bebestible eliminado",
                        "El bebestible " + seleccionado.getCodigo() + " fue eliminado correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "No eliminado", "No se pudo eliminar el bebestible seleccionado.");
            }
        } catch (IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operacion no permitida", e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos invalidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo eliminar el bebestible: " + e.getMessage());
        }
    }

    private void abrirFormulario(Bebestible bebestibleEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/baraltosdechena/vista-formulario.fxml"));
            Parent raiz = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, bebestibleEditar);

            Scene escena = new Scene(raiz);
            controller.aplicarEstilos(escena);

            Stage ventana = new Stage();
            if (bebestibleEditar == null) {
                ventana.setTitle("Nuevo bebestible - Bar Altos de Chena");
            } else {
                ventana.setTitle("Editar bebestible " + bebestibleEditar.getCodigo() + " - Bar Altos de Chena");
            }
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.initOwner(tablaBebestibles.getScene().getWindow());
            ventana.setScene(escena);
            ventana.setMinWidth(580.0);
            ventana.setMinHeight(540.0);
            ventana.showAndWait();

            if (controller.isGuardado()) {
                recargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir formulario",
                    "No se pudo cargar la ventana de formulario: " + e.getMessage());
        }
    }

    private void recargarDatos() {
        if (repository == null) {
            return;
        }
        try {
            List<Bebestible> bebestibles = repository.listarBebestibles();
            listaCompleta.setAll(bebestibles);
            aplicarFiltro(txtBuscar.getText());
            actualizarIndicadores();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo cargar el inventario: " + e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        listaMostrada.clear();
        if (texto == null || texto.trim().isEmpty()) {
            listaMostrada.addAll(listaCompleta);
            return;
        }

        String termino = texto.trim().toLowerCase();
        String terminoSinPuntos = termino.replace(".", "");

        for (Bebestible b : listaCompleta) {
            boolean coincideCodigo = b.getCodigo().toLowerCase().contains(termino);
            boolean coincideRut = b.getRutProveedor().toLowerCase().contains(terminoSinPuntos);
            boolean coincideProveedor = false;
            Proveedor proveedor = b.getProveedor();
            if (proveedor != null) {
                coincideProveedor = proveedor.getRazonSocial().toLowerCase().contains(termino);
            }

            if (coincideCodigo || coincideRut || coincideProveedor) {
                listaMostrada.add(b);
            }
        }
    }

    private void actualizarIndicadores() {
        try {
            int totalCantidad = repository.contarBebestibles();
            int totalPrecioVenta = repository.calcularTotalPrecioVenta();
            lblTotalBebestibles.setText(String.valueOf(totalCantidad));
            lblTotalPrecioVenta.setText(formatearPesos(totalPrecioVenta));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de indicadores",
                    "No se pudieron actualizar los indicadores: " + e.getMessage());
        }
    }

    private void mostrarResumen(Bebestible b) {
        if (b == null) {
            lblResumenSeleccion.setText("Seleccione un bebestible de la tabla");
            return;
        }

        String texto = b.getCodigo() + " - Precio con 10% de descuento: "
                + formatearPesos(b.calcularPrecioVenta(10));

        if (b instanceof BebidaAlcoholica) {
            BebidaAlcoholica alcoholica = (BebidaAlcoholica) b;
            if (alcoholica.esAltaGraduacion()) {
                texto = texto + "\nAlta graduacion (" + alcoholica.getGradoAlcoholico() + " grados)";
            } else {
                texto = texto + "\nGraduacion normal (" + alcoholica.getGradoAlcoholico() + " grados)";
            }
        } else {
            texto = texto + "\nSin alcohol";
        }

        lblResumenSeleccion.setText(texto);
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<Bebestible, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(TableColumn.CellDataFeatures<Bebestible, String> dato) {
                        return new SimpleStringProperty(dato.getValue().getCodigo());
                    }
                });

        colTipo.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<Bebestible, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(TableColumn.CellDataFeatures<Bebestible, String> dato) {
                        return new SimpleStringProperty(formatearTipo(dato.getValue().getTipo()));
                    }
                });

        colNombre.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<Bebestible, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(TableColumn.CellDataFeatures<Bebestible, String> dato) {
                        return new SimpleStringProperty(dato.getValue().getNombre());
                    }
                });

        colMarca.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<Bebestible, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(TableColumn.CellDataFeatures<Bebestible, String> dato) {
                        return new SimpleStringProperty(dato.getValue().getMarca());
                    }
                });

        colProveedor.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<Bebestible, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(TableColumn.CellDataFeatures<Bebestible, String> dato) {
                        Bebestible b = dato.getValue();
                        Proveedor p = b.getProveedor();
                        if (p != null) {
                            return new SimpleStringProperty(p.toString());
                        }
                        return new SimpleStringProperty(b.getRutProveedor());
                    }
                });

        colEstado.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<Bebestible, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(TableColumn.CellDataFeatures<Bebestible, String> dato) {
                        return new SimpleStringProperty(dato.getValue().getEstado());
                    }
                });

        colPrecioVenta.setCellValueFactory(
                new Callback<TableColumn.CellDataFeatures<Bebestible, String>, ObservableValue<String>>() {
                    @Override
                    public ObservableValue<String> call(TableColumn.CellDataFeatures<Bebestible, String> dato) {
                        int precio = dato.getValue().calcularPrecioVenta();
                        return new SimpleStringProperty(formatearPesos(precio));
                    }
                });
    }

    private String formatearTipo(String tipo) {
        if ("DESTILADO".equals(tipo)) {
            return "Destilado";
        }
        if ("CERVEZA".equals(tipo)) {
            return "Cerveza";
        }
        if ("BEBIDA_SIN_ALCOHOL".equals(tipo)) {
            return "Bebida sin alcohol";
        }
        return tipo;
    }

    private String formatearPesos(int monto) {
        NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        return "$" + formato.format(monto);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
