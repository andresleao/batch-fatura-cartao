package io.github.com.andresleao.faturacartaocredito.domain;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FaturaCartaoCredito {
    private Cliente cliente;
    private CartaoCredito cartaoCredito;
    private List<Transacao> transacoes = new ArrayList<>();

    public Double getTotal() {
        var sum = transacoes
                .stream()
                .mapToDouble(Transacao::getValor)
                .reduce(0.0, Double::sum);

        System.out.println(String.format(
                "CLIENTE: %s: | FATURA TOTAL: %f",
                cliente.getNome(), sum
        ));

        return sum;
    }
}
