package manedelivery.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Collator;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;

public final class Texto {
    private static final Locale BRASIL = Locale.of("pt", "BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Ordem alfabetica em portugues: "Água" vem antes de "Cerveja". */
    public static final Comparator<String> ORDEM = Collator.getInstance(BRASIL)::compare;

    private Texto() {
    }

    public static String dinheiro(BigDecimal valor) {
        return "R$ " + String.format(BRASIL, "%,.2f", valor);
    }

    public static String data(LocalDate data) {
        return data.format(DATA);
    }

    /** Aceita 12,5 ou 1.234,56 ou 12.50. Vazio quando nao da para entender ou nao e maior que zero. */
    public static Optional<BigDecimal> lerDinheiro(String texto) {
        String limpo = texto.replace("R$", "").strip();
        if (limpo.contains(","))
            limpo = limpo.replace(".", "").replace(',', '.');
        if (!limpo.matches("\\d{1,7}(\\.\\d{1,2})?"))
            return Optional.empty();
        BigDecimal valor = new BigDecimal(limpo).setScale(2, RoundingMode.UNNECESSARY);
        return valor.signum() > 0 ? Optional.of(valor) : Optional.empty();
    }

    /** Procura sem ligar para acento nem maiuscula. Todas as palavras precisam aparecer. */
    public static boolean contem(String texto, String procura) {
        String onde = simplificar(texto);
        for (String palavra : simplificar(procura).split("\\s+"))
            if (!onde.contains(palavra))
                return false;
        return true;
    }

    private static String simplificar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).strip();
    }

    /** 18999990000 vira (18) 99999-0000, mesmo com o numero ainda pela metade. */
    public static String fone(String texto) {
        String n = numeros(texto, 11);
        if (n.length() <= 2)
            return n.isEmpty() ? "" : "(" + n;
        String resto = n.substring(2);
        int corte = n.length() == 11 ? 5 : 4;
        return "(" + n.substring(0, 2) + ") " + (resto.length() <= corte ? resto : resto.substring(0, corte) + "-" + resto.substring(corte));
    }

    public static String cep(String texto) {
        String n = numeros(texto, 8);
        return n.length() <= 5 ? n : n.substring(0, 5) + "-" + n.substring(5);
    }

    private static String numeros(String texto, int maximo) {
        String n = texto.replaceAll("\\D", "");
        return n.substring(0, Math.min(n.length(), maximo));
    }
}
