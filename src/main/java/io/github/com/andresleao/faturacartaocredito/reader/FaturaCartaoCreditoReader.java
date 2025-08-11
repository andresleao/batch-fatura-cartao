package io.github.com.andresleao.faturacartaocredito.reader;

import io.github.com.andresleao.faturacartaocredito.domain.FaturaCartaoCredito;
import io.github.com.andresleao.faturacartaocredito.domain.Transacao;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.ItemStreamReader;

@RequiredArgsConstructor
public class FaturaCartaoCreditoReader implements ItemStreamReader<FaturaCartaoCredito> {

    private final ItemStreamReader<Transacao> delegate;
    private Transacao currentTransaction; // guarda a próxima transação a processar

    @Override
    public FaturaCartaoCredito read() throws Exception {
        // Se currentTransaction for null, faz a primeira leitura
        if (currentTransaction == null) {
            currentTransaction = delegate.read();
        }

        if (currentTransaction == null) {
            return null; // sem mais dados
        }

        FaturaCartaoCredito faturaCartaoCredito = new FaturaCartaoCredito();
        faturaCartaoCredito.setCartaoCredito(currentTransaction.getCartaoCredito());
        faturaCartaoCredito.setCliente(currentTransaction.getCartaoCredito().getCliente());
        faturaCartaoCredito.getTransacoes().add(currentTransaction);

        // Avança para a próxima transação
        currentTransaction = delegate.read();

        // Enquanto a próxima transação pertencer ao mesmo cartão, adiciona à fatura
        while (
                currentTransaction != null
                && currentTransaction.getCartaoCredito().getNumeroCartaoCredito()
                        .equals(faturaCartaoCredito.getCartaoCredito().getNumeroCartaoCredito())
        ) {
            faturaCartaoCredito.getTransacoes().add(currentTransaction);
            currentTransaction = delegate.read();
        }

        return faturaCartaoCredito;
    }

    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        delegate.open(executionContext);
    }

    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        delegate.update(executionContext);
    }

    @Override
    public void close() throws ItemStreamException {
        delegate.close();
    }
}
