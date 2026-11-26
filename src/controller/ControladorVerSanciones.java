package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Sancion;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ControladorVerSanciones {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TableView<FilaSancion> tablaSanciones;
    @FXML private TableColumn<FilaSancion, String> colId;
    @FXML private TableColumn<FilaSancion, String> colFechaInicio;
    @FXML private TableColumn<FilaSancion, String> colFechaFin;
    @FXML private TableColumn<FilaSancion, String> colMotivo;
    @FXML private TableColumn<FilaSancion, String> colStrikes;
    @FXML private TableColumn<FilaSancion, String> colEstado;
    @FXML private Label lblTotalSanciones;

    private final ObservableList<FilaSancion> filas = FXCollections.observableArrayList();
    private ControladorSancion controladorSancion;

    public void setControladorSancion(ControladorSancion controladorSancion) {
        this.controladorSancion = controladorSancion;
        cargarTablaSanciones();
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().idSancion));
        colFechaInicio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().fechaInicio));
        colFechaFin.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().fechaFin));
        colMotivo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().motivo));
        colStrikes.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().strikes));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().estado));

        tablaSanciones.setItems(filas);
    }

    @FXML
    public void cargarTablaSanciones() {
        filas.clear();
        if (controladorSancion == null) {
            lblTotalSanciones.setText("Mostrando 0 sanción(es).");
            return;
        }

        List<Sancion> lista = controladorSancion.listarTodasLasSanciones();
        int contador = 0;

        if (lista != null) {
            for (Sancion s : lista) {
                filas.add(new FilaSancion(
                        s.getIdSancion(),
                        s.getFechaInicio() != null ? s.getFechaInicio().format(FORMATO) : "-",
                        s.getFechaFin() != null ? s.getFechaFin().format(FORMATO) : "-",
                        s.getMotivo(),
                        String.valueOf(s.getNumeroStrikes()),
                        s.isActiva() ? "ACTIVA" : "INACTIVA"
                ));
                contador++;
            }
        }

        lblTotalSanciones.setText("Mostrando " + contador + " sanción(es).");
    }

    public static class FilaSancion {
        private final String idSancion;
        private final String fechaInicio;
        private final String fechaFin;
        private final String motivo;
        private final String strikes;
        private final String estado;

        public FilaSancion(String idSancion, String fechaInicio, String fechaFin,
                           String motivo, String strikes, String estado) {
            this.idSancion = idSancion;
            this.fechaInicio = fechaInicio;
            this.fechaFin = fechaFin;
            this.motivo = motivo;
            this.strikes = strikes;
            this.estado = estado;
        }
    }
}