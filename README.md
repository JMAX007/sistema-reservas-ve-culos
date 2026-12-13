# Sistema de Reservas de Veículos do Campus

Projeto da 2ª Unidade de Programação Orientada a Objetos com Java 25 LTS (IFPE).
Programa de linha de comando que cadastra veículos do campus, aceita reservas,
recusa as que violam as regras e mostra a agenda do dia.

**Integrantes:** João Matheus e Matheus Chaves
**Domínio escolhido:** Veículos do campus (superclasse `Veiculo`, subclasses `Carro`, `Van` e `Onibus`)

## Como compilar e executar

Linux e macOS:

```
javac -d out $(find src -name '*.java')
java -cp out br.edu.ifpe.reservas.app.App
```

Windows (PowerShell):

```
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out br.edu.ifpe.reservas.app.App
```

Requisito: JDK 25. Apenas a biblioteca padrão, sem frameworks nem bibliotecas externas.
Se os acentos saírem errados no terminal do Windows, rode `chcp 65001` antes.

## Estrutura de pacotes

| Pacote | Conteúdo |
|---|---|
| `modelo` | `Veiculo` (abstrata), `Carro`, `Van`, `Onibus`, `Reserva`, `Exportavel` (interface), `ResumoOcupacao` (record) |
| `excecao` | `RegraDeReservaException`, `ConflitoDeHorarioException` |
| `servico` | `GerenciadorReservas` (regras de negócio e consultas) |
| `app` | `App` (menu e interação com o usuário) |

## Limites por tipo de veículo

| Tipo | Duração máxima | Funcionamento |
|---|---|---|
| Carro | 4 horas | 07:00 às 18:00 |
| Van | 8 horas | 06:00 às 20:00 |
| Onibus | 12 horas | 05:00 às 22:00 |

## Regras implementadas

- Veículo com código único, nome e capacidade maior que zero.
- Reserva com número, veículo, solicitante, data, início, fim e finalidade.
- O fim deve ser depois do início, no mesmo dia (horários digitados como `HH:mm`).
- Data digitada como `dd/MM/yyyy`, validada com `split` e `Integer.parseInt`.
- Duas reservas do mesmo veículo no mesmo dia não podem se sobrepor
  (terminar às 16:00 e começar às 16:00 não é conflito).
- Duração máxima e horário de funcionamento definidos por cada tipo de veículo.
- Cancelamento pelo número; o próximo número é o maior existente mais um.
- Consultas: agenda do dia (de todos os veículos ou de um), total de horas por veículo
  e quantidade de solicitantes distintos.
- Entradas inválidas são recusadas com mensagem, sem encerrar o programa.

## Decisões de projeto

- `Veiculo` é abstrata e define quatro métodos abstratos (`tipo`, `duracaoMaximaMinutos`,
  `aberturaMinutos`, `fechamentoMinutos`). Cada subclasse os sobrescreve, então as regras
  de limite funcionam por polimorfismo, sem `if` ou `switch` sobre o tipo.
- `Veiculo` e `Reserva` implementam a interface `Exportavel` (`paraCsv()`).
- Os atributos são `private` e os objetos são validados no construtor.
- As regras de negócio ficam em `GerenciadorReservas`; a classe `App` só lê e mostra dados.
- As exceções são lançadas no serviço e tratadas somente no menu.
- Reservas em `ArrayList`, veículos em `HashMap` por código, total de minutos por veículo
  em `HashMap` e solicitantes distintos em `HashSet`.
- Há um método sobrecarregado (`agenda(data)` e `agenda(data, codigo)`) e um `record`
  (`ResumoOcupacao`).
- As reservas são guardadas em minutos desde a meia-noite e a data como texto.
- Os veículos `CAR01`, `VAN01` e `ONI01` são cadastrados ao iniciar, para a demonstração.

## Extras implementados

(Preencher somente com o que estiver funcionando.)

## Limitações conhecidas

- Os dados ficam apenas na memória e são perdidos ao fechar o programa
  (a persistência em CSV é desejada e ainda não foi implementada).
- A data aceita dia de 1 a 31 sem conferir o calendário, então `31/02/2026` passa.
  A validação completa de datas é o conteúdo do capítulo 14.

## Uso de ferramentas de IA

- **Claude Pro:** apoio na escrita e na revisão do código.
- **DeepSeek e ChatGPT:** elaboração de prompts, explicações de conceitos e tudo o que
  não envolveu código.

A dupla estudou o código gerado, testou o programa e consegue explicá-lo.