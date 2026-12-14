package cl.duoc.baraltosdechena;

import cl.duoc.baraltosdechena.conexion.InicializadorBD;
import cl.duoc.baraltosdechena.controller.PrincipalController;
import cl.duoc.baraltosdechena.dao.BebestibleDAO;
import cl.duoc.baraltosdechena.dao.ProveedorDAO;
import cl.duoc.baraltosdechena.repository.InventarioRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        try {
            InicializadorBD.inicializar();
        } catch (SQLException e) {
            mostrarErrorInicio(
                    "No se pudo conectar o inicializar la base de datos MySQL.\n"
                    + "Verifique que el servidor MySQL 8 este en ejecucion y revise los datos en ConexionBD.\n\n"
                    + "Detalle: " + e.getMessage());
            return;
        }

        InventarioRepository repository = new InventarioRepository(new ProveedorDAO(), new BebestibleDAO());

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/baraltosdechena/vista-principal.fxml"));
            Parent raiz = loader.load();

            PrincipalController controller = loader.getController();
            controller.setRepository(repository);

            Scene escena = new Scene(raiz);
            URL rutaCss = getClass().getResource("/cl/duoc/baraltosdechena/estilos.css");
            if (rutaCss != null) {
                escena.getStylesheets().add(rutaCss.toExternalForm());
            }

            stage.setTitle("Bar Altos de Chena - Inventario");
            stage.setScene(escena);
            stage.setMinWidth(920.0);
            stage.setMinHeight(580.0);
            stage.show();
        } catch (IOException e) {
            mostrarErrorInicio("No se pudo cargar la interfaz principal: " + e.getMessage());
        }
    }

    private void mostrarErrorInicio(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error al iniciar la aplicacion");
        alerta.setHeaderText("No se pudo iniciar Bar Altos de Chena");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
