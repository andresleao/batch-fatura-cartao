package io.github.com.andresleao.faturacartaocredito.writer;

import io.github.com.andresleao.faturacartaocredito.domain.FaturaCartaoCredito;
import org.springframework.batch.core.ItemWriteListener;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.file.FlatFileFooterCallback;

import java.io.IOException;
import java.io.Writer;
import java.text.NumberFormat;

public class TotalTransacoesFooterCallback implements FlatFileFooterCallback, ItemWriteListener<FaturaCartaoCredito>, StepExecutionListener {
    private Double total = 0.0;

    @Override
    public void beforeWrite(Chunk<? extends FaturaCartaoCredito> faturas) {
        total = 0.0;

        for (FaturaCartaoCredito fatura : faturas) {
            total += fatura.getTotal();
        }
    }

    @Override
    public void writeFooter(Writer writer) throws IOException {
        String valorFormatado = NumberFormat.getCurrencyInstance().format(total);
        valorFormatado = valorFormatado.replace('\u00A0', ' ');

        writer.write(String.format("\n%121s", "Total: " + valorFormatado));
    }

//    @Override
//    public void beforeStep(StepExecution stepExecution) {
//        total = 0.0;
//    }

//    @Override
//    public ExitStatus afterStep(StepExecution stepExecution) {
//        total = 0.0;
//        return stepExecution.getExitStatus();
//    }
}







