package manedelivery;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import manedelivery.db.dals.PedidoDAL;
import manedelivery.db.dals.ProdutoDAL;
import manedelivery.db.entidades.Pedido;
import manedelivery.reports.Relatorios;
import manedelivery.reports.Resumo;
import manedelivery.util.Arquivos;
import manedelivery.util.Texto;

import java.time.LocalDate;
import java.util.List;

public class RelatoriosController {
    @FXML
    private DatePicker dtInicio, dtFim;
    @FXML
    private Label lbResumo;
    @FXML
    private TableView<Resumo.Vendido> tabela;
    @FXML
    private TableColumn<Resumo.Vendido, String> coProduto, coQuantidade, coValor;
    @FXML
    private Button btPedidos;

    private List<Pedido> pedidos = List.of();

    @FXML
    void initialize() {
        PedidosController.coluna(coProduto, v -> v.produto().toString());
        PedidosController.coluna(coQuantidade, v -> "" + v.quantidade());
        PedidosController.coluna(coValor, v -> Texto.dinheiro(v.valor()));
        tabela.setPlaceholder(new Label("Nenhum pedido nesse período"));
        dtInicio.setValue(LocalDate.now().withDayOfMonth(1));
        dtFim.setValue(LocalDate.now());
        dtInicio.valueProperty().addListener((obs, antes, data) -> calcular());
        dtFim.valueProperty().addListener((obs, antes, data) -> calcular());
        calcular();
    }

    private void calcular() {
        LocalDate inicio = dtInicio.getValue(), fim = dtFim.getValue();
        String erro = inicio == null || fim == null ? "Escolha a data inicial e a final"
                : fim.isBefore(inicio) ? "A data final vem antes da inicial" : null;
        pedidos = erro == null ? new PedidoDAL().porPeriodo(inicio, fim) : List.of();
        Resumo resumo = Resumo.de(pedidos);
        lbResumo.setText(erro != null ? erro : resumo.texto());
        tabela.setItems(FXCollections.observableArrayList(resumo.vendidos()));
        btPedidos.setDisable(pedidos.isEmpty());
    }

    @FXML
    void onPedidos() {
        Arquivos.salvarPdf(tabela.getScene().getWindow(), "pedidos-" + dtInicio.getValue() + "-a-" + dtFim.getValue(),
                saida -> Relatorios.periodo(dtInicio.getValue(), dtFim.getValue(), pedidos, saida));
    }

    @FXML
    void onPrecos() {
        Arquivos.salvarPdf(tabela.getScene().getWindow(), "lista-de-precos", saida -> Relatorios.precos(new ProdutoDAL().listar(), saida));
    }
}
