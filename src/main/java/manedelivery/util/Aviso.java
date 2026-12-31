package manedelivery.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import manedelivery.db.util.ErroBanco;

public final class Aviso {
    private Aviso() {
    }

    public static void mostrar(String titulo, String texto) {
        abrir(Alert.AlertType.INFORMATION, titulo, texto, ButtonType.OK);
    }

    public static boolean confirmar(String titulo, String texto, String acao) {
        ButtonType sim = new ButtonType(acao, ButtonData.OK_DONE);
        return abrir(Alert.AlertType.CONFIRMATION, titulo, texto, sim, new ButtonType("Voltar", ButtonData.CANCEL_CLOSE)) == sim;
    }

    public static void erro(Throwable erro) {
        while (erro.getCause() != null && !(erro instanceof ErroBanco))
            erro = erro.getCause();
        erro.printStackTrace();
        String detalhe = erro.getCause() == null ? erro.toString() : erro.getCause().getMessage();
        abrir(Alert.AlertType.ERROR, erro instanceof ErroBanco ? erro.getMessage() : "Algo deu errado", detalhe, ButtonType.OK);
    }

    private static ButtonType abrir(Alert.AlertType tipo, String titulo, String texto, ButtonType... botoes) {
        Alert alert = new Alert(tipo, texto, botoes);
        alert.setTitle("Mané Delivery");
        alert.setHeaderText(titulo);
        return alert.showAndWait().orElse(ButtonType.CANCEL);
    }
}
