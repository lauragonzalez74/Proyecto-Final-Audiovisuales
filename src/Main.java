import controller.ControladorMenu;
import controller.ControladorMenuPrincipal;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        ControladorMenu controladorMenu = new ControladorMenu();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/view/MenuPrincipal.fxml"));
        Parent root = loader.load();

        ControladorMenuPrincipal ctrlMenuPrincipal = loader.getController();
        ctrlMenuPrincipal.setControladorMenu(controladorMenu);

        primaryStage.setTitle("Sistema De Gestión De Prestamo De Audiovisuales");
        primaryStage.setScene(new Scene(root));
        primaryStage.setMaximized(true);

        primaryStage.setOnCloseRequest(event -> {
            event.consume();
            controladorMenu.cerrarAplicacion();
            javafx.application.Platform.exit();
        });
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}