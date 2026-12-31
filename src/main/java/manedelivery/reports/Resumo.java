package manedelivery.reports;

import manedelivery.db.entidades.Pedido;
import manedelivery.db.entidades.Produto;
import manedelivery.util.Texto;

import java.math.BigDecimal;
import java.util.*;

public record Resumo(int pedidos, long entregues, BigDecimal total, List<Vendido> vendidos) {
    public record Vendido(Produto produto, int quantidade, BigDecimal valor) {
    }

    /** Do produto mais vendido para o menos vendido. */
    public static Resumo de(List<Pedido> pedidos) {
        Map<Integer, Vendido> porProduto = new LinkedHashMap<>();
        for (Pedido pedido : pedidos)
            for (Pedido.Item item : pedido.itens())
                porProduto.merge(item.produto().id(), new Vendido(item.produto(), item.quantidade(), item.valor()),
                        (a, b) -> new Vendido(a.produto(), a.quantidade() + b.quantidade(), a.valor().add(b.valor())));
        List<Vendido> vendidos = new ArrayList<>(porProduto.values());
        vendidos.sort(Comparator.comparingInt(Vendido::quantidade).reversed());
        return new Resumo(pedidos.size(), pedidos.stream().filter(Pedido::entregue).count(),
                pedidos.stream().map(Pedido::total).reduce(BigDecimal.ZERO, BigDecimal::add), vendidos);
    }

    public String texto() {
        return (pedidos == 1 ? "1 pedido" : pedidos + " pedidos") + ", " + (entregues == 1 ? "1 entregue" : entregues + " entregues")
                + ", " + Texto.dinheiro(total) + " no total";
    }
}
