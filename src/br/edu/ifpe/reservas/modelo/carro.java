package br.edu.ifpe.reservas.modelo;

public class carro extends Veiculo {

    public carro(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }

    @Override public String tipo() { return "Carro"; }
    @Override public int duracaoMaximaMinutos() { return 4 * 60; }
    @Override public int aberturaMinutos() { return 7 * 60; }
    @Override public int fechamentoMinutos() { return 18 * 60; }
}