package manedelivery;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import manedelivery.db.dals.CadastroDAL;
import manedelivery.db.dals.PedidoDAL;
import manedelivery.db.dals.ProdutoDAL;
import manedelivery.db.entidades.Cadastro;
import manedelivery.db.entidades.Pedido;
import manedelivery.db.entidades.Produto;
import manedelivery.util.Mascara;
import manedelivery.util.Texto;
import manedelivery.util.ViaCep;

import java.time.LocalDate;
import java.util.*;

/** Tela de atender o telefone: cliente na esquerda, produtos no meio e o pedido na direita. */
public class PedidoController {
    private static final int MAXIMO = 999;

    @FXML
    private Label lbTitulo, lbCep, lbConhecido, lbTotal, lbErro;
    @FXML
    private TextField tfFone, tfCliente, tfCep, tfLocal, tfNumero, tfBusca;
    @FXML
    private ComboBox<Cadastro> cbPagamento;
    @FXML
    private ListView<Produto> lvProdutos;
    @FXML
    private ListView<Pedido.Item> lvItens;
    @FXML
    private Button btSalvar, btVoltar;

    private final PedidoDAL dal = new PedidoDAL();
    private final ObservableList<Pedido.Item> itens = FXCollections.observableArrayList();
    private PrincipalController principal;
    private Pedido original;
    private String cepBuscado = "";
    private List<Object> comoAbriu;

    void abrir(PrincipalController principal, Pedido pedido) {
        this.principal = principal;
        this.original = pedido;
        if (pedido != null) {
            lbTitulo.setText("Alterar pedido " + pedido.id());
            btSalvar.setText("Salvar alterações");
            cepBuscado = pedido.cep();
            tfFone.setText(pedido.fone());
            preencherCliente(pedido);
            cbPagamento.setValue(pedido.pagamento());
            itens.setAll(pedido.itens());
        }
        btVoltar.setVisible(pedido != null);
        btVoltar.setManaged(pedido != null);
        comoAbriu = conteudo();
        tfFone.textProperty().addListener((obs, antes, fone) -> procurarCliente(fone));
        tfCep.textProperty().addListener((obs, antes, cep) -> buscarCep(cep));
        Platform.runLater(pedido == null ? tfFone::requestFocus : tfBusca::requestFocus);
    }

    boolean editando() {
        return original != null;
    }

    boolean mudou() {
        return !conteudo().equals(comoAbriu);
    }

    private List<Object> conteudo() {
        return Arrays.asList(tfFone.getText(), tfCliente.getText(), tfCep.getText(), tfLocal.getText(), tfNumero.getText(),
                cbPagamento.getValue(), List.copyOf(itens));
    }

    @FXML
    void initialize() {
        Mascara.aplicar(tfFone, Texto::fone);
        Mascara.aplicar(tfCep, Texto::cep);
        Mascara.limitar(tfCliente, 60);
        Mascara.limitar(tfLocal, 200);
        Mascara.limitar(tfNumero, 20);
        cbPagamento.getItems().setAll(CadastroDAL.PAGAMENTO.listar());

        FilteredList<Produto> produtos = new FilteredList<>(FXCollections.observableArrayList(new ProdutoDAL().listar()));
        lvProdutos.setItems(produtos);
        lvProdutos.setPlaceholder(new Label("Nenhum produto com esse nome"));
        lvProdutos.setCellFactory(lista -> new CelulaProduto());
        tfBusca.textProperty().addListener((obs, antes, busca) -> {
            produtos.setPredicate(p -> Texto.contem(p + " " + p.categoria(), busca));
            lvProdutos.getSelectionModel().selectFirst();
            lvProdutos.scrollTo(0);
        });
        // da para montar o pedido sem tirar a mao do teclado: digita, desce com a seta e aperta Enter
        tfBusca.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DOWN || e.getCode() == KeyCode.UP) {
                if (e.getCode() == KeyCode.DOWN) lvProdutos.getSelectionModel().selectNext();
                else lvProdutos.getSelectionModel().selectPrevious();
                lvProdutos.scrollTo(Math.max(0, lvProdutos.getSelectionModel().getSelectedIndex() - 3));
                e.consume();
            }
        });
        tfBusca.setOnAction(e -> {
            incluir(lvProdutos.getSelectionModel().getSelectedItem());
            tfBusca.selectAll();
        });
        lvProdutos.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER)
                incluir(lvProdutos.getSelectionModel().getSelectedItem());
        });
        lvProdutos.getSelectionModel().selectFirst();

        for (Label aviso : new Label[]{lbConhecido, lbCep, lbErro})
            aviso.managedProperty().bind(aviso.textProperty().isNotEmpty());
        lvItens.setItems(itens);
        lvItens.setPlaceholder(new Label("Escolha os produtos ao lado"));
        lvItens.setCellFactory(lista -> new CelulaItem());
        itens.addListener((javafx.collections.ListChangeListener<Pedido.Item>) m -> lbTotal.setText(Texto.dinheiro(Pedido.somar(itens))));
        lbTotal.setText(Texto.dinheiro(Pedido.somar(itens)));
    }

    /** Quem ja comprou nao precisa repetir o endereco. So preenche o que ainda esta em branco. */
    private void procurarCliente(String fone) {
        lbConhecido.setText("");
        if (fone.length() < 14 || !(tfCliente.getText() + tfLocal.getText() + tfNumero.getText()).isBlank())
            return;
        dal.ultimoDoFone(fone).ifPresent(ultimo -> {
            cepBuscado = ultimo.cep();
            preencherCliente(ultimo);
            if (cbPagamento.getValue() == null)
                cbPagamento.setValue(ultimo.pagamento());
            lbConhecido.setText("Último pedido em " + Texto.data(ultimo.data()));
        });
    }

    private void preencherCliente(Pedido pedido) {
        tfCliente.setText(pedido.cliente());
        tfCep.setText(pedido.cep());
        tfLocal.setText(pedido.local());
        tfNumero.setText(pedido.numero());
    }

    private void buscarCep(String cep) {
        if (cep.length() < 9 || cep.equals(cepBuscado))
            return;
        cepBuscado = cep;
        lbCep.setText("Procurando o endereço...");
        ViaCep.consultar(cep).whenComplete((endereco, erro) -> Platform.runLater(() -> {
            if (!cep.equals(tfCep.getText()))
                return; // o CEP ja mudou enquanto a resposta vinha
            if (erro != null) {
                cepBuscado = "";
                lbCep.setText("Sem resposta do ViaCEP. Digite o endereço");
            } else if (endereco.isEmpty())
                lbCep.setText("Esse CEP não existe");
            else {
                lbCep.setText("");
                tfLocal.setText(endereco.get());
                tfNumero.requestFocus();
            }
        }));
    }

    private void incluir(Produto produto) {
        if (produto == null)
            return;
        for (int i = 0; i < itens.size(); i++)
            if (itens.get(i).produto().id() == produto.id()) {
                mudarQuantidade(i, 1);
                return;
            }
        itens.add(new Pedido.Item(produto, 1, produto.preco()));
        lvItens.scrollTo(itens.size() - 1);
    }

    private void mudarQuantidade(int posicao, int quanto) {
        Pedido.Item item = itens.get(posicao);
        int nova = item.quantidade() + quanto;
        if (nova <= 0)
            itens.remove(posicao);
        else if (nova <= MAXIMO)
            itens.set(posicao, new Pedido.Item(item.produto(), nova, item.preco()));
    }

    @FXML
    void onSalvar() {
        Map<Control, String> erros = new LinkedHashMap<>();
        if (tfFone.getText().length() < 14)
            erros.put(tfFone, "telefone com DDD");
        if (tfCliente.getText().isBlank())
            erros.put(tfCliente, "nome do cliente");
        if (tfCep.getText().length() < 9)
            erros.put(tfCep, "CEP");
        if (tfLocal.getText().isBlank())
            erros.put(tfLocal, "endereço");
        if (tfNumero.getText().isBlank())
            erros.put(tfNumero, "número da casa");
        if (cbPagamento.getValue() == null)
            erros.put(cbPagamento, "forma de pagamento");
        if (itens.isEmpty())
            erros.put(tfBusca, "produtos");
        for (Control campo : List.of(tfFone, tfCliente, tfCep, tfLocal, tfNumero, cbPagamento, tfBusca))
            campo.pseudoClassStateChanged(atlantafx.base.theme.Styles.STATE_DANGER, erros.containsKey(campo));
        lbErro.setText(erros.isEmpty() ? "" : "Falta preencher: " + String.join(", ", erros.values()));
        if (!erros.isEmpty()) {
            erros.keySet().iterator().next().requestFocus();
            return;
        }

        Pedido pedido = new Pedido(editando() ? original.id() : 0, editando() ? original.data() : LocalDate.now(),
                tfCliente.getText().strip(), tfFone.getText(), tfCep.getText(), tfLocal.getText().strip(), tfNumero.getText().strip(),
                editando() && original.entregue(), cbPagamento.getValue(), List.copyOf(itens));
        if (editando())
            dal.alterar(pedido);
        else
            dal.gravar(pedido);
        principal.verPedidos();
    }

    @FXML
    void onVoltar() {
        principal.voltar();
    }

    private class CelulaProduto extends ListCell<Produto> {
        private final Label nome = new Label(), detalhe = new Label(), preco = new Label();
        private final Button mais = new Button("+");
        private final HBox linha = linha(nome, detalhe, preco, mais);

        CelulaProduto() {
            mais.setOnAction(e -> incluir(getItem()));
            mais.setFocusTraversable(false);
            mais.getStyleClass().add("quantidade");
            setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !isEmpty())
                    incluir(getItem());
            });
        }

        @Override
        protected void updateItem(Produto p, boolean vazio) {
            super.updateItem(p, vazio);
            setGraphic(vazio ? null : linha);
            if (vazio)
                return;
            nome.setText(p.nome());
            detalhe.setText(p.marca() + ", " + p.volumeTexto());
            preco.setText(Texto.dinheiro(p.preco()));
            mais.setAccessibleText("Incluir " + p.nome());
        }
    }

    private class CelulaItem extends ListCell<Pedido.Item> {
        private final Label nome = new Label(), detalhe = new Label(), valor = new Label(), quantidade = new Label();
        private final Button menos = new Button("−"), mais = new Button("+");
        private final HBox linha = linha(nome, detalhe, valor, menos, quantidade, mais);

        CelulaItem() {
            quantidade.setMinWidth(30);
            quantidade.setAlignment(Pos.CENTER);
            quantidade.getStyleClass().add("forte");
            menos.setOnAction(e -> mudarQuantidade(getIndex(), -1));
            mais.setOnAction(e -> mudarQuantidade(getIndex(), 1));
            menos.getStyleClass().add("quantidade");
            mais.getStyleClass().add("quantidade");
        }

        @Override
        protected void updateItem(Pedido.Item item, boolean vazio) {
            super.updateItem(item, vazio);
            setGraphic(vazio ? null : linha);
            if (vazio)
                return;
            nome.setText(item.produto().nome());
            detalhe.setText(item.produto().marca() + ", " + item.produto().volumeTexto());
            quantidade.setText("" + item.quantidade());
            valor.setText(Texto.dinheiro(item.valor()));
            menos.setAccessibleText("Tirar um " + item.produto().nome());
            mais.setAccessibleText("Mais um " + item.produto().nome());
        }
    }

    private static HBox linha(Label nome, Label detalhe, Label valor, javafx.scene.Node... resto) {
        nome.getStyleClass().add("forte");
        detalhe.getStyleClass().add("fraco");
        valor.setMinWidth(Region.USE_PREF_SIZE);
        VBox textos = new VBox(nome, detalhe);
        textos.setMinWidth(0);
        textos.setPrefWidth(0);
        HBox.setHgrow(textos, Priority.ALWAYS);
        HBox linha = new HBox(8, textos, valor);
        linha.getChildren().addAll(resto);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }
}
