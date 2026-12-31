package manedelivery.db.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class Conexao implements AutoCloseable {
    /** Transforma a linha atual do resultado em um objeto. */
    public interface Linha<T> {
        T ler(ResultSet rs) throws SQLException;
    }

    private final Connection connect;

    public Conexao(String url, String usuario, String senha) {
        try {
            connect = DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new ErroBanco("Não consegui conectar no banco de dados", e);
        }
    }

    public <T> List<T> consultar(String sql, Linha<T> linha, Object... parametros) {
        try (PreparedStatement ps = preparar(sql, Statement.NO_GENERATED_KEYS, parametros); ResultSet rs = ps.executeQuery()) {
            List<T> lista = new ArrayList<>();
            while (rs.next())
                lista.add(linha.ler(rs));
            return lista;
        } catch (SQLException e) {
            throw new ErroBanco("Não consegui consultar o banco de dados", e);
        }
    }

    /** Altera ou apaga. Devolve quantas linhas mudaram. */
    public int manipular(String sql, Object... parametros) {
        try (PreparedStatement ps = preparar(sql, Statement.NO_GENERATED_KEYS, parametros)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErroBanco("Não consegui gravar no banco de dados", e);
        }
    }

    /** Inclui e devolve o id que o banco criou. */
    public int incluir(String sql, Object... parametros) {
        try (PreparedStatement ps = preparar(sql, Statement.RETURN_GENERATED_KEYS, parametros)) {
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new ErroBanco("Não consegui gravar no banco de dados", e);
        }
    }

    /** Ou grava tudo, ou nao grava nada. */
    public <T> T transacao(Supplier<T> trabalho) {
        try {
            connect.setAutoCommit(false);
            try {
                T resultado = trabalho.get();
                connect.commit();
                return resultado;
            } catch (RuntimeException | SQLException e) {
                connect.rollback();
                throw e;
            } finally {
                connect.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new ErroBanco("Não consegui gravar no banco de dados", e);
        }
    }

    public void executarArquivo(String nome) {
        try (InputStream entrada = Conexao.class.getResourceAsStream("/manedelivery/" + nome); Statement st = connect.createStatement()) {
            for (String comando : new String(entrada.readAllBytes(), StandardCharsets.UTF_8).split(";"))
                if (!comando.isBlank())
                    st.execute(comando);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (SQLException e) {
            throw new ErroBanco("Não consegui preparar o banco de dados", e);
        }
    }

    private PreparedStatement preparar(String sql, int chaves, Object... parametros) throws SQLException {
        PreparedStatement ps = connect.prepareStatement(sql, chaves);
        for (int i = 0; i < parametros.length; i++)
            ps.setObject(i + 1, parametros[i]);
        return ps;
    }

    @Override
    public void close() {
        try {
            connect.close();
        } catch (SQLException e) {
            throw new ErroBanco("Não consegui fechar o banco de dados", e);
        }
    }
}
