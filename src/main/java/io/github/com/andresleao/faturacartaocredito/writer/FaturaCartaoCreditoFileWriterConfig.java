package io.github.com.andresleao.faturacartaocredito.writer;

import io.github.com.andresleao.faturacartaocredito.domain.FaturaCartaoCredito;
import io.github.com.andresleao.faturacartaocredito.domain.Transacao;
import org.springframework.batch.item.file.FlatFileHeaderCallback;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.MultiResourceItemWriter;
import org.springframework.batch.item.file.ResourceSuffixCreator;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.builder.MultiResourceItemWriterBuilder;
import org.springframework.batch.item.file.transform.LineAggregator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import java.io.IOException;
import java.io.Writer;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;

@Configuration
public class FaturaCartaoCreditoFileWriterConfig {

    @Value("${file-path.base}")
    private String basePath;

    @Bean("faturaCartaoCreditoFileWriter")
    public MultiResourceItemWriter<FaturaCartaoCredito> faturaCartaoCreditoFileWriter(
        @Qualifier("footerCallback") TotalTransacoesFooterCallback footerCallback
    ) {
        return new MultiResourceItemWriterBuilder<FaturaCartaoCredito>()
                .name("faturaCartaoCreditoFileWriter")
                .resource(new FileSystemResource(basePath + "/fatura"))
                .itemCountLimitPerResource(1)
                .resourceSuffixCreator(index -> (Math.max(index, 1)) + ".txt")
                .delegate(faturaCartaoCreditoFile(footerCallback))
                .build();
    }

    private ResourceSuffixCreator suffixCreator() {
        return new ResourceSuffixCreator() {

            @Override
            public String getSuffix(int index) {
                return index + ".txt";
            }
        };
    }

    private FlatFileItemWriter<FaturaCartaoCredito> faturaCartaoCreditoFile(TotalTransacoesFooterCallback footerCallback) {
        return new FlatFileItemWriterBuilder<FaturaCartaoCredito>()
                .name("faturaCartaoCreditoFile")
                .lineAggregator(lineAggregator())
                .headerCallback(headerCallback())
                .footerCallback(footerCallback)
                .build();
    }

    private LineAggregator<FaturaCartaoCredito> lineAggregator() {
        return new LineAggregator<FaturaCartaoCredito>() {
            @Override
            public String aggregate(FaturaCartaoCredito faturaCartaoCredito) {
                StringBuilder writer = new StringBuilder();
                writer.append(String.format("Nome: %s\n", faturaCartaoCredito.getCliente().getNome()));
                writer.append(String.format("Endereço: %s\n\n\n", faturaCartaoCredito.getCliente().getEndereco()));
                writer.append(String.format("Fatura completa do cartão: %d\n", faturaCartaoCredito.getCartaoCredito().getNumeroCartaoCredito()));
                writer.append("---------------------------------------------------------------------------------------------------------------------\n");
                writer.append("DATA DESCRIÇÃO VALOR \n");
                writer.append("---------------------------------------------------------------------------------------------------------------------\n");

                for (Transacao transacao: faturaCartaoCredito.getTransacoes()) {
                    String valorFormatado = NumberFormat.getCurrencyInstance().format(transacao.getValor());
                    valorFormatado = valorFormatado.replace('\u00A0', ' ');

                    writer.append(
                        String.format(
                            "\n[%10s] %-80s - %s",
                            new SimpleDateFormat("dd/MM/yyyy").format(transacao.getData()),
                            transacao.getDescricao(),
                            valorFormatado
                        )
                    );
                }

                return writer.toString();
            }
        };
    }

    private FlatFileHeaderCallback headerCallback() {
        return new FlatFileHeaderCallback() {
            @Override
            public void writeHeader(Writer writer) throws IOException {
                writer.append(String.format("%121s\n", "Cartão XPRO"));
                writer.append(String.format("%121s\n\n", "Rua Street Rue, 131"));
            }
        };
    }

    @Bean("footerCallback")
    public TotalTransacoesFooterCallback footerCallback() {
        return new TotalTransacoesFooterCallback();
    }
}
