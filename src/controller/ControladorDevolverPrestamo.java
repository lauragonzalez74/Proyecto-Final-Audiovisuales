package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import model.Docente;
import model.Estudiante;
import model.FuncionarioSolicitante;
import model.Prestamo;
import model.Usuario;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

public class ControladorDevolverPrestamo {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TextField txtCodigoPrestamo;
    @FXML private Label lblEstadoBusqueda;

    @FXML private TextArea txtResumenPrestamo;
    @FXML private TextField txtDocFuncionarioRecibe;
    @FXML private ComboBox<String> cmbEstadoEntrega;
    @FXML private TextArea txtObservaciones;

    @FXML private Label lblMensajeDevolucion;
    @FXML private Button btnRegistrarDevolucion;

    private ControladorPrestamo controladorPrestamo;
    private Prestamo prestamoActual;

    public void setControladorPrestamo(ControladorPrestamo controladorPrestamo) {
        this.controladorPrestamo = controladorPrestamo;
    }

    @FXML
    public void initialize() {
        cmbEstadoEntrega.getItems().setAll(
                "Buen estado (Disponible)",
                "Con daños / Novedad (Mantenimiento)"
        );
        cmbEstadoEntrega.getSelectionModel().select(0);
        btnRegistrarDevolucion.setDisable(true);
    }

    @FXML
    private void buscarPrestamo() {
        lblMensajeDevolucion.setText(" ");
        if (controladorPrestamo == null) {
            mostrarComentario(lblEstadoBusqueda, "Error: ControladorPrestamo no inyectado.", "#B91C1C");
            return;
        }

        String codigo = txtCodigoPrestamo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarComentario(lblEstadoBusqueda, "Ingrese el código del préstamo a devolver.", "#B91C1C");
            txtCodigoPrestamo.requestFocus();
            return;
        }

        prestamoActual = controladorPrestamo.buscarPrestamo(codigo);
        if (prestamoActual == null) {
            mostrarComentario(lblEstadoBusqueda, "No se encontró ningún préstamo con el código '" + codigo + "'.", "#B91C1C");
            txtResumenPrestamo.setText("Busque un código de préstamo válido para visualizar sus datos.");
            btnRegistrarDevolucion.setDisable(true);
            return;
        }

        String solicitante = obtenerNombreSolicitante(prestamoActual.getUsuarioSolicitante());
        String equipos = (prestamoActual.getEquiposSolicitados() != null && !prestamoActual.getEquiposSolicitados().isEmpty())
                ? prestamoActual.getEquiposSolicitados().stream()
                .map(r -> r.getCodigoEquipo() + " - " + r.getDescripcion())
                .collect(Collectors.joining(", "))
                : "Sin equipos";
        String fechaInicio = (prestamoActual.getFechaEjecucion() != null)
                ? prestamoActual.getFechaEjecucion().format(FORMATO_FECHA) : "-";
        String fechaEsperada = (prestamoActual.getFechaDevolucionEsperada() != null)
                ? prestamoActual.getFechaDevolucionEsperada().format(FORMATO_FECHA) : "-";
        String estado = (prestamoActual.getEstadoPrestamo() != null)
                ? prestamoActual.getEstadoPrestamo().name() : "-";

        txtResumenPrestamo.setText(
                "Código: " + prestamoActual.getCodigoFormatoFisico() + "   |   Estado Actual: " + estado + "\n" +
                        "Solicitante: " + solicitante + "\n" +
                        "Equipos: " + equipos + "\n" +
                        "Destino: " + prestamoActual.getDestinoUbicacion() + "\n" +
                        "Inicio: " + fechaInicio + "   |   Devolución Esperada: " + fechaEsperada
        );

        boolean cerrado = "DEVUELTO".equalsIgnoreCase(estado) || "CANCELADO".equalsIgnoreCase(estado);
        btnRegistrarDevolucion.setDisable(cerrado);
        if (cerrado) {
            mostrarComentario(lblEstadoBusqueda, "Este préstamo ya se encuentra cerrado en estado " + estado + ".", "#B4640A");
        } else {
            mostrarComentario(lblEstadoBusqueda, "Préstamo activo encontrado. Complete los datos de recepción abajo.", "#16803C");
        }
    }

    @FXML
    private void confirmarDevolucion() {
        if (prestamoActual == null || controladorPrestamo == null) return;

        String docFuncionario = txtDocFuncionarioRecibe.getText().trim();
        String observaciones = txtObservaciones.getText().trim();
        boolean algunEquipoDanado = (cmbEstadoEntrega.getSelectionModel().getSelectedIndex() == 1);

        String respuesta = controladorPrestamo.registrarDevolucionEquipo(
                prestamoActual.getCodigoFormatoFisico(),
                docFuncionario,
                observaciones,
                algunEquipoDanado
        );

        if (respuesta != null && respuesta.startsWith("EXITO")) {
            limpiarFormulario();
            mostrarComentario(lblMensajeDevolucion, respuesta, "#16803C");
        } else {
            mostrarComentario(lblMensajeDevolucion, respuesta != null ? respuesta : "Error al registrar devolución.", "#B91C1C");
        }
    }

    @FXML
    private void limpiarFormulario() {
        prestamoActual = null;
        txtCodigoPrestamo.clear();
        lblEstadoBusqueda.setText(" ");
        txtResumenPrestamo.setText("Busque un código de préstamo para visualizar sus datos antes de registrar la devolución.");
        txtDocFuncionarioRecibe.clear();
        cmbEstadoEntrega.getSelectionModel().select(0);
        txtObservaciones.clear();
        lblMensajeDevolucion.setText(" ");
        btnRegistrarDevolucion.setDisable(true);
        txtCodigoPrestamo.requestFocus();
    }

    private String obtenerNombreSolicitante(Usuario u) {
        if (u instanceof Estudiante e) {
            return e.getNombreCompleto() + " (Estudiante)";
        } else if (u instanceof Docente d) {
            return d.getNombreCompleto() + " (Docente)";
        } else if (u instanceof FuncionarioSolicitante f) {
            return f.getNombreCompleto() + " (Funcionario)";
        }
        return "Desconocido";
    }

    private void mostrarComentario(Label etiqueta, String mensaje, String colorHex) {
        etiqueta.setText(mensaje);
        etiqueta.setStyle("-fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
    }
}