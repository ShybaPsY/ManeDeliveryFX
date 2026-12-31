package manedelivery.db.entidades;

import java.math.BigDecimal;

public record Produto(int id, String nome, BigDecimal preco, int volume, Cadastro categoria, Cadastro marca) {
    public String volumeTexto() {
        return volume >= 1000 && volume % 100 == 0
                ? (volume % 1000 == 0 ? "" + volume / 1000 : volume / 1000 + "," + volume % 1000 / 100) + " L"
                : volume + " ml";
    }

    @Override
    public String toString() {
        return nome + " " + marca + " " + volumeTexto();
    }
}
