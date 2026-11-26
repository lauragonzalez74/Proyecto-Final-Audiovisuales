package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.HashMap;
import java.util.Map;

public class ControladorMenuPrincipal {

    @FXML private VBox panelSubmenuCentral;
    @FXML private Label lblTituloSubmenu;
    @FXML private VBox contenedorBotonesSubmenu;
    @FXML private StackPane panelContenidoDerecho;

    private ControladorMenu controladorMenu;
    private ControladorHistorialPrestamos ctrlHistorial;
    private ControladorEliminarEquipo ctrlEliminarEquipo;
    private ControladorReservarAuditorio ctrlReservarAuditorio;
    private ControladorVerSanciones ctrlVerSanciones;
    private ControladorEliminarSancion ctrlEliminarSancion;
    private final Map<String, Node> vistasDerechas = new HashMap<>();

    public void setControladorMenu(ControladorMenu controladorMenu) {
        this.controladorMenu = controladorMenu;
        inicializarVistas();
        mostrarModuloPrestamos();
    }

    private void inicializarVistas() {
        if (controladorMenu == null) return;

        ControladorPrestamo ctrlPrestamo = controladorMenu.getControladorPrestamo();
        ControladorUsuario ctrlUsuario = controladorMenu.getControladorUsuario();
        ControladorRecurso ctrlRecurso = controladorMenu.getControladorRecurso();
        ControladorAuditorio ctrlAuditorio = controladorMenu.getControladorAuditorio();
        ControladorSancion ctrlSancion = controladorMenu.getControladorSancion();

        registrarVistaFXML("AGREGAR_PRESTAMO", "/resources/view/AgregarPrestamo.fxml", controller -> {
            if (controller instanceof ControladorAgregarPrestamo ctrl) {
                ctrl.setControladorPrestamo(ctrlPrestamo);
            }
        });

        registrarVistaFXML("DEVOLVER_PRESTAMO", "/resources/view/DevolverPrestamo.fxml", controller -> {
            if (controller instanceof ControladorDevolverPrestamo ctrl) {
                ctrl.setControladorPrestamo(ctrlPrestamo);
            }
        });

        registrarVistaFXML("CONSULTAR_PRESTAMO", "/resources/view/ConsultarPrestamo.fxml", controller -> {
            if (controller instanceof ControladorConsultarPrestamo ctrl) {
                ctrl.setControladorPrestamo(ctrlPrestamo);
            }
        });

        registrarVistaFXML("HISTORIAL_PRESTAMOS", "/resources/view/HistorialPrestamos.fxml", controller -> {
            if (controller instanceof ControladorHistorialPrestamos ctrl) {
                this.ctrlHistorial = ctrl;
                ctrl.setControladorPrestamo(ctrlPrestamo);
            }
        });

        registrarVistaFXML("AGREGAR_USUARIO", "/resources/view/AgregarUsuario.fxml", controller -> {
            if (controller instanceof ControladorAgregarUsuario ctrl) {
                ctrl.setControladorUsuario(ctrlUsuario);
            }
        });

        registrarVistaFXML("ELIMINAR_EQUIPO", "/resources/view/EliminarEquipo.fxml", controller -> {
            if (controller instanceof ControladorEliminarEquipo ctrl) {
                this.ctrlEliminarEquipo = ctrl;
                ctrl.setControladorRecurso(ctrlRecurso);
            }
        });

        registrarVistaFXML("RESERVAR_AUDITORIO", "/resources/view/ReservarAuditorio.fxml", controller -> {
            if (controller instanceof ControladorReservarAuditorio ctrl) {
                this.ctrlReservarAuditorio = ctrl;
                ctrl.setControladorAuditorio(ctrlAuditorio);
            }
        });

        registrarVistaFXML("VER_SANCIONES", "/resources/view/VerSanciones.fxml", controller -> {
            if (controller instanceof ControladorVerSanciones ctrl) {
                this.ctrlVerSanciones = ctrl;
                ctrl.setControladorSancion(ctrlSancion);
            }
        });

        registrarVistaFXML("ELIMINAR_SANCION", "/resources/view/EliminarSancion.fxml", controller -> {
            if (controller instanceof ControladorEliminarSancion ctrl) {
                this.ctrlEliminarSancion = ctrl;
                ctrl.setControladorSancion(ctrlSancion);
            }
        });

        registrarVistaFXML("CONSULTAR_SANCION", "/resources/view/ConsultarSancion.fxml", controller -> {
            if (controller instanceof ControladorConsultarSancion ctrl) {
                ctrl.setControladorSancion(ctrlSancion);
            }
        });
    }

    @FunctionalInterface
    private interface ConfiguradorControlador {
        void configurar(Object controller);
    }

    private void registrarVistaFXML(String clave, String rutaFxml, ConfiguradorControlador configurador) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent root = loader.load();
            if (configurador != null) {
                configurador.configurar(loader.getController());
            }
            vistasDerechas.put(clave, root);
        } catch (Exception ex) {
            ex.printStackTrace();
            vistasDerechas.put(clave, crearPlaceholderVista(clave, "No se pudo cargar el FXML: " + rutaFxml));
        }
    }

    private VBox crearPlaceholderVista(String titulo, String descripcion) {
        VBox box = new VBox(8);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(24));

        Label lblTitulo = new Label(titulo);
        lblTitulo.setFont(Font.font("System Bold", 18));
        lblTitulo.setStyle("-fx-text-fill: #082470;");

        Label lblDesc = new Label(descripcion);
        lblDesc.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");

        box.getChildren().addAll(lblTitulo, lblDesc);
        return box;
    }

    private void mostrarVistaDerecha(String clave) {
        if ("HISTORIAL_PRESTAMOS".equals(clave) && ctrlHistorial != null) {
            ctrlHistorial.cargarHistorial();
        } else if ("ELIMINAR_EQUIPO".equals(clave) && ctrlEliminarEquipo != null) {
            ctrlEliminarEquipo.cargarTablaEquipos();
        } else if ("RESERVAR_AUDITORIO".equals(clave) && ctrlReservarAuditorio != null) {
            ctrlReservarAuditorio.cargarAuditorios();
        } else if ("VER_SANCIONES".equals(clave) && ctrlVerSanciones != null) {
            ctrlVerSanciones.cargarTablaSanciones();
        } else if ("ELIMINAR_SANCION".equals(clave) && ctrlEliminarSancion != null) {
            ctrlEliminarSancion.cargarSancionesActivas();
        }
        Node vista = vistasDerechas.get(clave);
        if (vista != null) {
            panelContenidoDerecho.getChildren().setAll(vista);
        }
    }

    private void setSubmenu(String titulo, Button... botones) {
        lblTituloSubmenu.setText(titulo);
        contenedorBotonesSubmenu.getChildren().setAll(botones);
    }

    private Button crearBotonSubmenu(String texto, Runnable accion) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: #232323;" +
                        "-fx-font-size: 13px;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-border-color: #D2D2D2;" +
                        "-fx-padding: 6 12 6 12;" +
                        "-fx-cursor: hand;"
        );
        btn.setOnAction(e -> accion.run());
        return btn;
    }

    @FXML
    private void mostrarModuloPrestamos() {
        Button btnAgregar = crearBotonSubmenu("Agregar préstamo", () -> mostrarVistaDerecha("AGREGAR_PRESTAMO"));
        Button btnDevolver = crearBotonSubmenu("Devolver préstamo", () -> mostrarVistaDerecha("DEVOLVER_PRESTAMO"));
        Button btnConsultar = crearBotonSubmenu("Consultar préstamo", () -> mostrarVistaDerecha("CONSULTAR_PRESTAMO"));
        Button btnHistorial = crearBotonSubmenu("Historial de préstamos", () -> mostrarVistaDerecha("HISTORIAL_PRESTAMOS"));

        setSubmenu("Préstamos", btnAgregar, btnDevolver, btnConsultar, btnHistorial);
        mostrarVistaDerecha("AGREGAR_PRESTAMO");
    }

    @FXML
    private void mostrarModuloUsuarios() {
        Button btnAgregar = crearBotonSubmenu("Agregar usuario", () -> mostrarVistaDerecha("AGREGAR_USUARIO"));
        setSubmenu("Usuarios", btnAgregar);
        mostrarVistaDerecha("AGREGAR_USUARIO");
    }

    @FXML
    private void mostrarModuloEquipos() {
        Button btnEliminar = crearBotonSubmenu("Eliminar equipo", () -> mostrarVistaDerecha("ELIMINAR_EQUIPO"));
        setSubmenu("Equipos", btnEliminar);
        mostrarVistaDerecha("ELIMINAR_EQUIPO");
    }

    @FXML
    private void mostrarModuloAuditorios() {
        Button btnReservar = crearBotonSubmenu("Reservar auditorio", () -> mostrarVistaDerecha("RESERVAR_AUDITORIO"));
        setSubmenu("Auditorios", btnReservar);
        mostrarVistaDerecha("RESERVAR_AUDITORIO");
    }

    @FXML
    private void mostrarModuloSanciones() {
        Button btnVer = crearBotonSubmenu("Ver sanciones", () -> mostrarVistaDerecha("VER_SANCIONES"));
        Button btnEliminar = crearBotonSubmenu("Eliminar sanción", () -> mostrarVistaDerecha("ELIMINAR_SANCION"));
        Button btnConsultar = crearBotonSubmenu("Consultar estudiante", () -> mostrarVistaDerecha("CONSULTAR_SANCION"));

        setSubmenu("Sanciones", btnVer, btnEliminar, btnConsultar);
        mostrarVistaDerecha("VER_SANCIONES");
    }

    @FXML
    private void guardarYSalir() {
        if (controladorMenu != null) {
            controladorMenu.cerrarAplicacion();
        }
        javafx.application.Platform.exit();
    }
}