package manedelivery.db.util;

import java.util.Map;

public class SingletonDB {
    private static Conexao conexao;

    private SingletonDB() {
    }

    /**
     * Sem configurar nada, usa um banco em arquivo na pasta dados.
     * Para usar o PostgreSQL: MANE_URL=jdbc:postgresql://localhost/deliverydb, MANE_USUARIO e MANE_SENHA.
     */
    public static void conectar() {
        Map<String, String> ambiente = System.getenv();
        conectar(ambiente.getOrDefault("MANE_URL", "jdbc:h2:file:./dados/delivery"),
                ambiente.getOrDefault("MANE_USUARIO", "sa"), ambiente.getOrDefault("MANE_SENHA", ""));
    }

    public static void conectar(String url, String usuario, String senha) {
        conexao = new Conexao(url, usuario, senha);
        conexao.executarArquivo("esquema.sql");
        boolean vazio = conexao.consultar("select count(*) from tipo_pagamento", rs -> rs.getInt(1)).getFirst() == 0;
        if (vazio)
            conexao.transacao(() -> {
                conexao.executarArquivo("exemplo.sql");
                return null;
            });
    }

    public static Conexao getConexao() {
        return conexao;
    }

    public static void fechar() {
        if (conexao != null)
            conexao.close();
        conexao = null;
    }
}
