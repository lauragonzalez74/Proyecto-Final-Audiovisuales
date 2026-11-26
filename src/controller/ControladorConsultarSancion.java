package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ControladorConsultarSancion {

    @FXML private TextField txtCodigoEstudiante;
    @FXML private Label lblResultado;

    private ControladorSancion controladorSancion;

    public void setControladorSancion(ControladorSancion controladorSancion) {
        this.controladorSancion = controladorSancion;
    }

    @FXML
    private void consultarEstado() {
        if (controladorSancion == null) {
            lblResultado.setText("Error: ControladorSancion no inyectado.");
            lblResultado.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #B41E1E;");
            return;
        }

        String codigo = txtCodigoEstudiante.getText().trim();
        String respuesta = controladorSancion.verificarEstadoSancionEstudiante(codigo);

        lblResultado.setText(respuesta != null ? respuesta : "Sin respuesta.");

        if (respuesta != null && respuesta.startsWith("SANCIONADO")) {
            lblResultado.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #B41E1E;");
        } else if (respuesta != null && respuesta.startsWith("HABILITADO")) {
            lblResultado.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #19782D;");
        } else {
            lblResultado.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #B4640A;");
        }
    }
}