package io.github.com.andresleao.faturacartaocredito.processor;

import io.github.com.andresleao.faturacartaocredito.domain.Cliente;
import io.github.com.andresleao.faturacartaocredito.domain.FaturaCartaoCredito;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.validator.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CarregarDadosClienteProcessor implements ItemProcessor<FaturaCartaoCredito, FaturaCartaoCredito> {

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public FaturaCartaoCredito process(FaturaCartaoCredito fatura) throws Exception {
        String uri = String.format(
            "http://my-json-server.typicode.com/giuliana-bezerra/demo/profile/%d",
            fatura.getCliente().getId()
        );

        ResponseEntity<Cliente> response = restTemplate.getForEntity(uri, Cliente.class);

        if (response.getStatusCode() != HttpStatus.OK) {
            throw new ValidationException("Cliente não encontrado!");
        }

        fatura.setCliente(response.getBody());

        Cliente clienteCompleto = response.getBody();
        System.out.println("Cliente carregado: " + clienteCompleto.getNome());

        return fatura;
    }
}
