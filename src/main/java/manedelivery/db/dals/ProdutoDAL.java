package manedelivery.db.dals;

import manedelivery.db.entidades.Cadastro;
import manedelivery.db.entidades.Produto;
import manedelivery.db.util.Conexao;
import manedelivery.db.util.SingletonDB;
import manedelivery.util.Texto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

public class ProdutoDAL {
    static final String CAMPOS = "p.pro_id, pro_nome, pro_preco, pro_volume, c.cat_id, cat_nome, m.mar_id, mar_nome";
    static final String TABELAS = "produto p join categoria c on c.cat_id = p.cat_id join marca m on m.mar_id = p.mar_id";

    private final Conexao conexao = SingletonDB.getConexao();

    static Produto ler(ResultSet rs) throws SQLException {
        return new Produto(rs.getInt("pro_id"), rs.getString("pro_nome"), rs.getBigDecimal("pro_preco"), rs.getInt("pro_volume"),
                new Cadastro(rs.getInt("cat_id"), rs.getString("cat_nome")),
                new Cadastro(rs.getInt("mar_id"), rs.getString("mar_nome")));
    }

    public List<Produto> listar() {
        List<Produto> lista = conexao.consultar("select " + CAMPOS + " from " + TABELAS + " where pro_ativo", ProdutoDAL::ler);
        lista.sort(Comparator.comparing((Produto p) -> p.categoria().nome(), Texto.ORDEM)
                .thenComparing(Produto::nome, Texto.ORDEM).thenComparing(Produto::volume));
        return lista;
    }

    public int gravar(Produto p) {
        return conexao.incluir("insert into produto (pro_nome, pro_preco, pro_volume, cat_id, mar_id) values (?, ?, ?, ?, ?)",
                p.nome(), p.preco(), p.volume(), p.categoria().id(), p.marca().id());
    }

    public void alterar(Produto p) {
        conexao.manipular("update produto set pro_nome = ?, pro_preco = ?, pro_volume = ?, cat_id = ?, mar_id = ? where pro_id = ?",
                p.nome(), p.preco(), p.volume(), p.categoria().id(), p.marca().id(), p.id());
    }

    /** Produto que ja foi vendido so sai da lista, porque os pedidos antigos ainda apontam para ele. */
    public void apagar(Produto p) {
        conexao.transacao(() -> {
            boolean vendido = !conexao.consultar("select 1 from item where pro_id = ? limit 1", rs -> 1, p.id()).isEmpty();
            return conexao.manipular(vendido ? "update produto set pro_ativo = false where pro_id = ?"
                    : "delete from produto where pro_id = ?", p.id());
        });
    }
}
