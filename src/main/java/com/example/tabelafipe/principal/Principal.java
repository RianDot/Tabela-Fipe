package com.example.tabelafipe.principal;

import com.example.tabelafipe.model.Dados;
import com.example.tabelafipe.service.ConsumirAPI;
import com.example.tabelafipe.service.ConverterDados;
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

      var json = consumo.obterDados(endereco);
      IO.println(json);

      var marcas = converter.obterLista(json, Dados.class);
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

      var buscaMarca = endereco + "/" + codigoMarca + "/models";

      buscaMarca = consumo.obterDados(buscaMarca);
      var listaMarcas = converter.obterLista(buscaMarca, Dados.class);

      listaMarcas.stream()
              .sorted(Comparator.comparing(Dados::code))
              .forEach(System.out::println);


        var urlModelos = endereco + "/" + codigoMarca + "/models";
        var jsonModelos = consumo.obterDados(urlModelos);
        var listaModelos = converter.obterLista(jsonModelos, Dados.class);

        listaModelos.stream()
                .sorted(Comparator.comparingInt(m -> Integer.parseInt(m.code())))
                .forEach(System.out::println);

        IO.println("Digite o Modelo desejado: ");
        var nomeModelo = ler.nextLine().trim();

        List<Dados> modelos = listaModelos.stream()
                .filter(m -> m.name().toLowerCase().contains(nomeModelo.toLowerCase()))
                .toList();

        IO.println("Modelos Filtrados: ");
        modelos.forEach(System.out::println);

  }
}

