package br.edu.ifpe.reservas.modelo;

public class Onibus extends Veiculo {

    public Onibus(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }

    @Override public String tipo() { return "Onibus"; }
    @Override public int duracaoMaximaMinutos() { return 12 * 60; }
    @Override public int aberturaMinutos() { return 5 * 60; }
    @Override public int fechamentoMinutos() { return 22 * 60; }
}