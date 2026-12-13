package br.edu.ifpe.reservas.app;

import br.edu.ifpe.reservas.excecao.ConflitoDeHorarioException;
import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.carro;
import br.edu.ifpe.reservas.modelo.Onibus;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.ResumoOcupacao;
import br.edu.ifpe.reservas.modelo.Van;
import br.edu.ifpe.reservas.modelo.Veiculo;
import br.edu.ifpe.reservas.servico.GerenciadorReservas;

import java.util.ArrayList;
import java.util.Scanner;

public class app {

    private static final Scanner teclado = new Scanner(System.in);
    private static final GerenciadorReservas gerenciador = new GerenciadorReservas();

    public static void main(String[] args) {
        carregarExemplos();
        int opcao;
        do {
            System.out.format("%nVeículos: %d | Reservas: %d%n",
                gerenciador.totalVeiculos(), gerenciador.totalReservas());
            System.out.println("1. Cadastrar veículo   2. Listar veículos   3. Reservar");
            System.out.println("4. Cancelar reserva    5. Agenda do dia     6. Consultas");
            System.out.println("0. Sair");
            opcao = lerOpcao();

            switch (opcao) {
                case 1 -> cadastrarVeiculo();
                case 2 -> listarVeiculos();
                case 3 -> reservar();
                case 4 -> cancelar();
                case 5 -> agendaDoDia();
                case 6 -> consultas();
                case 0 -> System.out.println("Encerrando. Até logo!");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // Veículos de exemplo para a demonstração
    private static void carregarExemplos() {
        try {
            gerenciador.cadastrarVeiculo(new carro("CAR01", "Fiat Argo", 4));
            gerenciador.cadastrarVeiculo(new Van("VAN01", "Sprinter", 15));
            gerenciador.cadastrarVeiculo(new Onibus("ONI01", "Marcopolo", 42));
        } catch (RegraDeReservaException e) {
            System.out.println("Erro ao carregar exemplos: " + e.getMessage());
        }
    }

    private static int lerOpcao() {
        System.out.print("Opção: ");
        try {
            return Integer.parseInt(teclado.nextLine().strip());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String ler(String rotulo) {
        System.out.print(rotulo);
        return teclado.nextLine();
    }

    private static void cadastrarVeiculo() {
        System.out.println("Tipo: 1. Carro  2. Van  3. Onibus");
        int tipo = lerOpcao();
        String codigo = ler("Código: ");
        String nome = ler("Nome: ");
        try {
            int capacidade = Integer.parseInt(ler("Capacidade: ").strip());
            Veiculo veiculo = switch (tipo) {
                case 1 -> new carro(codigo, nome, capacidade);
                case 2 -> new Van(codigo, nome, capacidade);
                case 3 -> new Onibus(codigo, nome, capacidade);
                default -> null;
            };
            if (veiculo == null) {
                System.out.println("Tipo inválido.");
                return;
            }
            gerenciador.cadastrarVeiculo(veiculo);
            System.out.println("Veículo cadastrado: " + veiculo);
        } catch (NumberFormatException e) {
            System.out.println("Não foi possível: a capacidade deve ser um número inteiro.");
        } catch (IllegalArgumentException | RegraDeReservaException e) {
            System.out.println("Não foi possível: " + e.getMessage());
        }
    }

    private static void listarVeiculos() {
        for (Veiculo v : gerenciador.listarVeiculos()) {
            System.out.println("  " + v);
        }
    }

    private static void reservar() {
        String codigo = ler("Veículo (código): ");
        String solicitante = ler("Solicitante: ");
        String data = ler("Data (dd/MM/yyyy): ");
        String inicio = ler("Início (HH:mm): ");
        String fim = ler("Fim (HH:mm): ");
        String finalidade = ler("Finalidade: ");
        try {
            Reserva r = gerenciador.reservar(codigo, solicitante, data, inicio, fim, finalidade);
            System.out.println("Reserva confirmada: " + r);
        } catch (ConflitoDeHorarioException e) {
            System.out.println("Não foi possível: " + e.getMessage());
        } catch (RegraDeReservaException e) {
            System.out.println("Não foi possível: " + e.getMessage());
        }
    }

    private static void cancelar() {
        try {
            int numero = Integer.parseInt(ler("Número da reserva: ").strip());
            Reserva r = gerenciador.cancelar(numero);
            System.out.println("Reserva cancelada: " + r);
        } catch (NumberFormatException e) {
            System.out.println("Não foi possível: informe um número inteiro.");
        } catch (RegraDeReservaException e) {
            System.out.println("Não foi possível: " + e.getMessage());
        }
    }

    private static void agendaDoDia() {
        String data = ler("Data (dd/MM/yyyy): ");
        String codigo = ler("Veículo (Enter para todos): ").strip();
        try {
            // Usa a sobrecarga conforme o que foi digitado
            ArrayList<Reserva> lista = codigo.isEmpty()
                ? gerenciador.agenda(data)
                : gerenciador.agenda(data, codigo);
            if (lista.isEmpty()) {
                System.out.println("Nenhuma reserva nesse dia.");
            }
            for (Reserva r : lista) {
                System.out.println("  " + r);
            }
        } catch (RegraDeReservaException e) {
            System.out.println("Não foi possível: " + e.getMessage());
        }
    }

    private static void consultas() {
        System.out.println("Horas reservadas por veículo:");
        for (ResumoOcupacao r : gerenciador.resumoOcupacao()) {
            System.out.format("  %s %-12s %.1f h%n", r.codigo(), r.nome(), r.horas());
        }
        System.out.println("Solicitantes distintos: " + gerenciador.solicitantesDistintos().size());
    }
}