package com.example.tabelafipe.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Veiculo(
        @JsonAlias ("vehicleType") String tipoDoVeiculo,
        @JsonAlias ("price") String valor,
        @JsonAlias ("brand") String marca,
        @JsonAlias ("model")String modelo,
        @JsonAlias ("modelYear")Integer ano,
        @JsonAlias ("fuel")String Combustivel,
        @JsonAlias ("codeFipe")String codigoFipe,
        @JsonAlias ("referenceMonth")String mesDeRefencia,
        @JsonAlias ("fuelAcronym")String autonomia

) {

    }

