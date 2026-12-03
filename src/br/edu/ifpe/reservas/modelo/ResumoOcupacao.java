package br.edu.ifpe.reservas.modelo;

public record ResumoOcupacao(String codigo, String nome, int totalMinutos) {

    public double horas() {
        return totalMinutos / 60.0;
    }
}