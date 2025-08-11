package io.github.com.andresleao.faturacartaocredito.domain;

import lombok.Data;

@Data
public class Cliente {
    private Integer id;
    private String nome;
    private String endereco;
}
