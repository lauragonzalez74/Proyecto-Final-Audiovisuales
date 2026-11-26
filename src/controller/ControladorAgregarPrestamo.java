package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ControladorAgregarPrestamo {

    private ControladorPrestamo controladorPrestamo;
    private final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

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
        txtCodigoEquipo.clear();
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

        txtCodigoEquipo.clear();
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