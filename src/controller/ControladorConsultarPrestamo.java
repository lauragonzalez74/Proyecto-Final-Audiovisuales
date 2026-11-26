package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Docente;
import model.Estudiante;
import model.FuncionarioSolicitante;
import model.Prestamo;
import model.Usuario;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ControladorConsultarPrestamo {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private ComboBox<String> cmbTipoBusqueda;
    @FXML private Label lblCodigo;
    @FXML private TextField txtCodigo;
    @FXML private Label lblEstadoBusqueda;

    @FXML private TableView<FilaPrestamo> tablaResultados;
    @FXML private TableColumn<FilaPrestamo, String> colCodigo;
    @FXML private TableColumn<FilaPrestamo, String> colSolicitante;
    @FXML private TableColumn<FilaPrestamo, String> colEquipos;
    @FXML private TableColumn<FilaPrestamo, String> colDestino;
    @FXML private TableColumn<FilaPrestamo, String> colFechaInicio;
    @FXML private TableColumn<FilaPrestamo, String> colFechaFin;
    @FXML private TableColumn<FilaPrestamo, String> colEstado;

    private final ObservableList<FilaPrestamo> filas = FXCollections.observableArrayList();
    private ControladorPrestamo controladorPrestamo;

    public void setControladorPrestamo(ControladorPrestamo controladorPrestamo) {
        this.controladorPrestamo = controladorPrestamo;
    }

    @FXML
    public void initialize() {
        cmbTipoBusqueda.getItems().setAll("Código de Préstamo", "Código de Equipo");
        cmbTipoBusqueda.setValue("Código de Préstamo");
        lblCodigo.setText("Código de Préstamo:");

        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().codigo));
        colSolicitante.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().solicitante));
        colEquipos.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().equipos));
        colDestino.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().destino));
        colFechaInicio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().fechaInicio));
        colFechaFin.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().fechaFin));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().estado));

        tablaResultados.setItems(filas);
    }

    @FXML
    private void cambiarCriterioBusqueda() {
        String seleccion = cmbTipoBusqueda.getValue();
        lblCodigo.setText("Código de Préstamo".equals(seleccion) ? "Código de Préstamo:" : "Código de Equipo:");
        limpiarResultados();
    }

    @FXML
    private void ejecutarBusqueda() {
        if (controladorPrestamo == null) {
            mostrarMensaje("Error: ControladorPrestamo no inyectado.", false);
            return;
        }

        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarMensaje("Por favor ingrese un código para realizar la consulta.", false);
            txtCodigo.requestFocus();
            return;
        }

        filas.clear();
        String criterio = cmbTipoBusqueda.getValue();

        if ("Código de Préstamo".equals(criterio)) {
            Prestamo prestamo = controladorPrestamo.buscarPrestamo(codigo);
            if (prestamo != null) {
                filas.add(mapearFila(prestamo));
                mostrarMensaje("Se encontró 1 préstamo con código: " + codigo, true);
            } else {
                mostrarMensaje("No se encontró ningún préstamo con el código '" + codigo + "'.", false);
            }
        } else {
            List<Prestamo> lista = controladorPrestamo.buscarPrestamosPorEquipo(codigo);
            if (lista != null && !lista.isEmpty()) {
                for (Prestamo p : lista) {
                    filas.add(mapearFila(p));
                }
                mostrarMensaje("Se encontraron " + lista.size() + " préstamo(s) asociados al equipo '" + codigo + "'.", true);
            } else {
                mostrarMensaje("No hay préstamos registrados para el equipo '" + codigo + "'.", false);
            }
        }
    }

    @FXML
    private void limpiarResultados() {
        txtCodigo.clear();
        filas.clear();
        lblEstadoBusqueda.setText("Seleccione el criterio de búsqueda e ingrese el código.");
        lblEstadoBusqueda.setStyle("-fx-text-fill: #5A5A5A;");
        txtCodigo.requestFocus();
    }

    private FilaPrestamo mapearFila(Prestamo p) {
        String nombreSolicitante = obtenerNombreSolicitante(p.getUsuarioSolicitante());
        String equiposTexto = (p.getEquiposSolicitados() != null && !p.getEquiposSolicitados().isEmpty())
                ? p.getEquiposSolicitados().stream()
                .map(r -> r.getCodigoEquipo() + " (" + r.getDescripcion() + ")")
                .collect(Collectors.joining(", "))
                : "Sin equipos";

        String fechaInicio = (p.getFechaEjecucion() != null) ? p.getFechaEjecucion().format(FORMATO_FECHA) : "-";
        String fechaFin = (p.getFechaDevolucionEsperada() != null) ? p.getFechaDevolucionEsperada().format(FORMATO_FECHA) : "-";
        String estado = (p.getEstadoPrestamo() != null) ? p.getEstadoPrestamo().name() : "-";

        return new FilaPrestamo(
                p.getCodigoFormatoFisico(),
                nombreSolicitante,
                equiposTexto,
                p.getDestinoUbicacion(),
                fechaInicio,
                fechaFin,
                estado
        );
    }

    private String obtenerNombreSolicitante(Usuario u) {
        if (u instanceof Estudiante e) {
            return e.getNombreCompleto() + " (Est.)";
        } else if (u instanceof Docente d) {
            return d.getNombreCompleto() + " (Doc.)";
        } else if (u instanceof FuncionarioSolicitante f) {
            return f.getNombreCompleto() + " (Func.)";
        }
        return "Desconocido";
    }

    private void mostrarMensaje(String mensaje, boolean exito) {
        lblEstadoBusqueda.setText(mensaje);
        lblEstadoBusqueda.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (exito ? "#16803C;" : "#B91C1C;"));
    }

    public static class FilaPrestamo {
        private final String codigo;
        private final String solicitante;
        private final String equipos;
        private final String destino;
        private final String fechaInicio;
        private final String fechaFin;
        private final String estado;

        public FilaPrestamo(String codigo, String solicitante, String equipos, String destino,
                            String fechaInicio, String fechaFin, String estado) {
            this.codigo = codigo;
            this.solicitante = solicitante;
            this.equipos = equipos;
            this.destino = destino;
            this.fechaInicio = fechaInicio;
            this.fechaFin = fechaFin;
            this.estado = estado;
        }
    }
}