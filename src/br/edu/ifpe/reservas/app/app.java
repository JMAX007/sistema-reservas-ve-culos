package br.edu.ifpe.reservas.app;

import br.edu.ifpe.reservas.excecao.ConflitoDeHorarioException;
import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.carro;
import br.edu.ifpe.reservas.modelo.Onibus;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.ResumoOcupacao;
import br.edu.ifpe.reservas.modelo.Van;
import br.edu.ifpe.reservas.servico.GerenciadorReservas;

public class App {

    public static void main(String[] args) {
        GerenciadorReservas g = new GerenciadorReservas();

        try {
            g.cadastrarVeiculo(new carro("CAR01", "Fiat Argo", 4));
            g.cadastrarVeiculo(new Van("VAN01", "Sprinter", 15));
            g.cadastrarVeiculo(new Onibus("ONI01", "Marcopolo", 42));
            g.cadastrarVeiculo(new carro("CAR01", "Outro carro", 4)); // código repetido
        } catch (RegraDeReservaException e) {
            System.out.println("Cadastro: " + e.getMessage());
        }

        System.out.println("--- Tentativas de reserva ---");
        tentar(g, "CAR01", "Profa. Ana", "12/11/2026", "14:00", "16:00", "Visita técnica"); // ok
        tentar(g, "CAR01", "Prof. Carlos", "12/11/2026", "15:00", "17:00", "Prova");        // conflito
        tentar(g, "CAR01", "Prof. Carlos", "12/11/2026", "16:00", "17:00", "Reunião");      // ok (encosta)
        tentar(g, "CAR01", "Prof. Carlos", "13/11/2026", "08:00", "13:00", "Viagem");       // duração
        tentar(g, "CAR01", "Prof. Carlos", "13/11/2026", "17:00", "19:00", "Entrega");      // fora do horário
        tentar(g, "CAR01", "Prof. Carlos", "31/13/2026", "10:00", "11:00", "Teste");        // data inválida
        tentar(g, "CAR01", "Prof. Carlos", "13/11/2026", "abc", "11:00", "Teste");          // hora inválida
        tentar(g, "XXX99", "Prof. Carlos", "13/11/2026", "10:00", "11:00", "Teste");        // veículo inexistente
        tentar(g, "VAN01", "Profa. Ana", "12/11/2026", "08:00", "12:00", "Excursão");       // ok

        try {
            System.out.println("--- Agenda de 12/11/2026 ---");
            for (Reserva r : g.agenda("12/11/2026")) {
                System.out.println("  " + r);
            }
            System.out.println("--- Agenda de 12/11/2026 só do CAR01 ---");
            for (Reserva r : g.agenda("12/11/2026", "CAR01")) {
                System.out.println("  " + r);
            }

            System.out.println("--- Horas por veículo ---");
            for (ResumoOcupacao r : g.resumoOcupacao()) {
                System.out.format("  %s %-10s %.1f h%n", r.codigo(), r.nome(), r.horas());
            }
            System.out.println("Solicitantes distintos: " + g.solicitantesDistintos().size());

            System.out.println("--- Cancelar #1 e reservar de novo (RN7) ---");
            System.out.println("Cancelada: " + g.cancelar(1));
            tentar(g, "CAR01", "Prof. Carlos", "14/11/2026", "09:00", "10:00", "Reserva nova");
            g.cancelar(99); // não existe
        } catch (RegraDeReservaException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void tentar(GerenciadorReservas g, String codigo, String solicitante,
                               String data, String inicio, String fim, String finalidade) {
        try {
            Reserva r = g.reservar(codigo, solicitante, data, inicio, fim, finalidade);
            System.out.println("Confirmada: " + r);
        } catch (RegraDeReservaException e) {
            System.out.println("Não foi possível: " + e.getMessage());
        } catch (ConflitoDeHorarioException e) {
            System.out.println("Conflito: " + e.getMessage());
        }
    }
}