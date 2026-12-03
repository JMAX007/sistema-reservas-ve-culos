package br.edu.ifpe.reservas.modelo;

public class Reserva implements Exportavel {

    private final int numero;
    private final Veiculo veiculo;
    private final String solicitante;
    private final String data;          // dd/MM/yyyy, guardada como texto
    private final int inicioMin;        // minutos desde a meia-noite
    private final int fimMin;
    private final String finalidade;

    public Reserva(int numero, Veiculo veiculo, String solicitante,
                   String data, int inicioMin, int fimMin, String finalidade) {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número da reserva deve ser positivo.");
        }
        if (veiculo == null) {
            throw new IllegalArgumentException("O veículo é obrigatório.");
        }
        if (solicitante == null || solicitante.isBlank()) {
            throw new IllegalArgumentException("O solicitante é obrigatório.");
        }
        if (finalidade == null || finalidade.isBlank()) {
            throw new IllegalArgumentException("A finalidade é obrigatória.");
        }
        if (solicitante.contains(";") || finalidade.contains(";")) {
            throw new IllegalArgumentException("Não use o caractere ; nos textos.");
        }
        if (fimMin <= inicioMin) {
            throw new IllegalArgumentException("O fim deve ser depois do início.");
        }
        this.numero = numero;
        this.veiculo = veiculo;
        this.solicitante = solicitante.strip();
        this.data = data;
        this.inicioMin = inicioMin;
        this.fimMin = fimMin;
        this.finalidade = finalidade.strip();
    }

    public int getNumero() { return numero; }
    public Veiculo getVeiculo() { return veiculo; }
    public String getSolicitante() { return solicitante; }
    public String getData() { return data; }
    public int getInicioMin() { return inicioMin; }
    public int getFimMin() { return fimMin; }
    public String getFinalidade() { return finalidade; }

    public int duracaoMinutos() {
        return fimMin - inicioMin;
    }

    // O coração do projeto (RN5)
    public boolean conflitaCom(Reserva outra) {
        return this.veiculo.getCodigo().equals(outra.veiculo.getCodigo())
            && this.data.equals(outra.data)
            && this.inicioMin < outra.fimMin
            && outra.inicioMin < this.fimMin;
    }

    private static String hora(int minutos) {
        return String.format("%02d:%02d", minutos / 60, minutos % 60);
    }

    @Override
    public String paraCsv() {
        return numero + ";" + veiculo.getCodigo() + ";" + solicitante + ";"
            + data + ";" + hora(inicioMin) + ";" + hora(fimMin) + ";" + finalidade;
    }

    @Override
    public String toString() {
        return "#" + numero + " " + veiculo.getNome() + " | " + data + " "
            + hora(inicioMin) + "-" + hora(fimMin) + " | " + solicitante
            + " | " + finalidade;
    }
}