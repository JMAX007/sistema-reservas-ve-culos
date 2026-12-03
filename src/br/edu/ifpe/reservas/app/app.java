package br.edu.ifpe.reservas.app;

import br.edu.ifpe.reservas.modelo.carro;
import br.edu.ifpe.reservas.modelo.Onibus;
import br.edu.ifpe.reservas.modelo.Van;
import br.edu.ifpe.reservas.modelo.Veiculo;

public class App {
    public static void main(String[] args) {
        Veiculo[] frota = {
            new carro("car01", "Fiat Argo", 4),
            new Van("VAN01", "Sprinter", 15),
            new Onibus("ONI01", "Marcopolo", 42)
        };

        for (Veiculo v : frota) {
            System.out.println(v);
            System.out.println(String.format("  Funciona das %02d:%02d às %02d:%02d, máximo %d min",
                v.aberturaMinutos() / 60, v.aberturaMinutos() % 60,
                v.fechamentoMinutos() / 60, v.fechamentoMinutos() % 60,
                v.duracaoMaximaMinutos()));
            System.out.println("  CSV: " + v.paraCsv());
        }
    }
}