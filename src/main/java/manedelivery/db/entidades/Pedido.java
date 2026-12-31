package manedelivery.db.entidades;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record Pedido(int id, LocalDate data, String cliente, String fone, String cep, String local, String numero,
                     boolean entregue, Cadastro pagamento, List<Item> itens) {

    /** O preco fica guardado no item: se o produto mudar de preco, o pedido antigo nao muda. */
    public record Item(Produto produto, int quantidade, BigDecimal preco) {
        public BigDecimal valor() {
            return preco.multiply(BigDecimal.valueOf(quantidade));
        }
    }

    public static BigDecimal somar(List<Item> itens) {
        return itens.stream().map(Item::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal total() {
        return somar(itens);
    }
}
