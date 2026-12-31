package manedelivery;

import manedelivery.db.dals.*;
import manedelivery.db.entidades.*;
import manedelivery.db.util.*;
import manedelivery.reports.*;
import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BancoTest {
    ProdutoDAL produtos;
    PedidoDAL pedidos;

    @BeforeEach
    void conectar() {
        // com MANE_URL no ambiente os mesmos testes rodam no PostgreSQL
        if (System.getenv("MANE_URL") == null)
            SingletonDB.conectar("jdbc:h2:mem:", "sa", "");
        else
            SingletonDB.conectar();
        produtos = new ProdutoDAL();
        pedidos = new PedidoDAL();
    }

    @AfterEach
    void limpar() {
        for (String tabela : new String[]{"item", "pedido", "produto", "categoria", "marca", "tipo_pagamento"})
            SingletonDB.getConexao().manipular("drop table " + tabela);
        SingletonDB.fechar();
    }

    Pedido novo(String cliente, Pedido.Item... itens) {
        return new Pedido(0, LocalDate.now(), cliente, "(18) 90000-9999", "19000-000", "Rua D'Água; Centro", "1", false,
                CadastroDAL.PAGAMENTO.listar().getFirst(), List.of(itens));
    }

    Pedido.Item item(int posicao, int quantidade) {
        Produto p = produtos.listar().get(posicao);
        return new Pedido.Item(p, quantidade, p.preco());
    }

    Pedido busca(int id) {
        return pedidos.porPeriodo(LocalDate.now().minusYears(1), LocalDate.now()).stream().filter(p -> p.id() == id).findFirst().orElse(null);
    }

    @Test
    void osDadosDeExemploFecham() {
        List<Pedido> todos = pedidos.porPeriodo(LocalDate.now().minusDays(5), LocalDate.now());
        assertEquals(4, todos.size());
        for (Pedido p : todos)
            assertEquals(p.total(), SingletonDB.getConexao().consultar("select ped_total from pedido where ped_id = ?", rs -> rs.getBigDecimal(1), p.id()).getFirst());
        assertEquals(2, pedidos.pendentes().size());
    }

    @Test
    void alterarUmPedidoNaoMexeNoUltimo() {
        int primeiro = pedidos.gravar(novo("Ana", item(0, 2), item(1, 1)));
        int ultimo = pedidos.gravar(novo("Beto", item(2, 3)));
        Pedido p = busca(primeiro);
        pedidos.alterar(new Pedido(primeiro, p.data(), "Ana O'Neil", p.fone(), p.cep(), p.local(), p.numero(), false, p.pagamento(), List.of(item(3, 5))));
        assertEquals("Ana O'Neil", busca(primeiro).cliente());
        assertEquals(1, busca(primeiro).itens().size());
        assertEquals(5, busca(primeiro).itens().getFirst().quantidade());
        assertEquals(3, busca(ultimo).itens().getFirst().quantidade());
    }

    @Test
    void precoNovoNaoMudaPedidoAntigo() {
        Pedido.Item item = item(0, 2);
        int id = pedidos.gravar(novo("Ana", item));
        Produto p = item.produto();
        produtos.alterar(new Produto(p.id(), p.nome(), new BigDecimal("99.90"), p.volume(), p.categoria(), p.marca()));
        assertEquals(item.valor(), busca(id).total());
        assertEquals(new BigDecimal("99.90"), busca(id).itens().getFirst().produto().preco());
    }

    @Test
    void seUmItemFalharNadaEGravado() {
        int antes = pedidos.pendentes().size();
        Pedido.Item bom = item(0, 1);
        assertThrows(ErroBanco.class, () -> pedidos.gravar(novo("Ana", bom, new Pedido.Item(bom.produto(), 1, bom.preco()))));
        assertEquals(antes, pedidos.pendentes().size());
        int id = pedidos.gravar(novo("Ana", bom));
        assertThrows(ErroBanco.class, () -> pedidos.alterar(new Pedido(id, LocalDate.now(), "X", "1", "1", "1", "1", false, novo("a").pagamento(), List.of(new Pedido.Item(bom.produto(), 0, bom.preco())))));
        assertEquals("Ana", busca(id).cliente());
        assertEquals(1, busca(id).itens().size());
    }

    @Test
    void produtoVendidoSaiDaListaMasFicaNoPedido() {
        Pedido.Item item = item(0, 1);
        int id = pedidos.gravar(novo("Ana", item));
        int total = produtos.listar().size();
        produtos.apagar(item.produto());
        assertEquals(total - 1, produtos.listar().size());
        assertEquals(item.produto(), busca(id).itens().getFirst().produto());
        int novo = produtos.gravar(new Produto(0, "Teste", BigDecimal.ONE, 100, item.produto().categoria(), item.produto().marca()));
        produtos.apagar(produtos.listar().stream().filter(p -> p.id() == novo).findFirst().orElseThrow());
        assertEquals(0, SingletonDB.getConexao().consultar("select count(*) from produto where pro_id = ?", rs -> rs.getInt(1), novo).getFirst());
    }

    @Test
    void cadastros() {
        for (CadastroDAL dal : CadastroDAL.values()) {
            Cadastro novo = dal.gravar("Zebra");
            assertEquals(novo, dal.listar().getLast());
            dal.alterar(new Cadastro(novo.id(), "Zz'; drop table item; --"));
            assertEquals("Zz'; drop table item; --", dal.listar().getLast().nome());
            assertTrue(assertThrows(ErroBanco.class, () -> dal.gravar("Zz'; drop table item; --")).repetido());
            dal.apagar(dal.listar().getLast());
            assertTrue(assertThrows(ErroBanco.class, () -> dal.apagar(SingletonDB.getConexao().consultar(
                    "select min(cat_id), min(mar_id), 1 from produto", rs -> new Cadastro(rs.getInt(dal.ordinal() + 1), "")).getFirst())).emUso());
        }
    }

    @Test
    void achaOUltimoPedidoDoTelefone() {
        assertTrue(pedidos.ultimoDoFone("(18) 90000-9999").isEmpty());
        pedidos.gravar(novo("Antigo", item(0, 1)));
        int id = pedidos.gravar(novo("Recente", item(1, 1)));
        assertEquals("Recente", pedidos.ultimoDoFone("(18) 90000-9999").orElseThrow().cliente());
        pedidos.marcarEntregue(id, true);
        assertTrue(busca(id).entregue());
        pedidos.apagar(id);
        assertEquals("Antigo", pedidos.ultimoDoFone("(18) 90000-9999").orElseThrow().cliente());
    }

    @Test
    void resumoEPdfs() {
        List<Pedido> todos = pedidos.porPeriodo(LocalDate.now().minusDays(5), LocalDate.now());
        Resumo resumo = Resumo.de(todos);
        assertEquals(new BigDecimal("198.80"), resumo.total());
        assertEquals(2, resumo.entregues());
        assertEquals(12, resumo.vendidos().getFirst().quantidade());
        assertEquals(resumo.total(), resumo.vendidos().stream().map(Resumo.Vendido::valor).reduce(BigDecimal.ZERO, BigDecimal::add));
        var a = new ByteArrayOutputStream();
        Relatorios.pedido(todos.getFirst(), a);
        var b = new ByteArrayOutputStream();
        Relatorios.periodo(LocalDate.now(), LocalDate.now(), todos, b);
        var c = new ByteArrayOutputStream();
        Relatorios.precos(produtos.listar(), c);
        Relatorios.precos(List.of(), new ByteArrayOutputStream());
        for (var pdf : List.of(a, b, c))
            assertTrue(pdf.toString().startsWith("%PDF"));
    }
}
