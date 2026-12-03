package br.edu.ifpe.reservas.app;

import br.edu.ifpe.reservas.modelo.carro;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.Van;

public class App {
    public static void main(String[] args) {
        carro carro = new carro("CAR01", "Fiat Argo", 4);
        Van van = new Van("VAN01", "Sprinter", 15);

        // Base: Carro, 12/11/2026, 14:00 às 16:00 (840 a 960 min)
        Reserva base = new Reserva(1, carro, "Profa. Ana", "12/11/2026", 840, 960, "Visita técnica");

        Reserva sobrepoe  = new Reserva(2, carro, "Prof. Carlos", "12/11/2026", 900, 1020, "Prova");
        Reserva encosta   = new Reserva(3, carro, "Prof. Carlos", "12/11/2026", 960, 1080, "Reunião");
        Reserva outroDia  = new Reserva(4, carro, "Prof. Carlos", "13/11/2026", 840, 960, "Aula");
        Reserva outroVeic = new Reserva(5, van,   "Prof. Carlos", "12/11/2026", 840, 960, "Excursão");

        System.out.println("Sobrepõe (esperado true):      " + base.conflitaCom(sobrepoe));
        System.out.println("Só encosta (esperado false):   " + base.conflitaCom(encosta));
        System.out.println("Outro dia (esperado false):    " + base.conflitaCom(outroDia));
        System.out.println("Outro veículo (esperado false):" + base.conflitaCom(outroVeic));
        System.out.println("Simétrico (esperado true):     " + sobrepoe.conflitaCom(base));
        System.out.println();
        System.out.println(base);
        System.out.println("CSV: " + base.paraCsv());
    }
}