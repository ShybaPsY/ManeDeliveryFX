package manedelivery;

import atlantafx.base.theme.Styles;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import manedelivery.db.dals.CadastroDAL;
import manedelivery.db.dals.ProdutoDAL;
import manedelivery.db.entidades.Cadastro;
import manedelivery.db.entidades.Produto;
import manedelivery.util.Aviso;
import manedelivery.util.Mascara;
import manedelivery.util.Texto;

import java.math.BigDecimal;
import java.util.*;

public class ProdutosController {
    @FXML
    private TextField tfBusca, tfNome, tfPreco, tfVolume;
    @FXML
    private ComboBox<Cadastro> cbCategoria, cbMarca;
    @FXML
    private TableView<Produto> tabela;
    @FXML
    private TableColumn<Produto, String> coNome, coMarca, coCategoria, coVolume, coPreco;
    @FXML
    private Label lbTitulo, lbErro;
    @FXML
    private Button btSalvar, btApagar, btNovo;

    private final ProdutoDAL dal = new ProdutoDAL();
    private final ObservableList<Produto> produtos = FXCollections.observableArrayList();
    private Produto atual;

    @FXML
    void initialize() {
        Mascara.limitar(tfNome, 40);
        Mascara.numeros(tfVolume, 5);
        cbCategoria.getItems().setAll(CadastroDAL.CATEGORIA.listar());
        cbMarca.getItems().setAll(CadastroDAL.MARCA.listar());
        PedidosController.coluna(coNome, Produto::nome);
        PedidosController.coluna(coMarca, p -> p.marca().nome());
        PedidosController.coluna(coCategoria, p -> p.categoria().nome());
        PedidosController.coluna(coVolume, Produto::volumeTexto);
        PedidosController.coluna(coPreco, p -> Texto.dinheiro(p.preco()));
        FilteredList<Produto> filtrados = new FilteredList<>(produtos);
        tfBusca.textProperty().addListener((obs, antes, busca) -> filtrados.setPredicate(p -> Texto.contem(p + " " + p.categoria(), busca)));
        tabela.setItems(filtrados);
        tabela.setPlaceholder(new Label("Nenhum produto"));
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antes, p) -> editar(p));
        produtos.setAll(dal.listar());
        editar(null);
    }

    private void editar(Produto p) {
        atual = p;
        lbTitulo.setText(p == null ? "Novo produto" : "Alterar produto");
        btSalvar.setText(p == null ? "Incluir" : "Salvar");
        btApagar.setVisible(p != null);
        btNovo.setVisible(p != null);
        tfNome.setText(p == null ? "" : p.nome());
        tfPreco.setText(p == null ? "" : p.preco().toPlainString().replace('.', ','));
        tfVolume.setText(p == null ? "" : "" + p.volume());
        cbCategoria.setValue(p == null ? null : p.categoria());
        cbMarca.setValue(p == null ? null : p.marca());
        marcar(Map.of());
    }

    @FXML
    void onNovo() {
        tabela.getSelectionModel().clearSelection();
        tfNome.requestFocus();
    }

    @FXML
    void onSalvar() {
        Map<Control, String> erros = new LinkedHashMap<>();
        Optional<BigDecimal> preco = Texto.lerDinheiro(tfPreco.getText());
        int volume = tfVolume.getText().isEmpty() ? 0 : Integer.parseInt(tfVolume.getText());
        if (tfNome.getText().isBlank())
            erros.put(tfNome, "nome");
        if (cbMarca.getValue() == null)
            erros.put(cbMarca, "marca");
        if (cbCategoria.getValue() == null)
            erros.put(cbCategoria, "categoria");
        if (volume == 0)
            erros.put(tfVolume, "volume em ml");
        if (preco.isEmpty())
            erros.put(tfPreco, "preço (como 8,50)");
        marcar(erros);
        if (!erros.isEmpty()) {
            erros.keySet().iterator().next().requestFocus();
            return;
        }
        Produto p = new Produto(atual == null ? 0 : atual.id(), tfNome.getText().strip(), preco.get(), volume, cbCategoria.getValue(), cbMarca.getValue());
        int id = p.id();
        if (atual == null)
            id = dal.gravar(p);
        else
            dal.alterar(p);
        recarregar(atual == null ? 0 : id);
    }

    @FXML
    void onApagar() {
        if (Aviso.confirmar("Apagar " + atual + "?", "Ele sai da lista de produtos. Os pedidos já feitos não mudam.", "Apagar")) {
            dal.apagar(atual);
            recarregar(0);
        }
    }

    private void recarregar(int selecionar) {
        produtos.setAll(dal.listar());
        tabela.getSelectionModel().clearSelection();
        tabela.getItems().stream().filter(p -> p.id() == selecionar).findFirst().ifPresent(tabela.getSelectionModel()::select);
        editar(tabela.getSelectionModel().getSelectedItem());
    }

    private void marcar(Map<Control, String> erros) {
        for (Control campo : List.of(tfNome, cbMarca, cbCategoria, tfVolume, tfPreco))
            campo.pseudoClassStateChanged(Styles.STATE_DANGER, erros.containsKey(campo));
        lbErro.setText(erros.isEmpty() ? "" : "Falta preencher: " + String.join(", ", erros.values()));
    }
}
