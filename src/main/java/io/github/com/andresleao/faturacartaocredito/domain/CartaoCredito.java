package io.github.com.andresleao.faturacartaocredito.domain;

import lombok.Data;

@Data
public class CartaoCredito {
    private Integer numeroCartaoCredito;
    private Cliente cliente;
}
