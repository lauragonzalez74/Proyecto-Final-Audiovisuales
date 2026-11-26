package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Docente;
import model.Estudiante;
import model.FuncionarioSolicitante;
import model.Prestamo;
import model.Usuario;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ControladorHistorialPrestamos {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<FilaHistorial> tablaHistorial;
    @FXML private TableColumn<FilaHistorial, String> colCodigo;
    @FXML private TableColumn<FilaHistorial, String> colSolicitante;
    @FXML private TableColumn<FilaHistorial, String> colEquipos;
    @FXML private TableColumn<FilaHistorial, String> colDestino;
    @FXML private TableColumn<FilaHistorial, String> colFechaEjecucion;
    @FXML private TableColumn<FilaHistorial, String> colFechaEsperada;
    @FXML private TableColumn<FilaHistorial, String> colFechaReal;
    @FXML private TableColumn<FilaHistorial, String> colEstado;
    @FXML private Label lblTotalRegistros;

    private final ObservableList<FilaHistorial> filas = FXCollections.observableArrayList();
    private ControladorPrestamo controladorPrestamo;

    public void setControladorPrestamo(ControladorPrestamo controladorPrestamo) {
        this.controladorPrestamo = controladorPrestamo;
        cargarHistorial();
    }

    @FXML
    public void initialize() {
        cmbFiltroEstado.getItems().setAll("TODOS", "ACTIVO", "DEVUELTO", "CANCELADO");
        cmbFiltroEstado.setValue("TODOS");

        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().codigo));
        colSolicitante.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().solicitante));
        colEquipos.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().equipos));
        colDestino.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().destino));
        colFechaEjecucion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().fechaEjecucion));
        colFechaEsperada.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().fechaEsperada));
        colFechaReal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().fechaReal));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().estado));

        tablaHistorial.setItems(filas);
    }

    @FXML
    public void cargarHistorial() {
        filas.clear();
        if (controladorPrestamo == null) {
            lblTotalRegistros.setText("Mostrando 0 préstamo(s).");
            return;
        }

        String filtroSeleccionado = cmbFiltroEstado.getValue();
        List<Prestamo> listaPrestamos = controladorPrestamo.listarTodos();
        int contador = 0;

        if (listaPrestamos != null) {
            for (Prestamo p : listaPrestamos) {
                String estadoActual = (p.getEstadoPrestamo() != null) ? p.getEstadoPrestamo().name() : "DESCONOCIDO";
                if ("TODOS".equals(filtroSeleccionado) || estadoActual.equalsIgnoreCase(filtroSeleccionado)) {
                    filas.add(mapearFila(p, estadoActual));
                    contador++;
                }
            }
        }

        lblTotalRegistros.setText("Mostrando " + contador + " préstamo(s).");
    }

    private FilaHistorial mapearFila(Prestamo p, String estado) {
        String solicitante = obtenerNombreSolicitante(p.getUsuarioSolicitante());
        String equipos = (p.getEquiposSolicitados() != null && !p.getEquiposSolicitados().isEmpty())
                ? p.getEquiposSolicitados().stream()
                .map(r -> r.getCodigoEquipo() + " (" + r.getDescripcion() + ")")
                .collect(Collectors.joining(", "))
                : "Sin equipos";

        String fechaInicio = (p.getFechaEjecucion() != null) ? p.getFechaEjecucion().format(FORMATO_FECHA) : "-";
        String fechaEsperada = (p.getFechaDevolucionEsperada() != null) ? p.getFechaDevolucionEsperada().format(FORMATO_FECHA) : "-";
        String fechaReal = (p.getFechaDevolucionReal() != null) ? p.getFechaDevolucionReal().format(FORMATO_FECHA) : "-";

        return new FilaHistorial(
                p.getCodigoFormatoFisico(),
                solicitante,
                equipos,
                p.getDestinoUbicacion(),
                fechaInicio,
                fechaEsperada,
                fechaReal,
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

    public static class FilaHistorial {
        private final String codigo;
        private final String solicitante;
        private final String equipos;
        private final String destino;
        private final String fechaEjecucion;
        private final String fechaEsperada;
        private final String fechaReal;
        private final String estado;

        public FilaHistorial(String codigo, String solicitante, String equipos, String destino,
                             String fechaEjecucion, String fechaEsperada, String fechaReal, String estado) {
            this.codigo = codigo;
            this.solicitante = solicitante;
            this.equipos = equipos;
            this.destino = destino;
            this.fechaEjecucion = fechaEjecucion;
            this.fechaEsperada = fechaEsperada;
            this.fechaReal = fechaReal;
            this.estado = estado;
        }
    }
}