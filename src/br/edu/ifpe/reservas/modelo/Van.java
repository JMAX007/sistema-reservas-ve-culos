package br.edu.ifpe.reservas.modelo;

public class Van extends Veiculo {

    public Van(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }

    @Override public String tipo() { return "Van"; }
    @Override public int duracaoMaximaMinutos() { return 8 * 60; }
    @Override public int aberturaMinutos() { return 6 * 60; }
    @Override public int fechamentoMinutos() { return 20 * 60; }
}