package io.github.com.andresleao.faturacartaocredito.step;

import io.github.com.andresleao.faturacartaocredito.domain.FaturaCartaoCredito;
import io.github.com.andresleao.faturacartaocredito.domain.Transacao;
import io.github.com.andresleao.faturacartaocredito.reader.FaturaCartaoCreditoReader;
import io.github.com.andresleao.faturacartaocredito.writer.TotalTransacoesFooterCallback;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.ItemWriteListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class FaturaCartaoCreditoStepConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager platformTransactionManager;

    @Bean("faturaCartaoCreditoStep")
    public Step faturaCartaoCreditoStep(
        ItemStreamReader<Transacao> lerTransacoesReader,
        ItemProcessor<FaturaCartaoCredito, FaturaCartaoCredito> carregarDadosClienteProcessor,
        @Qualifier("faturaCartaoCreditoFileWriter") ItemWriter<FaturaCartaoCredito> escreverFaturaCartaoCreditoWriter,
        @Qualifier("footerCallback") TotalTransacoesFooterCallback listener
    ) {
        return new StepBuilder("faturaCartaoCreditoStep", jobRepository)
                .<FaturaCartaoCredito, FaturaCartaoCredito>chunk(1, platformTransactionManager)
                .reader(new FaturaCartaoCreditoReader(lerTransacoesReader)) // Agrupa as transacoes em uma única fatura
                .processor(carregarDadosClienteProcessor) // buscar dados do cliente em outro sistema
                .writer(escreverFaturaCartaoCreditoWriter)
                .listener((ItemWriteListener<FaturaCartaoCredito>) listener)
                .listener((StepExecutionListener) listener)
                //.listener(footerCallback)
                .build();
    }
}
