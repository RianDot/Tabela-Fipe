package com.example.tabelafipe.principal;

import com.example.tabelafipe.model.Dados;
import com.example.tabelafipe.model.Veiculo;
import com.example.tabelafipe.service.ConsumirAPI;
import com.example.tabelafipe.service.ConverterDados;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Principal {
    private Scanner ler = new Scanner(System.in);
    private final String Entrada = "https://fipe.parallelum.com.br/api/v2/";
    private ConsumirAPI consumo = new ConsumirAPI();
    private ConverterDados converter = new ConverterDados();

    public void exibirMenu() {
        var menu = """
            *** OPÇÕES ***
            Carro
            Moto
            Caminhão

            Digite uma das opções para consulta:
            """;

        String endereco = null;

        while (endereco == null) {
            System.out.println(menu);
            var opcao = ler.nextLine().trim().toLowerCase();

            if (opcao.contains("carr")) {
                endereco = Entrada + "cars/brands";
            } else if (opcao.contains("mot")) {
                endereco = Entrada + "motorcycles/brands";
            } else if (opcao.contains("caminh")) {
                endereco = Entrada + "trucks/brands";
            } else {
                System.out.println("Opção inválida! Digite Carro, Moto ou Caminhão.\n");
            }
        }

      var jsonMarcas = consumo.obterDados(endereco);
      var marcas = converter.obterLista(jsonMarcas, Dados.class);
      marcas.stream()
              .sorted(Comparator.comparing(Dados::code))
              .forEach(System.out::println);

      int codigoMarca;

      while (true) {
          IO.println("agora digite o código da Marca desejada: ");
          try {
              codigoMarca = Integer.parseInt(ler.nextLine().trim());
              break;
          } catch (NumberFormatException e) {
              IO.println("Entrada inválida! Digite o CÓDIGO numérico da marca, não o nome.");
          }
      }

        var urlModelos = endereco + "/" + codigoMarca + "/models";
        var jsonModelos = consumo.obterDados(urlModelos);
        var listaModelos = converter.obterLista(jsonModelos, Dados.class);

        listaModelos.stream()
                .sorted(Comparator.comparingInt(m -> Integer.parseInt(m.code())))
                .forEach(System.out::println);

        IO.println("Digite o Modelo desejado: ");
        var nomeModelo = ler.nextLine().trim();

        List<Dados> modelos = listaModelos.stream()
                .filter(m -> m.name().toLowerCase().contains(nomeModelo))
                .sorted(Comparator.comparingInt(m -> Integer.parseInt(m.code())))
                .toList();

        if (modelos.isEmpty()) {
            System.out.println("Nenhum modelo encontrado!");
            return;
        }

        IO.println("Modelos Filtrados: ");
        modelos.forEach(System.out::println);

        String codigoModelo;
        while (true) {
            IO.println("Digite o código Modelo desejado: ");
            var digitado = ler.nextLine().trim();

            boolean existe = modelos.stream().anyMatch(m -> m.code().equals(digitado));
            if (existe) {
                codigoModelo = digitado;
                break;
            }
            IO.println("Código inválido! Digite um dos códigos listados acima");
        }

        var urlAnos = endereco + "/" + codigoMarca + "/Models/" + codigoModelo + "/years";
        IO.println("DEBUG url anos: " + urlAnos);

        var jsonAnos = consumo.obterDados(urlAnos);
        List<Dados> anos = converter.obterLista(jsonAnos, Dados.class);

        List<Veiculo> veiculos = new ArrayList<>();
        for (Dados ano : anos) {
            var urlVeiculo = urlAnos + "/" + ano.code();
            var jsonVeiculo = consumo.obterDados(urlVeiculo);
            veiculos.add(converter.converterDados(jsonVeiculo, Veiculo.class));
        }
        IO.println("\nVeiculos Filtrados: ");
        veiculos.forEach(System.out::println);
}
}
