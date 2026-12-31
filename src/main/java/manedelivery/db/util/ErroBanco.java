package manedelivery.db.util;

import java.sql.SQLException;

public class ErroBanco extends RuntimeException {
    private final String codigo;

    public ErroBanco(String mensagem, SQLException causa) {
        super(mensagem, causa);
        this.codigo = causa.getSQLState();
    }

    /** O banco recusou porque o nome ja existe. */
    public boolean repetido() {
        return "23505".equals(codigo);
    }

    /** O banco recusou porque outra tabela ainda usa o registro. */
    public boolean emUso() {
        return "23503".equals(codigo) || "23001".equals(codigo);
    }
}
