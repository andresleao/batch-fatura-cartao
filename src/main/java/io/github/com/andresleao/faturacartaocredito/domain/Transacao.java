package io.github.com.andresleao.faturacartaocredito.domain;

import lombok.Data;

import java.util.Date;

@Data
public class Transacao {
    private Integer id;
    private CartaoCredito cartaoCredito;
    private String descricao;
    private Double valor;
    private Date data;
}
