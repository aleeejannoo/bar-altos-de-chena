package cl.duoc.baraltosdechena;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label mensaje = new Label("Bar Altos de Chena");
        StackPane raiz = new StackPane(mensaje);
        Scene escena = new Scene(raiz, 400, 250);

        stage.setTitle("Bar Altos de Chena");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
