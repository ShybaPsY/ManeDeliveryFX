package manedelivery.db.dals;

import manedelivery.db.entidades.Cadastro;
import manedelivery.db.util.SingletonDB;
import manedelivery.util.Texto;

import java.util.Comparator;
import java.util.List;

/** Serve para as tres tabelas que so tem id e nome. */
public enum CadastroDAL {
    CATEGORIA("categoria", "cat", "Categoria"),
    MARCA("marca", "mar", "Marca"),
    PAGAMENTO("tipo_pagamento", "tpg", "Forma de pagamento");

    private final String tabela, prefixo, titulo;

    CadastroDAL(String tabela, String prefixo, String titulo) {
        this.tabela = tabela;
        this.prefixo = prefixo;
        this.titulo = titulo;
    }

    public String getTitulo() {
        return titulo;
    }

    public List<Cadastro> listar() {
        List<Cadastro> lista = SingletonDB.getConexao().consultar(sql("select #_id, #_nome from @"),
                rs -> new Cadastro(rs.getInt(1), rs.getString(2)));
        lista.sort(Comparator.comparing(Cadastro::nome, Texto.ORDEM));
        return lista;
    }

    public Cadastro gravar(String nome) {
        return new Cadastro(SingletonDB.getConexao().incluir(sql("insert into @ (#_nome) values (?)"), nome), nome);
    }

    public void alterar(Cadastro cadastro) {
        SingletonDB.getConexao().manipular(sql("update @ set #_nome = ? where #_id = ?"), cadastro.nome(), cadastro.id());
    }

    public void apagar(Cadastro cadastro) {
        SingletonDB.getConexao().manipular(sql("delete from @ where #_id = ?"), cadastro.id());
    }

    private String sql(String modelo) {
        return modelo.replace("@", tabela).replace("#", prefixo);
    }
}
