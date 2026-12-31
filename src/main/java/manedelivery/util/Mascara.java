package manedelivery.util;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

public final class Mascara {
    private Mascara() {
    }

    /** Formata enquanto digita, sem tirar o cursor do lugar quando a pessoa mexe no meio do texto. */
    public static void aplicar(TextField campo, UnaryOperator<String> formato) {
        campo.setTextFormatter(new TextFormatter<>(mudanca -> {
            if (!mudanca.isContentChange())
                return mudanca;
            String novo = mudanca.getControlNewText();
            int numerosAntes = novo.substring(0, mudanca.getCaretPosition()).replaceAll("\\D", "").length();
            String pronto = formato.apply(novo);
            int cursor = 0;
            for (int vistos = 0; cursor < pronto.length() && vistos < numerosAntes; cursor++)
                if (Character.isDigit(pronto.charAt(cursor)))
                    vistos++;
            mudanca.setText(pronto);
            mudanca.setRange(0, mudanca.getControlText().length());
            mudanca.selectRange(cursor, cursor);
            return mudanca;
        }));
    }

    public static void limitar(TextField campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<>(m -> m.getControlNewText().length() <= maximo ? m : null));
    }

    public static void numeros(TextField campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<>(m -> m.getControlNewText().matches("\\d{0," + maximo + "}") ? m : null));
    }
}
