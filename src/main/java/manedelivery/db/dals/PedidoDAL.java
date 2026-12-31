package manedelivery.db.dals;

import manedelivery.db.entidades.Cadastro;
import manedelivery.db.entidades.Pedido;
import manedelivery.db.util.Conexao;
import manedelivery.db.util.SingletonDB;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class PedidoDAL {
    private final Conexao conexao = SingletonDB.getConexao();

    public int gravar(Pedido p) {
        return conexao.transacao(() -> {
            int id = conexao.incluir("insert into pedido (ped_data, ped_clinome, ped_clifone, ped_cep, ped_local, ped_numero_res, ped_total, ped_entregue, tpg_id) "
                            + "values (?, ?, ?, ?, ?, ?, ?, ?, ?)", Date.valueOf(p.data()), p.cliente(), p.fone(), p.cep(), p.local(), p.numero(),
                    p.total(), p.entregue(), p.pagamento().id());
            gravarItens(id, p.itens());
            return id;
        });
    }

    public void alterar(Pedido p) {
        conexao.transacao(() -> {
            conexao.manipular("update pedido set ped_clinome = ?, ped_clifone = ?, ped_cep = ?, ped_local = ?, ped_numero_res = ?, ped_total = ?, tpg_id = ? "
                    + "where ped_id = ?", p.cliente(), p.fone(), p.cep(), p.local(), p.numero(), p.total(), p.pagamento().id(), p.id());
            conexao.manipular("delete from item where ped_id = ?", p.id());
            gravarItens(p.id(), p.itens());
            return null;
        });
    }

    private void gravarItens(int pedido, List<Pedido.Item> itens) {
        for (Pedido.Item item : itens)
            conexao.manipular("insert into item (ped_id, pro_id, it_quant, it_preco) values (?, ?, ?, ?)",
                    pedido, item.produto().id(), item.quantidade(), item.preco());
    }

    public void marcarEntregue(int id, boolean entregue) {
        conexao.manipular("update pedido set ped_entregue = ? where ped_id = ?", entregue, id);
    }

    public void apagar(int id) {
        conexao.manipular("delete from pedido where ped_id = ?", id);
    }

    public List<Pedido> pendentes() {
        return listar("where not ped_entregue order by ped_id");
    }

    public List<Pedido> porPeriodo(LocalDate inicio, LocalDate fim) {
        return listar("where ped_data between ? and ? order by ped_data desc, ped_id desc", Date.valueOf(inicio), Date.valueOf(fim));
    }

    /** O ultimo pedido feito por esse telefone, para nao perguntar o endereco de novo. */
    public Optional<Pedido> ultimoDoFone(String fone) {
        return listar("where ped_id = (select max(ped_id) from pedido where ped_clifone = ?)", fone).stream().findFirst();
    }

    private List<Pedido> listar(String filtro, Object... parametros) {
        List<Pedido> pedidos = conexao.consultar("select p.*, tpg_nome from pedido p join tipo_pagamento t on t.tpg_id = p.tpg_id " + filtro, rs -> new Pedido(
                rs.getInt("ped_id"), rs.getDate("ped_data").toLocalDate(), rs.getString("ped_clinome"), rs.getString("ped_clifone"),
                rs.getString("ped_cep"), rs.getString("ped_local"), rs.getString("ped_numero_res"), rs.getBoolean("ped_entregue"),
                new Cadastro(rs.getInt("tpg_id"), rs.getString("tpg_nome")), new ArrayList<>()), parametros);
        if (pedidos.isEmpty())
            return pedidos;

        // busca os itens de todos de uma vez, em vez de uma consulta para cada pedido
        Map<Integer, Pedido> porId = new HashMap<>();
        pedidos.forEach(p -> porId.put(p.id(), p));
        String marcas = String.join(",", Collections.nCopies(porId.size(), "?"));
        conexao.consultar("select ped_id, it_quant, it_preco, " + ProdutoDAL.CAMPOS + " from " + ProdutoDAL.TABELAS
                        + " join item i on i.pro_id = p.pro_id where ped_id in (" + marcas + ") order by lower(pro_nome), p.pro_id",
                rs -> porId.get(rs.getInt("ped_id")).itens().add(new Pedido.Item(ProdutoDAL.ler(rs), rs.getInt("it_quant"), rs.getBigDecimal("it_preco"))),
                porId.keySet().toArray());
        return pedidos;
    }
}
