package cl.duoc.eft_cleanlab.controller;

import cl.duoc.eft_cleanlab.dao.PersistenciaException;
import cl.duoc.eft_cleanlab.model.Cliente;
import cl.duoc.eft_cleanlab.model.Etiquetable;
import cl.duoc.eft_cleanlab.model.LavadoPorKilo;
import cl.duoc.eft_cleanlab.model.OrdenLavado;
import cl.duoc.eft_cleanlab.model.RopaDeCama;
import cl.duoc.eft_cleanlab.model.Tintoreria;
import cl.duoc.eft_cleanlab.repository.CleanLabRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class CleanLabController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtBuscarCliente;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colDireccion;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEntrega;
    @FXML private ComboBox<String> cmbTela;
    @FXML private Label lblEstadoOrden;
    @FXML private TextField txtPeso;
    @FXML private CheckBox chkSuavizante;
    @FXML private TextField txtPrendas;
    @FXML private ComboBox<String> cmbTipoPrenda;
    @FXML private TextField txtPiezas;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private TextField txtBuscarOrden;
    @FXML private TableView<OrdenLavado> tablaOrdenes;
    @FXML private TableColumn<OrdenLavado, String> colCodigo;
    @FXML private TableColumn<OrdenLavado, String> colClienteOrden;
    @FXML private TableColumn<OrdenLavado, String> colTipoOrden;
    @FXML private TableColumn<OrdenLavado, String> colEntrega;
    @FXML private TableColumn<OrdenLavado, String> colEstado;
    @FXML private TableColumn<OrdenLavado, Integer> colTotal;
    @FXML private Label lblResumen;

    @FXML private Label lblMensaje;

    private final ObservableList<Cliente> clientesMostrados = FXCollections.observableArrayList();
    private final ObservableList<OrdenLavado> ordenesMostradas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Lavado por kilo", "Tintorería en seco", "Ropa de cama");
        cmbEntrega.getItems().addAll("Retiro en local", "Despacho a domicilio");
        cmbTela.getItems().addAll("Normal", "Delicada");
        cmbTipoPrenda.getItems().addAll("Traje", "Abrigo", "Vestido de fiesta");
        cmbTamano.getItems().addAll("Plaza y media", "2 Plazas", "King");
        cmbCliente.setItems(CleanLabRepository.getClientes());

        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        tablaClientes.setItems(clientesMostrados);

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipoOrden.setCellValueFactory(new PropertyValueFactory<>("nombreTipo"));
        colEntrega.setCellValueFactory(new PropertyValueFactory<>("entrega"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colClienteOrden.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCliente().getNombreCompleto()));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        tablaOrdenes.setItems(ordenesMostradas);

        cambiarTipoOrden();
        try {
            CleanLabRepository.cargarDatos();
            actualizarTablas();
            mostrarMensaje("Datos cargados.");
        } catch (PersistenciaException e) {
            mostrarError(e);
        }
    }

    @FXML
    private void filtrarClientes() {
        clientesMostrados.setAll(CleanLabRepository.filtrarClientes(txtBuscarCliente.getText()));
    }

    @FXML
    private void guardarCliente() {
        Cliente cliente = leerCliente();
        if (cliente == null) {
            return;
        }
        try {
            CleanLabRepository.agregarCliente(cliente);
            actualizarTablas();
            limpiarCliente();
            mostrarMensaje("Cliente guardado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e);
        }
    }

    @FXML
    private void actualizarCliente() {
        if (!txtRut.isDisabled()) {
            mostrarMensaje("Selecciona un cliente y presiona Seleccionar antes de actualizar.");
            return;
        }
        Cliente cliente = leerCliente();
        if (cliente == null) {
            return;
        }
        try {
            CleanLabRepository.actualizarCliente(cliente);
            actualizarTablas();
            limpiarCliente();
            mostrarMensaje("Cliente actualizado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e);
        }
    }

    @FXML
    private void eliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un cliente de la tabla antes de eliminar.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar al cliente " + seleccionado.getNombreCompleto() + "?",
                ButtonType.YES, ButtonType.NO);
        if (alerta.showAndWait().get() != ButtonType.YES) {
            return;
        }
        try {
            CleanLabRepository.eliminarCliente(seleccionado.getRut());
            actualizarTablas();
            limpiarCliente();
            mostrarMensaje("Cliente eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e);
        }
    }

    @FXML
    private void seleccionarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un cliente de la tabla.");
            return;
        }
        txtRut.setText(seleccionado.getRut());
        txtNombre.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(seleccionado.getTelefono());
        txtDireccion.setText(seleccionado.getDireccion());
        txtRut.setDisable(true);
    }

    private void limpiarCliente() {
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtDireccion.clear();
        txtRut.setDisable(false);
        tablaClientes.getSelectionModel().clearSelection();
    }

    private Cliente leerCliente() {
        String rut = txtRut.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            mostrarMensaje("Completa todos los datos del cliente.");
            return null;
        }
        return new Cliente(rut, nombre, telefono, direccion);
    }

    @FXML
    private void filtrarOrdenes() {
        ordenesMostradas.setAll(CleanLabRepository.filtrarOrdenes(txtBuscarOrden.getText()));
    }

    @FXML
    private void cambiarTipoOrden() {
        String tipo = cmbTipo.getValue();
        txtPeso.setDisable(!"Lavado por kilo".equals(tipo));
        chkSuavizante.setDisable(!"Lavado por kilo".equals(tipo));
        txtPrendas.setDisable(!"Tintorería en seco".equals(tipo));
        cmbTipoPrenda.setDisable(!"Tintorería en seco".equals(tipo));
        txtPiezas.setDisable(!"Ropa de cama".equals(tipo));
        cmbTamano.setDisable(!"Ropa de cama".equals(tipo));
    }

    @FXML
    private void guardarOrden() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty() || cmbCliente.getValue() == null) {
            mostrarMensaje("Ingresa el código y selecciona un cliente.");
            return;
        }
        OrdenLavado orden = leerOrden(codigo, cmbCliente.getValue(), "RECIBIDO");
        if (orden == null) {
            return;
        }
        try {
            CleanLabRepository.agregarOrden(orden);
            actualizarTablas();
            limpiarOrden();
            mostrarMensaje("Orden " + orden.getCodigo() + " registrada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e);
        }
    }

    @FXML
    private void actualizarOrden() {
        if (!txtCodigo.isDisabled()) {
            mostrarMensaje("Selecciona una orden y presiona Seleccionar antes de actualizar.");
            return;
        }

        OrdenLavado actual = CleanLabRepository.buscarOrden(txtCodigo.getText());
        OrdenLavado orden = leerOrden(actual.getCodigo(), actual.getCliente(), actual.getEstado());
        if (orden == null) {
            return;
        }
        try {
            CleanLabRepository.actualizarOrden(orden);
            actualizarTablas();
            limpiarOrden();
            mostrarMensaje("Orden actualizada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e);
        }
    }

    @FXML
    private void avanzarEstado() {
        OrdenLavado seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Selecciona una orden de la tabla para avanzar su estado.");
            return;
        }
        try {
            CleanLabRepository.avanzarEstado(seleccionada);
            actualizarTablas();
            limpiarOrden();
            mostrarMensaje("La orden " + seleccionada.getCodigo() + " ahora está " + seleccionada.getEstado() + ".");
        } catch (PersistenciaException e) {
            mostrarError(e);
        }
    }

    @FXML
    private void eliminarOrden() {
        OrdenLavado seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Selecciona una orden de la tabla antes de eliminar.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la orden " + seleccionada.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        if (alerta.showAndWait().get() != ButtonType.YES) {
            return;
        }
        try {
            CleanLabRepository.eliminarOrden(seleccionada.getCodigo());
            actualizarTablas();
            limpiarOrden();
            mostrarMensaje("Orden eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e);
        }
    }

    @FXML
    private void seleccionarOrden() {
        OrdenLavado seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Selecciona una orden de la tabla.");
            return;
        }
        limpiarCamposOrden();
        txtCodigo.setText(seleccionada.getCodigo());
        cmbCliente.setValue(CleanLabRepository.buscarCliente(seleccionada.getCliente().getRut()));
        cmbTipo.setValue(seleccionada.getNombreTipo());
        cmbEntrega.setValue(seleccionada.getEntrega());
        cmbTela.setValue(seleccionada.getTela());
        lblEstadoOrden.setText(seleccionada.getEstado());

        if (seleccionada instanceof LavadoPorKilo) {
            LavadoPorKilo kilo = (LavadoPorKilo) seleccionada;
            txtPeso.setText(String.valueOf(kilo.getPesoKg()));
            chkSuavizante.setSelected(kilo.isSuavizante());
        } else if (seleccionada instanceof Tintoreria) {
            Tintoreria seco = (Tintoreria) seleccionada;
            txtPrendas.setText(String.valueOf(seco.getPrendas()));
            cmbTipoPrenda.setValue(seco.getTipoPrenda());
        } else {
            RopaDeCama cama = (RopaDeCama) seleccionada;
            txtPiezas.setText(String.valueOf(cama.getPiezas()));
            cmbTamano.setValue(cama.getTamano());
        }

        txtCodigo.setDisable(true);
        cmbCliente.setDisable(true);
        cmbTipo.setDisable(true);

        Etiquetable etiqueta = (Etiquetable) seleccionada;
        lblResumen.setText("Etiqueta: " + etiqueta.generarEtiquetaInterna()
                + "  |  Tiempo estimado: " + etiqueta.calcularTiempoEstimadoHoras() + " h");
    }

    private void limpiarOrden() {
        limpiarCamposOrden();
        tablaOrdenes.getSelectionModel().clearSelection();
    }

    private void limpiarCamposOrden() {
        txtCodigo.clear();
        cmbCliente.setValue(null);
        cmbTipo.setValue(null);
        cmbEntrega.setValue(null);
        cmbTela.setValue(null);
        lblEstadoOrden.setText("RECIBIDO");
        txtPeso.clear();
        chkSuavizante.setSelected(false);
        txtPrendas.clear();
        cmbTipoPrenda.setValue(null);
        txtPiezas.clear();
        cmbTamano.setValue(null);
        lblResumen.setText("");
        txtCodigo.setDisable(false);
        cmbCliente.setDisable(false);
        cmbTipo.setDisable(false);
        cambiarTipoOrden();
    }

    private OrdenLavado leerOrden(String codigo, Cliente cliente, String estado) {
        if (cmbTipo.getValue() == null || cmbEntrega.getValue() == null || cmbTela.getValue() == null) {
            mostrarMensaje("Selecciona el tipo de orden, la entrega y la tela.");
            return null;
        }
        String entrega = cmbEntrega.getValue();
        String tela = cmbTela.getValue();

        if (cmbTipo.getValue().equals("Lavado por kilo")) {
            int peso;
            try {
                peso = Integer.parseInt(txtPeso.getText().trim());
            } catch (NumberFormatException e) {
                mostrarMensaje("El peso debe ser numérico.");
                return null;
            }
            if (peso <= 0) {
                mostrarMensaje("El peso debe ser mayor que 0.");
                return null;
            }
            return new LavadoPorKilo(codigo, cliente, entrega, tela, estado, peso, chkSuavizante.isSelected());
        } else if (cmbTipo.getValue().equals("Tintorería en seco")) {
            int prendas;
            try {
                prendas = Integer.parseInt(txtPrendas.getText().trim());
            } catch (NumberFormatException e) {
                mostrarMensaje("Las prendas deben ser numéricas.");
                return null;
            }
            if (prendas <= 0) {
                mostrarMensaje("Las prendas deben ser mayor que 0.");
                return null;
            }
            if (cmbTipoPrenda.getValue() == null) {
                mostrarMensaje("Selecciona el tipo de prenda.");
                return null;
            }
            return new Tintoreria(codigo, cliente, entrega, tela, estado, prendas, cmbTipoPrenda.getValue());
        } else {
            int piezas;
            try {
                piezas = Integer.parseInt(txtPiezas.getText().trim());
            } catch (NumberFormatException e) {
                mostrarMensaje("Las piezas deben ser numéricas.");
                return null;
            }
            if (piezas <= 0) {
                mostrarMensaje("Las piezas deben ser mayor que 0.");
                return null;
            }
            if (cmbTamano.getValue() == null) {
                mostrarMensaje("Selecciona el tamaño.");
                return null;
            }
            return new RopaDeCama(codigo, cliente, entrega, tela, estado, piezas, cmbTamano.getValue());
        }
    }

    private void actualizarTablas() {
        filtrarClientes();
        filtrarOrdenes();
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(Exception e) {
        mostrarMensaje(e.getMessage());
        e.printStackTrace();
    }
}