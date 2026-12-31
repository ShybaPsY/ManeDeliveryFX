package manedelivery.db.entidades;

/** Categoria, marca e tipo de pagamento sao so um nome. */
public record Cadastro(int id, String nome) {
    @Override
    public String toString() {
        return nome;
    }
}
