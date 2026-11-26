package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Auditorio;
import model.HorarioDisponibilidad;

import java.util.List;

public class ControladorReservarAuditorio {

    private static final String[] DIAS = {"Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado"};

    @FXML private ComboBox<String> cmbAuditorios;
    @FXML private Label lblInfoAuditorio;

    @FXML private TableView<FilaCalendario> tablaCalendario;
    @FXML private TableColumn<FilaCalendario, String> colHora;
    @FXML private TableColumn<FilaCalendario, String> colLunes;
    @FXML private TableColumn<FilaCalendario, String> colMartes;
    @FXML private TableColumn<FilaCalendario, String> colMiercoles;
    @FXML private TableColumn<FilaCalendario, String> colJueves;
    @FXML private TableColumn<FilaCalendario, String> colViernes;
    @FXML private TableColumn<FilaCalendario, String> colSabado;

    @FXML private ComboBox<String> cmbDiaSemana;
    @FXML private TextField txtHoraInicio;
    @FXML private TextField txtHoraFin;
    @FXML private Label lblMensajeReserva;

    private final ObservableList<FilaCalendario> filas = FXCollections.observableArrayList();
    private ControladorAuditorio controladorAuditorio;
    private boolean cargandoCombo = false;

    public void setControladorAuditorio(ControladorAuditorio controladorAuditorio) {
        this.controladorAuditorio = controladorAuditorio;
        cargarAuditorios();
    }

    @FXML
    public void initialize() {
        cmbDiaSemana.getItems().setAll(DIAS);
        cmbDiaSemana.setValue("Lunes");

        tablaCalendario.getSelectionModel().setCellSelectionEnabled(true);

        colHora.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().hora));
        colLunes.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().dias[0]));
        colMartes.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().dias[1]));
        colMiercoles.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().dias[2]));
        colJueves.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().dias[3]));
        colViernes.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().dias[4]));
        colSabado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().dias[5]));

        configurarEstiloColumna(colHora, true);
        configurarEstiloColumna(colLunes, false);
        configurarEstiloColumna(colMartes, false);
        configurarEstiloColumna(colMiercoles, false);
        configurarEstiloColumna(colJueves, false);
        configurarEstiloColumna(colViernes, false);
        configurarEstiloColumna(colSabado, false);

        tablaCalendario.setItems(filas);
        tablaCalendario.getSelectionModel().getSelectedCells().addListener(
                (javafx.collections.ListChangeListener<TablePosition>) change -> seleccionarCeldaCalendario()
        );
    }

    private void configurarEstiloColumna(TableColumn<FilaCalendario, String> col, boolean esHora) {
        col.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (esHora) {
                        setStyle("-fx-alignment: CENTER; -fx-font-weight: bold; -fx-background-color: #F0F2F6; -fx-text-fill: #111111;");
                    } else if (item.startsWith("OCUPADO")) {
                        setStyle("-fx-alignment: CENTER; -fx-background-color: #FFE0E0; -fx-text-fill: #A01414;");
                    } else if ("Disponible".equals(item)) {
                        setStyle("-fx-alignment: CENTER; -fx-background-color: #EBF9EE; -fx-text-fill: #196E2D;");
                    } else {
                        setStyle("-fx-alignment: CENTER; -fx-background-color: white; -fx-text-fill: #A0A0A0;");
                    }
                }
            }
        });
    }

    @FXML
    public void cargarAuditorios() {
        cargandoCombo = true;
        try {
            cmbAuditorios.getItems().clear();
            if (controladorAuditorio != null) {
                List<Auditorio> lista = controladorAuditorio.listarTodos();
                System.out.println("DEBUG Auditorios en controladorAuditorio: " + (lista == null ? "null" : lista.size()));
                if (lista != null && !lista.isEmpty()) {
                    for (Auditorio a : lista) {
                        System.out.println("DEBUG Auditorio: " + (a != null ? a.getNombreAuditorio() : "auditorio null"));
                        if (a != null && a.getNombreAuditorio() != null) {
                            cmbAuditorios.getItems().add(a.getNombreAuditorio());
                        }
                    }
                    if (!cmbAuditorios.getItems().isEmpty()) {
                        cmbAuditorios.getSelectionModel().selectFirst();
                    }
                }
            } else {
                System.out.println("DEBUG controladorAuditorio es NULL");
            }
        } finally {
            cargandoCombo = false;
        }
        refrescarCalendario();
    }

    @FXML
    public void refrescarCalendario() {
        if (cargandoCombo) return;

        filas.clear();
        String nombreAuditorio = cmbAuditorios.getValue();
        Auditorio auditorio = (controladorAuditorio != null && nombreAuditorio != null)
                ? controladorAuditorio.buscarAuditorio(nombreAuditorio) : null;

        if (auditorio == null) {
            lblInfoAuditorio.setText("No hay auditorios registrados.");
        } else {
            lblInfoAuditorio.setText("Capacidad: " + auditorio.getCapacidad() + " pers. | Ubicación: " + auditorio.getUbicacion());
        }

        List<HorarioDisponibilidad> horarios = (auditorio != null) ? auditorio.getHorariosDisponibles() : null;

        for (int hora = 7; hora <= 20; hora++) {
            String horaTexto = String.format("%02d:00", hora);
            String[] valoresDias = new String[DIAS.length];
            for (int d = 0; d < DIAS.length; d++) {
                valoresDias[d] = evaluarEstadoCelda(horarios, DIAS[d], hora, auditorio != null);
            }
            filas.add(new FilaCalendario(horaTexto, valoresDias));
        }
    }

    private String evaluarEstadoCelda(List<HorarioDisponibilidad> horarios, String dia, int horaBloque, boolean hayAuditorio) {
        if (!hayAuditorio) return "-";
        if (horarios != null) {
            for (HorarioDisponibilidad h : horarios) {
                if (h.isEstaOcupado() && h.getDiaSemana() != null && h.getDiaSemana().equalsIgnoreCase(dia)) {
                    int inicio = parsearHora(h.getHoraInicio());
                    int fin = parsearHora(h.getHoraFin());
                    if (horaBloque >= inicio && horaBloque < fin) {
                        return "OCUPADO (" + h.getHoraInicio() + "-" + h.getHoraFin() + ")";
                    }
                }
            }
        }
        return "Disponible";
    }

    private int parsearHora(String horaTexto) {
        try {
            return Integer.parseInt(horaTexto.split(":")[0].trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private void seleccionarCeldaCalendario() {
        TablePosition<?, ?> pos = tablaCalendario.getFocusModel().getFocusedCell();
        if (pos != null && pos.getRow() >= 0 && pos.getColumn() >= 1) {
            lblMensajeReserva.setText(" ");
            String diaSeleccionado = DIAS[pos.getColumn() - 1];
            cmbDiaSemana.setValue(diaSeleccionado);
            int horaSeleccionada = 7 + pos.getRow();
            txtHoraInicio.setText(String.format("%02d:00", horaSeleccionada));
            txtHoraFin.setText(String.format("%02d:00", horaSeleccionada + 1));
        }
    }

    @FXML
    private void ejecutarReserva() {
        if (controladorAuditorio == null) {
            lblMensajeReserva.setText("Error: ControladorAuditorio no inyectado.");
            lblMensajeReserva.setStyle("-fx-font-weight: bold; -fx-text-fill: #B91C1C;");
            return;
        }

        String nombreAuditorio = cmbAuditorios.getValue();
        String dia = cmbDiaSemana.getValue();
        String horaInicio = txtHoraInicio.getText().trim();
        String horaFin = txtHoraFin.getText().trim();

        String respuesta = controladorAuditorio.reservarAuditorio(nombreAuditorio, dia, horaInicio, horaFin);

        if (respuesta != null && respuesta.startsWith("EXITO")) {
            refrescarCalendario();
            lblMensajeReserva.setText(respuesta);
            lblMensajeReserva.setStyle("-fx-font-weight: bold; -fx-text-fill: #16803C;");
        } else {
            lblMensajeReserva.setText(respuesta != null ? respuesta : "No se pudo reservar el horario.");
            lblMensajeReserva.setStyle("-fx-font-weight: bold; -fx-text-fill: #B91C1C;");
        }
    }

    public static class FilaCalendario {
        private final String hora;
        private final String[] dias;

        public FilaCalendario(String hora, String[] dias) {
            this.hora = hora;
            this.dias = dias;
        }
    }
}