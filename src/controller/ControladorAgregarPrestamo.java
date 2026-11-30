package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Popup;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ControladorAgregarPrestamo {

    private ControladorPrestamo controladorPrestamo;
    private final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Popup popupSugerencias = new Popup();
    private final ListView<String> listaSugerencias = new ListView<>();
    private final ObservableList<String> opcionesEquipos = FXCollections.observableArrayList();
    private boolean actualizandoTextoDesdePopup = false;

    @FXML private TextField txtCodigoFormato;
    @FXML private ComboBox<String> cmbTipoSolicitante;
    @FXML private TextField txtCodigoSolicitante;
    @FXML private Label lblDatosSolicitante;

    @FXML private TextField txtCodigoEquipo;
    @FXML private Label lblEstadoEquipo;
    @FXML private ListView<String> listaEquipos;

    @FXML private TextField txtDestino;
    @FXML private TextField txtFechaEjecucion;
    @FXML private TextField txtFechaDevolucion;
    @FXML private Label lblEstadoFechas;

    @FXML private TextField txtDocenteResponsable;
    @FXML private Label lblEstadoDocente;

    @FXML private TextField txtFuncionarioEntrega;
    @FXML private TextArea txtObservaciones;

    @FXML private Label lblMensajeGeneral;

    public void setControladorPrestamo(ControladorPrestamo controladorPrestamo) {
        this.controladorPrestamo = controladorPrestamo;
        cargarOpcionesEquipos();
    }

    public void cargarOpcionesEquipos() {
        opcionesEquipos.clear();
        if (controladorPrestamo != null) {
            opcionesEquipos.addAll(controladorPrestamo.obtenerOpcionesEquipos());
        }
    }

    @FXML
    public void initialize() {
        cmbTipoSolicitante.getItems().addAll("ESTUDIANTE", "DOCENTE", "FUNCIONARIO");
        cmbTipoSolicitante.getSelectionModel().selectFirst();

        txtDocenteResponsable.focusedProperty().addListener((obs, teniaFoco, tieneFoco) -> {
            if (!tieneFoco) {
                verificarDocenteResponsable();
            }
        });

        configurarAutocompletadoEquipos();
    }

    private void configurarAutocompletadoEquipos() {
        popupSugerencias.setAutoHide(true);
        popupSugerencias.setHideOnEscape(true);
        listaSugerencias.setPrefHeight(140);
        popupSugerencias.getContent().add(listaSugerencias);

        txtCodigoEquipo.textProperty().addListener((obs, oldVal, newVal) -> {
            if (actualizandoTextoDesdePopup) {
                return;
            }
            if (opcionesEquipos.isEmpty() && controladorPrestamo != null) {
                cargarOpcionesEquipos();
            }

            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            if (filtro.isEmpty()) {
                popupSugerencias.hide();
                return;
            }

            List<String> filtradas = opcionesEquipos.stream()
                    .filter(op -> op.toLowerCase().contains(filtro))
                    .collect(Collectors.toList());

            if (filtradas.isEmpty()) {
                popupSugerencias.hide();
                return;
            }

            listaSugerencias.getItems().setAll(filtradas);
            listaSugerencias.getSelectionModel().selectFirst();
            mostrarPopupDebajo();
        });

        txtCodigoEquipo.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.DOWN && popupSugerencias.isShowing()) {
                event.consume();
                int siguiente = listaSugerencias.getSelectionModel().getSelectedIndex() + 1;
                if (siguiente < listaSugerencias.getItems().size()) {
                    listaSugerencias.getSelectionModel().select(siguiente);
                    listaSugerencias.scrollTo(siguiente);
                }
            } else if (event.getCode() == KeyCode.UP && popupSugerencias.isShowing()) {
                event.consume();
                int anterior = listaSugerencias.getSelectionModel().getSelectedIndex() - 1;
                if (anterior >= 0) {
                    listaSugerencias.getSelectionModel().select(anterior);
                    listaSugerencias.scrollTo(anterior);
                }
            } else if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                if (popupSugerencias.isShowing() && listaSugerencias.getSelectionModel().getSelectedItem() != null) {
                    aplicarSugerenciaSeleccionada();
                } else {
                    agregarEquipoALista();
                }
            } else if (event.getCode() == KeyCode.ESCAPE && popupSugerencias.isShowing()) {
                event.consume();
                popupSugerencias.hide();
            }
        });

        listaSugerencias.setOnMouseClicked(event -> {
            if (listaSugerencias.getSelectionModel().getSelectedItem() != null) {
                aplicarSugerenciaSeleccionada();
            }
        });

        txtCodigoEquipo.focusedProperty().addListener((obs, teniaFoco, tieneFoco) -> {
            if (!tieneFoco && !listaSugerencias.isFocused()) {
                popupSugerencias.hide();
            }
        });
    }

    private void mostrarPopupDebajo() {
        Bounds bounds = txtCodigoEquipo.localToScreen(txtCodigoEquipo.getBoundsInLocal());
        if (bounds == null) {
            return;
        }
        listaSugerencias.setPrefWidth(Math.max(bounds.getWidth(), 240));
        if (!popupSugerencias.isShowing()) {
            popupSugerencias.show(txtCodigoEquipo, bounds.getMinX(), bounds.getMaxY() + 2);
        } else {
            popupSugerencias.setX(bounds.getMinX());
            popupSugerencias.setY(bounds.getMaxY() + 2);
        }
    }

    private void aplicarSugerenciaSeleccionada() {
        String seleccionada = listaSugerencias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        String codigo = seleccionada.contains(" - ")
                ? seleccionada.split(" - ")[0].trim()
                : seleccionada.trim();

        actualizandoTextoDesdePopup = true;
        txtCodigoEquipo.setText(codigo);
        txtCodigoEquipo.positionCaret(codigo.length());
        actualizandoTextoDesdePopup = false;

        popupSugerencias.hide();
        agregarEquipoALista();
    }

    @FXML
    private void verificarSolicitante() {
        String tipo = cmbTipoSolicitante.getValue();
        String codigo = txtCodigoSolicitante.getText().trim();

        if (codigo.isEmpty()) {
            mostrarComentario(lblDatosSolicitante, "Error: Ingrese un código primero.", false);
            return;
        }

        Map<String, String> datos = controladorPrestamo.buscarDatosSolicitante(tipo, codigo);
        if (datos == null || datos.isEmpty()) {
            mostrarComentario(lblDatosSolicitante, "El " + tipo.toLowerCase() + " con código '" + codigo + "' no existe en el sistema.", false);
        } else {
            mostrarComentario(lblDatosSolicitante, "Encontrado: " + datos.get("nombreCompleto") + " | Doc: " + datos.get("documentoIdentidad"), true);
        }
    }

    private void verificarDocenteResponsable() {
        String codigoDoc = txtDocenteResponsable.getText().trim();
        if (codigoDoc.isEmpty()) {
            lblEstadoDocente.setText("");
            return;
        }

        Map<String, String> datos = controladorPrestamo.buscarDatosSolicitante("DOCENTE", codigoDoc);
        if (datos == null || datos.isEmpty()) {
            mostrarComentario(lblEstadoDocente, "El docente con código '" + codigoDoc + "' no existe en el sistema.", false);
        } else {
            mostrarComentario(lblEstadoDocente, "Docente verificado: " + datos.get("nombreCompleto"), true);
        }
    }

    @FXML
    private void agregarEquipoALista() {
        String cod = txtCodigoEquipo.getText().trim();
        if (cod.isEmpty()) {
            mostrarComentario(lblEstadoEquipo, "Ingrese el código del equipo.", false);
            return;
        }
        if (listaEquipos.getItems().contains(cod)) {
            mostrarComentario(lblEstadoEquipo, "El equipo '" + cod + "' ya está en la lista.", false);
            return;
        }

        listaEquipos.getItems().add(cod);
        actualizandoTextoDesdePopup = true;
        txtCodigoEquipo.clear();
        actualizandoTextoDesdePopup = false;
        popupSugerencias.hide();
        txtCodigoEquipo.requestFocus();
        mostrarComentario(lblEstadoEquipo, "Equipo '" + cod + "' agregado a la lista.", true);
    }

    @FXML
    private void quitarEquipoDeLista() {
        int idx = listaEquipos.getSelectionModel().getSelectedIndex();
        if (idx != -1) {
            String eliminado = listaEquipos.getItems().remove(idx);
            mostrarComentario(lblEstadoEquipo, "Equipo '" + eliminado + "' quitado de la lista.", true);
        } else {
            mostrarComentario(lblEstadoEquipo, "Seleccione un equipo de la lista para quitar.", false);
        }
    }

    @FXML
    private void guardarPrestamo() {
        lblEstadoFechas.setText("");
        lblMensajeGeneral.setText("");

        String codigoFormato = txtCodigoFormato.getText().trim();
        String tipoSolicitante = cmbTipoSolicitante.getValue();
        String codigoSolicitante = txtCodigoSolicitante.getText().trim();
        String destino = txtDestino.getText().trim();
        String docenteResp = txtDocenteResponsable.getText().trim();
        String funcionarioEnt = txtFuncionarioEntrega.getText().trim();
        String observaciones = txtObservaciones.getText().trim();
        List<String> codigosEquipos = new ArrayList<>(listaEquipos.getItems());

        LocalDateTime fechaInicio;
        LocalDateTime fechaFin;
        try {
            fechaInicio = LocalDateTime.parse(txtFechaEjecucion.getText().trim(), FORMATO_FECHA);
            fechaFin = LocalDateTime.parse(txtFechaDevolucion.getText().trim(), FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            mostrarComentario(lblEstadoFechas, "Formato de fecha inválido. Use: yyyy-MM-dd HH:mm", false);
            return;
        }

        String respuesta = controladorPrestamo.registrarPrestamo(
                codigoFormato,
                tipoSolicitante,
                codigoSolicitante,
                codigosEquipos,
                destino,
                fechaInicio,
                fechaFin,
                docenteResp,
                funcionarioEnt,
                observaciones
        );

        boolean exito = respuesta.startsWith("EXITO");
        if (exito) {
            limpiarCampos();
        }
        mostrarComentario(lblMensajeGeneral, respuesta, exito);
    }

    @FXML
    private void limpiarCampos() {
        txtCodigoFormato.clear();
        txtCodigoSolicitante.clear();
        lblDatosSolicitante.setText("");

        actualizandoTextoDesdePopup = true;
        txtCodigoEquipo.clear();
        actualizandoTextoDesdePopup = false;
        popupSugerencias.hide();
        lblEstadoEquipo.setText("");
        listaEquipos.getItems().clear();

        txtDestino.clear();
        txtFechaEjecucion.clear();
        txtFechaDevolucion.clear();
        lblEstadoFechas.setText("");

        txtDocenteResponsable.clear();
        lblEstadoDocente.setText("");

        txtFuncionarioEntrega.clear();
        txtObservaciones.clear();
        lblMensajeGeneral.setText("");
    }

    private void mostrarComentario(Label etiqueta, String mensaje, boolean esValido) {
        etiqueta.setText(mensaje);
        String color = esValido ? "#16803c" : "#b91c1c";
        etiqueta.setStyle("-fx-font-style: italic; -fx-font-size: 12px; -fx-text-fill: " + color + ";");
    }
}