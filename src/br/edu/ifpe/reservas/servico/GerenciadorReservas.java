package br.edu.ifpe.reservas.servico;

import br.edu.ifpe.reservas.excecao.ConflitoDeHorarioException;
import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.ResumoOcupacao;
import br.edu.ifpe.reservas.modelo.Veiculo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;

public class GerenciadorReservas {

    private final HashMap<String, Veiculo> veiculos = new HashMap<>();
    private final ArrayList<Reserva> reservas = new ArrayList<>();

    // ---------- Veículos ----------

    public void cadastrarVeiculo(Veiculo veiculo) throws RegraDeReservaException {
        if (veiculos.containsKey(veiculo.getCodigo())) {
            throw new RegraDeReservaException(
                "Já existe um veículo com o código " + veiculo.getCodigo() + ".");
        }
        veiculos.put(veiculo.getCodigo(), veiculo);
    }

    public Veiculo buscarVeiculo(String codigo) throws RegraDeReservaException {
        Veiculo v = veiculos.get(codigo.strip().toUpperCase());
        if (v == null) {
            throw new RegraDeReservaException("Veículo não encontrado: " + codigo);
        }
        return v;
    }

    public ArrayList<Veiculo> listarVeiculos() {
        var lista = new ArrayList<Veiculo>(veiculos.values());
        lista.sort(Comparator.comparing(v -> v.getCodigo()));
        return lista;
    }

    // ---------- Reservas ----------

    public Reserva reservar(String codigo, String solicitante, String data,
                            String inicio, String fim, String finalidade)
            throws RegraDeReservaException, ConflitoDeHorarioException {

        Veiculo veiculo = buscarVeiculo(codigo);
        String dataValida = validarData(data);
        int inicioMin = converterHora(inicio);
        int fimMin = converterHora(fim);

        if (fimMin <= inicioMin) {
            throw new RegraDeReservaException("O fim deve ser depois do início.");
        }
        // Polimorfismo: não sabemos se é Carro, Van ou Onibus
        if (fimMin - inicioMin > veiculo.duracaoMaximaMinutos()) {
            throw new RegraDeReservaException("Duração acima do máximo de "
                + veiculo.duracaoMaximaMinutos() / 60 + "h para " + veiculo.tipo() + ".");
        }
        if (inicioMin < veiculo.aberturaMinutos() || fimMin > veiculo.fechamentoMinutos()) {
            throw new RegraDeReservaException("Fora do horário de funcionamento ("
                + formatarHora(veiculo.aberturaMinutos()) + " às "
                + formatarHora(veiculo.fechamentoMinutos()) + ").");
        }

        Reserva nova;
        try {
            nova = new Reserva(proximoNumero(), veiculo, solicitante, dataValida,
                               inicioMin, fimMin, finalidade);
        } catch (IllegalArgumentException e) {
            throw new RegraDeReservaException(e.getMessage());
        }

        for (Reserva existente : reservas) {
            if (existente.conflitaCom(nova)) {
                throw new ConflitoDeHorarioException("Conflito com a reserva " + existente);
            }
        }
        reservas.add(nova);
        return nova;
    }

    public Reserva cancelar(int numero) throws RegraDeReservaException {
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).getNumero() == numero) {
                return reservas.remove(i);
            }
        }
        throw new RegraDeReservaException("Reserva #" + numero + " não encontrada.");
    }

    // RN7: o próximo número é o maior existente mais um
    private int proximoNumero() {
        int maior = 0;
        for (Reserva r : reservas) {
            if (r.getNumero() > maior) {
                maior = r.getNumero();
            }
        }
        return maior + 1;
    }

    // ---------- Consultas (RN9) ----------

    // Método sobrecarregado: agenda de um dia...
    public ArrayList<Reserva> agenda(String data) throws RegraDeReservaException {
        String dataValida = validarData(data);
        var lista = new ArrayList<Reserva>();
        for (Reserva r : reservas) {
            if (r.getData().equals(dataValida)) {
                lista.add(r);
            }
        }
        lista.sort(Comparator.comparingInt(r -> r.getInicioMin()));
        return lista;
    }

    // ...e agenda de um dia para um veículo
    public ArrayList<Reserva> agenda(String data, String codigo) throws RegraDeReservaException {
        Veiculo veiculo = buscarVeiculo(codigo);
        var lista = new ArrayList<Reserva>();
        for (Reserva r : agenda(data)) {
            if (r.getVeiculo().getCodigo().equals(veiculo.getCodigo())) {
                lista.add(r);
            }
        }
        return lista;
    }

    public HashMap<String, Integer> minutosPorVeiculo() {
        var mapa = new HashMap<String, Integer>();
        for (Reserva r : reservas) {
            String codigo = r.getVeiculo().getCodigo();
            mapa.put(codigo, mapa.getOrDefault(codigo, 0) + r.duracaoMinutos());
        }
        return mapa;
    }

    public ArrayList<ResumoOcupacao> resumoOcupacao() {
        var mapa = minutosPorVeiculo();
        var lista = new ArrayList<ResumoOcupacao>();
        for (Veiculo v : listarVeiculos()) {
            lista.add(new ResumoOcupacao(v.getCodigo(), v.getNome(),
                                         mapa.getOrDefault(v.getCodigo(), 0)));
        }
        return lista;
    }

    public HashSet<String> solicitantesDistintos() {
        var conjunto = new HashSet<String>();
        for (Reserva r : reservas) {
            conjunto.add(r.getSolicitante());
        }
        return conjunto;
    }

    public int totalVeiculos() { return veiculos.size(); }
    public int totalReservas() { return reservas.size(); }

    // ---------- Validações de entrada (RN3 e RN4) ----------

    public static String validarData(String texto) throws RegraDeReservaException {
        try {
            String[] partes = texto.strip().split("/");
            if (partes.length != 3 || partes[2].length() != 4) {
                throw new NumberFormatException();
            }
            int dia = Integer.parseInt(partes[0]);
            int mes = Integer.parseInt(partes[1]);
            int ano = Integer.parseInt(partes[2]);
            if (dia < 1 || dia > 31 || mes < 1 || mes > 12) {
                throw new NumberFormatException();
            }
            return String.format("%02d/%02d/%04d", dia, mes, ano);
        } catch (NumberFormatException e) {
            throw new RegraDeReservaException("Data inválida: use dd/MM/yyyy (ex.: 12/11/2026).");
        }
    }

    public static int converterHora(String texto) throws RegraDeReservaException {
        try {
            String[] partes = texto.strip().split(":");
            if (partes.length != 2) {
                throw new NumberFormatException();
            }
            int horas = Integer.parseInt(partes[0]);
            int minutos = Integer.parseInt(partes[1]);
            if (horas < 0 || horas > 23 || minutos < 0 || minutos > 59) {
                throw new NumberFormatException();
            }
            return horas * 60 + minutos;
        } catch (NumberFormatException e) {
            throw new RegraDeReservaException("Horário inválido: use HH:mm (ex.: 14:30).");
        }
    }

    private static String formatarHora(int minutos) {
        return String.format("%02d:%02d", minutos / 60, minutos % 60);
    }
}