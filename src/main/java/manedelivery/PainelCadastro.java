package manedelivery;

import atlantafx.base.theme.Styles;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import manedelivery.db.dals.CadastroDAL;
import manedelivery.db.entidades.Cadastro;
import manedelivery.db.util.ErroBanco;
import manedelivery.util.Mascara;

/** Lista com incluir, alterar e apagar. A mesma peca serve para categoria, marca e forma de pagamento. */
public class PainelCadastro extends VBox {
    private final CadastroDAL dal;
    private final ListView<Cadastro> lista = new ListView<>();
    private final TextField tfNome = new TextField();
    private final Button btSalvar = new Button(), btApagar = new Button("Apagar"), btDesistir = new Button("Desistir");
    private final Label lbErro = new Label();

    public PainelCadastro(CadastroDAL dal) {
        super(10);
        this.dal = dal;
        setPrefWidth(260);
        getStyleClass().add("folha");
        Label titulo = new Label(dal.getTitulo());
        titulo.getStyleClass().add("subtitulo");
        lbErro.getStyleClass().add("erro");
        lbErro.setWrapText(true);
        btSalvar.getStyleClass().add(Styles.ACCENT);
        btApagar.getStyleClass().addAll(Styles.DANGER, Styles.FLAT);
        btDesistir.getStyleClass().add(Styles.FLAT);
        Mascara.limitar(tfNome, 30);
        tfNome.setPromptText("Nome");
        VBox.setVgrow(lista, Priority.ALWAYS);
        lista.setPlaceholder(new Label("Nada cadastrado"));
        getChildren().addAll(titulo, lista, tfNome, lbErro, new HBox(8, btSalvar, btApagar, btDesistir));

        lista.getSelectionModel().selectedItemProperty().addListener((obs, antes, c) -> editar(c));
        tfNome.setOnAction(e -> salvar());
        btSalvar.setOnAction(e -> salvar());
        btApagar.setOnAction(e -> apagar());
        btDesistir.setOnAction(e -> lista.getSelectionModel().clearSelection());
        recarregar();
    }

    private void recarregar() {
        lista.getSelectionModel().clearSelection();
        lista.getItems().setAll(dal.listar());
        editar(null);
    }

    private void editar(Cadastro c) {
        tfNome.setText(c == null ? "" : c.nome());
        btSalvar.setText(c == null ? "Incluir" : "Salvar");
        btApagar.setVisible(c != null);
        btDesistir.setVisible(c != null);
        lbErro.setText("");
    }

    private void salvar() {
        String nome = tfNome.getText().strip();
        Cadastro atual = lista.getSelectionModel().getSelectedItem();
        if (nome.isEmpty()) {
            lbErro.setText("Escreva o nome");
            return;
        }
        if (lista.getItems().stream().anyMatch(c -> c != atual && c.nome().equalsIgnoreCase(nome))) {
            lbErro.setText("Já existe " + nome);
            return;
        }
        if (atual == null)
            dal.gravar(nome);
        else
            dal.alterar(new Cadastro(atual.id(), nome));
        recarregar();
    }

    private void apagar() {
        Cadastro atual = lista.getSelectionModel().getSelectedItem();
        try {
            dal.apagar(atual);
            recarregar();
        } catch (ErroBanco e) {
            if (!e.emUso())
                throw e;
            lbErro.setText(atual + " está em uso e não pode ser apagado");
        }
    }
}
