package manedelivery;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.layout.StackPane;
import manedelivery.db.entidades.Pedido;
import manedelivery.util.Aviso;

public class PrincipalController {
    private static final KeyCode[] ATALHOS = {KeyCode.F2, KeyCode.F3, KeyCode.F4, KeyCode.F5, KeyCode.F6};

    @FXML
    private StackPane centro;
    @FXML
    private ToggleGroup menu;
    @FXML
    private ToggleButton btPedido, btPedidos, btProdutos, btCadastros, btRelatorios;

    private PedidoController pedidoAberto;

    @FXML
    void initialize() {
        ToggleButton[] botoes = {btPedido, btPedidos, btProdutos, btCadastros, btRelatorios};
        centro.sceneProperty().addListener((obs, antes, scene) -> {
            for (int i = 0; scene != null && i < botoes.length; i++)
                scene.getAccelerators().put(new KeyCodeCombination(ATALHOS[i]), botoes[i]::fire);
        });
        novoPedido();
    }

    @FXML
    void onMenu(ActionEvent event) {
        ToggleButton botao = (ToggleButton) event.getSource();
        if (!podeSair()) {
            menu.selectToggle(pedidoAberto.editando() ? btPedidos : btPedido);
            return;
        }
        menu.selectToggle(botao);
        if (botao == btPedido)
            novoPedido();
        else if (botao == btPedidos)
            verPedidos();
        else if (botao == btProdutos)
            mostrar(ManeDeliveryFX.carregar("produtos-view.fxml", c -> { }));
        else if (botao == btCadastros)
            mostrar(ManeDeliveryFX.carregar("cadastros-view.fxml", c -> { }));
        else
            mostrar(ManeDeliveryFX.carregar("relatorios-view.fxml", c -> { }));
    }

    void novoPedido() {
        abrirPedido(null);
    }

    void abrirPedido(Pedido pedido) {
        menu.selectToggle(pedido == null ? btPedido : btPedidos);
        PedidoController[] aberto = new PedidoController[1];
        mostrar(ManeDeliveryFX.<PedidoController>carregar("pedido-view.fxml", c -> {
            c.abrir(this, pedido);
            aberto[0] = c;
        }));
        pedidoAberto = aberto[0];
    }

    void verPedidos() {
        menu.selectToggle(btPedidos);
        mostrar(ManeDeliveryFX.<PedidosController>carregar("pedidos-view.fxml", c -> c.abrir(this)));
    }

    void voltar() {
        if (podeSair())
            verPedidos();
    }

    private boolean podeSair() {
        return pedidoAberto == null || !pedidoAberto.mudou()
                || Aviso.confirmar("Este pedido ainda não foi salvo", "Se sair agora, o que você preencheu se perde.", "Sair sem salvar");
    }

    private void mostrar(Parent tela) {
        pedidoAberto = null;
        centro.getChildren().setAll(tela);
    }
}
