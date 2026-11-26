package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Sancion;

import java.util.List;

public class ControladorEliminarSancion {

    @FXML private TableView<FilaSancionActiva> tablaActivas;
    @FXML private TableColumn<FilaSancionActiva, String> colId;
    @FXML private TableColumn<FilaSancionActiva, String> colMotivo;
    @FXML private TableColumn<FilaSancionActiva, String> colStrikes;
    @FXML private TableColumn<FilaSancionActiva, String> colEstado;

    @FXML private TextField txtIdSancion;
    @FXML private TextField txtCodigoEstudiante;
    @FXML private Label lblMensajeEstado;

    private final ObservableList<FilaSancionActiva> filas = FXCollections.observableArrayList();
    private ControladorSancion controladorSancion;

    public void setControladorSancion(ControladorSancion controladorSancion) {
        this.controladorSancion = controladorSancion;
        cargarSancionesActivas();
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().idSancion));
        colMotivo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().motivo));
        colStrikes.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().strikes));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().estado));

        tablaActivas.setItems(filas);
        tablaActivas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                lblMensajeEstado.setText(" ");
                txtIdSancion.setText(newVal.idSancion);
            }
        });
    }

    public void cargarSancionesActivas() {
        filas.clear();
        if (controladorSancion == null) return;

        List<Sancion> lista = controladorSancion.listarTodasLasSanciones();
        if (lista != null) {
            for (Sancion s : lista) {
                if (s.isActiva()) {
                    filas.add(new FilaSancionActiva(
                            s.getIdSancion(),
                            s.getMotivo(),
                            String.valueOf(s.getNumeroStrikes()),
                            "ACTIVA"
                    ));
                }
            }
        }
    }

    @FXML
    private void ejecutarQuitarSancion() {
        if (controladorSancion == null) {
            lblMensajeEstado.setText("Error: ControladorSancion no inyectado.");
            lblMensajeEstado.setStyle("-fx-font-weight: bold; -fx-text-fill: #B91C1C;");
            return;
        }

        String idSancion = txtIdSancion.getText().trim();
        String codigo = txtCodigoEstudiante.getText().trim();

        String respuesta = controladorSancion.quitarSancionManualmente(idSancion, codigo);

        if (respuesta != null && respuesta.startsWith("EXITO")) {
            txtIdSancion.clear();
            txtCodigoEstudiante.clear();
            cargarSancionesActivas();
            lblMensajeEstado.setText(respuesta);
            lblMensajeEstado.setStyle("-fx-font-weight: bold; -fx-text-fill: #16803C;");
        } else {
            lblMensajeEstado.setText(respuesta != null ? respuesta : "No se pudo quitar la sanción.");
            lblMensajeEstado.setStyle("-fx-font-weight: bold; -fx-text-fill: #B91C1C;");
        }
    }

    public static class FilaSancionActiva {
        private final String idSancion;
        private final String motivo;
        private final String strikes;
        private final String estado;

        public FilaSancionActiva(String idSancion, String motivo, String strikes, String estado) {
            this.idSancion = idSancion;
            this.motivo = motivo;
            this.strikes = strikes;
            this.estado = estado;
        }
    }
}