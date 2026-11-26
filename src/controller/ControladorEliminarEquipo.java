package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Recurso;

import java.util.List;

public class ControladorEliminarEquipo {

    @FXML private TextField txtCodigoEquipo;
    @FXML private Label lblMensajeAccion;

    @FXML private TableView<FilaEquipo> tablaEquipos;
    @FXML private TableColumn<FilaEquipo, String> colCodigo;
    @FXML private TableColumn<FilaEquipo, String> colDescripcion;
    @FXML private TableColumn<FilaEquipo, String> colMarca;
    @FXML private TableColumn<FilaEquipo, String> colCategoria;
    @FXML private TableColumn<FilaEquipo, String> colEstado;
    @FXML private TableColumn<FilaEquipo, String> colAval;

    @FXML private Label lblEstado;

    private final ObservableList<FilaEquipo> filas = FXCollections.observableArrayList();
    private ControladorRecurso controladorRecurso;

    public void setControladorRecurso(ControladorRecurso controladorRecurso) {
        this.controladorRecurso = controladorRecurso;
        cargarTablaEquipos();
    }

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().codigo));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().descripcion));
        colMarca.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().marca));
        colCategoria.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().categoria));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().estado));
        colAval.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().aval));

        tablaEquipos.setItems(filas);
        tablaEquipos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtCodigoEquipo.setText(newVal.codigo);
                mostrarComentario("Equipo '" + newVal.codigo + "' seleccionado para eliminar.", "#5A5A5A");
            }
        });
    }

    @FXML
    private void actualizarVista() {
        cargarTablaEquipos();
        mostrarComentario("Lista de equipos actualizada.", "#5A5A5A");
    }

    public void cargarTablaEquipos() {
        filas.clear();
        if (controladorRecurso == null) {
            lblEstado.setText("Total de equipos en inventario: 0");
            return;
        }

        List<Recurso> lista = controladorRecurso.listarTodos();
        if (lista != null) {
            for (Recurso r : lista) {
                String estado = (r.getEstadoRecurso() != null) ? r.getEstadoRecurso().name() : "-";
                String aval = r.isRequiereAutorizacionDocente() ? "Sí" : "No";
                filas.add(new FilaEquipo(
                        r.getCodigoEquipo(),
                        r.getDescripcion(),
                        r.getMarca(),
                        r.getCategoria(),
                        estado,
                        aval
                ));
            }
            lblEstado.setText("Total de equipos en inventario: " + lista.size());
        } else {
            lblEstado.setText("Total de equipos en inventario: 0");
        }
    }

    @FXML
    private void ejecutarEliminacion() {
        if (controladorRecurso == null) {
            mostrarComentario("Error: ControladorRecurso no inyectado.", "#B91C1C");
            return;
        }

        String codigo = txtCodigoEquipo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarComentario("Seleccione un equipo de la tabla o escriba su código para eliminar.", "#B91C1C");
            txtCodigoEquipo.requestFocus();
            return;
        }

        String respuesta = controladorRecurso.eliminarRecurso(codigo);
        if (respuesta != null && respuesta.startsWith("EXITO")) {
            txtCodigoEquipo.clear();
            cargarTablaEquipos();
            mostrarComentario(respuesta, "#16803C");
        } else {
            mostrarComentario(respuesta != null ? respuesta : "No se pudo eliminar el equipo.", "#B91C1C");
        }
    }

    private void mostrarComentario(String mensaje, String colorHex) {
        lblMensajeAccion.setText(mensaje);
        lblMensajeAccion.setStyle("-fx-text-fill: " + colorHex + ";");
    }

    public static class FilaEquipo {
        private final String codigo;
        private final String descripcion;
        private final String marca;
        private final String categoria;
        private final String estado;
        private final String aval;

        public FilaEquipo(String codigo, String descripcion, String marca, String categoria, String estado, String aval) {
            this.codigo = codigo;
            this.descripcion = descripcion;
            this.marca = marca;
            this.categoria = categoria;
            this.estado = estado;
            this.aval = aval;
        }
    }
}