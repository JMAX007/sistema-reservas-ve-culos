package br.edu.ifpe.reservas.modelo;

public abstract class Veiculo implements Exportavel {

    private final String codigo;
    private final String nome;
    private final int capacidade;

    protected Veiculo(String codigo, String nome, int capacidade) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (codigo.contains(";") || nome.contains(";")) {
            throw new IllegalArgumentException("Não use o caractere ; nos textos.");
        }
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser maior que zero.");
        }
        this.codigo = codigo.strip().toUpperCase();
        this.nome = nome.strip();
        this.capacidade = capacidade;
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public int getCapacidade() { return capacidade; }

    // Cada subclasse define os seus limites
    public abstract String tipo();
    public abstract int duracaoMaximaMinutos();
    public abstract int aberturaMinutos();
    public abstract int fechamentoMinutos();

    @Override
    public String paraCsv() {
        return tipo() + ";" + codigo + ";" + nome + ";" + capacidade;
    }

    @Override
    public String toString() {
        return tipo() + " " + codigo + " - " + nome + " (" + capacidade + " lugares)";
    }
}