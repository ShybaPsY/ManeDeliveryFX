package manedelivery;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import manedelivery.db.dals.PedidoDAL;
import manedelivery.db.entidades.Pedido;
import manedelivery.reports.Relatorios;
import manedelivery.util.Arquivos;
import manedelivery.util.Aviso;
import manedelivery.util.Texto;

import java.time.LocalDate;
import java.util.function.Function;

public class PedidosController {
    @FXML
    private ToggleButton btPendentes, btTodos;
    @FXML
    private TextField tfBusca;
    @FXML
    private TableView<Pedido> tabela;
    @FXML
    private TableColumn<Pedido, String> coId, coData, coCliente, coLocal, coTotal, coSituacao;
    @FXML
    private VBox detalhe;
    @FXML
    private Label lbTitulo, lbCliente, lbLocal, lbItens, lbTotal;
    @FXML
    private Button btEntregue;

    private final PedidoDAL dal = new PedidoDAL();
    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private PrincipalController principal;

    void abrir(PrincipalController principal) {
        this.principal = principal;
    }

    @FXML
    void initialize() {
        coluna(coId, p -> "" + p.id());
        coluna(coData, p -> Texto.data(p.data()));
        coluna(coCliente, Pedido::cliente);
        coluna(coLocal, p -> p.local() + ", " + p.numero());
        coluna(coTotal, p -> Texto.dinheiro(p.total()));
        coluna(coSituacao, p -> p.entregue() ? "Entregue" : "Para entregar");

        FilteredList<Pedido> filtrados = new FilteredList<>(pedidos);
        tfBusca.textProperty().addListener((obs, antes, busca) ->
                filtrados.setPredicate(p -> Texto.contem(p.id() + " " + p.cliente() + " " + p.fone() + " " + p.local(), busca)));
        tabela.setItems(filtrados);
        tabela.placeholderProperty().bind(Bindings.createObjectBinding(() -> new Label(!tfBusca.getText().isBlank() ? "Nenhum pedido encontrado"
                : btPendentes.isSelected() ? "Tudo entregue" : "Nenhum pedido nos últimos 30 dias"), tfBusca.textProperty(), btPendentes.selectedProperty()));
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antes, pedido) -> mostrar(pedido));
        carregar();
    }

    @FXML
    void onFiltro() {
        // clicar no que ja esta marcado nao pode desmarcar os dois
        if (!btPendentes.isSelected() && !btTodos.isSelected())
            (tabela.getUserData() == btTodos ? btTodos : btPendentes).setSelected(true);
        carregar();
    }

    private void carregar() {
        tabela.setUserData(btTodos.isSelected() ? btTodos : btPendentes);
        Pedido marcado = tabela.getSelectionModel().getSelectedItem();
        pedidos.setAll(btPendentes.isSelected() ? dal.pendentes() : dal.porPeriodo(LocalDate.now().minusDays(30), LocalDate.now()));
        if (marcado != null)
            tabela.getItems().stream().filter(p -> p.id() == marcado.id()).findFirst().ifPresent(tabela.getSelectionModel()::select);
        if (tabela.getSelectionModel().isEmpty())
            tabela.getSelectionModel().selectFirst();
        mostrar(tabela.getSelectionModel().getSelectedItem());
    }

    private void mostrar(Pedido p) {
        detalhe.setVisible(p != null);
        if (p == null)
            return;
        lbTitulo.setText("Pedido " + p.id());
        lbCliente.setText(p.cliente() + "\n" + p.fone());
        lbLocal.setText(p.local() + ", " + p.numero() + "\nCEP " + p.cep());
        StringBuilder itens = new StringBuilder();
        for (Pedido.Item item : p.itens())
            itens.append(item.quantidade()).append(" x ").append(item.produto()).append("\n      ").append(Texto.dinheiro(item.valor())).append('\n');
        lbItens.setText(itens.toString().stripTrailing());
        lbTotal.setText(Texto.dinheiro(p.total()) + " em " + p.pagamento());
        btEntregue.setText(p.entregue() ? "Voltar para entrega" : "Marcar como entregue");
    }

    @FXML
    void onEntregue() {
        Pedido p = tabela.getSelectionModel().getSelectedItem();
        dal.marcarEntregue(p.id(), !p.entregue());
        carregar();
    }

    @FXML
    void onAlterar() {
        principal.abrirPedido(tabela.getSelectionModel().getSelectedItem());
    }

    @FXML
    void onPdf() {
        Pedido p = tabela.getSelectionModel().getSelectedItem();
        Arquivos.salvarPdf(tabela.getScene().getWindow(), "pedido-" + p.id(), saida -> Relatorios.pedido(p, saida));
    }

    @FXML
    void onCancelar() {
        Pedido p = tabela.getSelectionModel().getSelectedItem();
        if (Aviso.confirmar("Cancelar o pedido " + p.id() + "?", "O pedido de " + p.cliente() + " vai ser apagado.", "Cancelar pedido")) {
            dal.apagar(p.id());
            carregar();
        }
    }

    static <T> void coluna(TableColumn<T, String> coluna, Function<T, String> texto) {
        coluna.setCellValueFactory(linha -> new SimpleStringProperty(texto.apply(linha.getValue())));
        coluna.setSortable(false);
        coluna.setReorderable(false);
    }
}
