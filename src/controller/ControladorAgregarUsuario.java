package controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class ControladorAgregarUsuario {

    @FXML private ComboBox<String> cmbTipoUsuario;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDocumento;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private Label lblCampoExtra1;
    @FXML private TextField txtCampoExtra1;
    @FXML private Label lblCampoExtra2;
    @FXML private TextField txtCampoExtra2;
    @FXML private PasswordField txtContrasena;

    @FXML private Label lblMensajeEstado;

    private ControladorUsuario controladorUsuario;

    public void setControladorUsuario(ControladorUsuario controladorUsuario) {
        this.controladorUsuario = controladorUsuario;
    }

    @FXML
    public void initialize() {
        cmbTipoUsuario.getItems().setAll(
                "Estudiante",
                "Docente",
                "Funcionario Solicitante",
                "Funcionario Audiovisuales"
        );
        cmbTipoUsuario.setValue("Estudiante");
        actualizarCamposPorTipo();
    }

    @FXML
    private void actualizarCamposPorTipo() {
        String tipo = cmbTipoUsuario.getValue();
        if (tipo == null) return;

        lblMensajeEstado.setText(" ");
        boolean esFuncionarioAudio = "Funcionario Audiovisuales".equals(tipo);

        lblCampoExtra1.setVisible(!esFuncionarioAudio);
        lblCampoExtra1.setManaged(!esFuncionarioAudio);
        txtCampoExtra1.setVisible(!esFuncionarioAudio);
        txtCampoExtra1.setManaged(!esFuncionarioAudio);

        txtCampoExtra2.setVisible(!esFuncionarioAudio);
        txtCampoExtra2.setManaged(!esFuncionarioAudio);
        txtContrasena.setVisible(esFuncionarioAudio);
        txtContrasena.setManaged(esFuncionarioAudio);

        switch (tipo) {
            case "Estudiante":
                lblCampoExtra1.setText("Código Estudiantil:");
                lblCampoExtra2.setText("Programa Académico:");
                break;
            case "Docente":
                lblCampoExtra1.setText("Código Docente:");
                lblCampoExtra2.setText("Departamento:");
                break;
            case "Funcionario Solicitante":
                lblCampoExtra1.setText("Código Funcionario:");
                lblCampoExtra2.setText("Dependencia:");
                break;
            case "Funcionario Audiovisuales":
                lblCampoExtra2.setText("Contraseña de Acceso:");
                break;
        }
    }

    @FXML
    private void guardarUsuario() {
        if (controladorUsuario == null) {
            mostrarMensaje("Error: ControladorUsuario no inyectado.", false);
            return;
        }

        String tipo = cmbTipoUsuario.getValue();
        String nombre = txtNombre.getText().trim();
        String documento = txtDocumento.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String extra1 = txtCampoExtra1.getText().trim();
        String extra2 = txtCampoExtra2.getText().trim();
        String contrasena = txtContrasena.getText().trim();

        if (tipo == null) return;

        String respuesta;
        switch (tipo) {
            case "Estudiante":
                respuesta = controladorUsuario.registrarEstudiante(nombre, documento, telefono, correo, extra1, extra2);
                break;
            case "Docente":
                respuesta = controladorUsuario.registrarDocente(nombre, documento, telefono, correo, extra1, extra2);
                break;
            case "Funcionario Solicitante":
                respuesta = controladorUsuario.registrarFuncionarioSolicitante(nombre, documento, telefono, correo, extra1, extra2);
                break;
            case "Funcionario Audiovisuales":
                respuesta = controladorUsuario.registrarFuncionarioAudiovisuales(nombre, documento, telefono, correo, contrasena);
                break;
            default:
                respuesta = "Error: Tipo de usuario no válido.";
        }

        if (respuesta != null && respuesta.startsWith("EXITO")) {
            limpiarCampos();
            mostrarMensaje(respuesta, true);
        } else {
            mostrarMensaje(respuesta != null ? respuesta : "Error al registrar.", false);
        }
    }

    @FXML
    private void limpiarFormulario() {
        limpiarCampos();
        lblMensajeEstado.setText(" ");
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtDocumento.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtCampoExtra1.clear();
        txtCampoExtra2.clear();
        txtContrasena.clear();
    }

    private void mostrarMensaje(String mensaje, boolean exito) {
        lblMensajeEstado.setText(mensaje);
        lblMensajeEstado.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (exito ? "#16803C;" : "#B91C1C;"));
    }
}