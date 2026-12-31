package manedelivery.util;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ViaCep {
    private static final HttpClient CLIENTE = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private ViaCep() {
    }

    /** Vazio quando o CEP nao existe. Sem internet a resposta termina com erro. */
    public static CompletableFuture<Optional<String>> consultar(String cep) {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create("https://viacep.com.br/ws/" + cep.replace("-", "") + "/json/"))
                .timeout(Duration.ofSeconds(8)).build();
        return CLIENTE.sendAsync(pedido, HttpResponse.BodyHandlers.ofString()).thenApply(resposta -> {
            if (resposta.statusCode() != 200)
                throw new IllegalStateException("ViaCEP respondeu " + resposta.statusCode());
            return ler(resposta.body());
        });
    }

    static Optional<String> ler(String corpo) throws JSONException {
        JSONObject json = new JSONObject(corpo);
        if (json.has("erro"))
            return Optional.empty();
        String cidade = json.getString("localidade") + "/" + json.getString("uf");
        return Optional.of(Stream.of(json.optString("logradouro"), json.optString("bairro"), cidade)
                .filter(parte -> !parte.isBlank()).collect(Collectors.joining(", ")));
    }
}
