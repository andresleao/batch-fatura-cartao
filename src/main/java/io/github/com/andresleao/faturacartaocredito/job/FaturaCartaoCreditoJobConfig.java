package io.github.com.andresleao.faturacartaocredito.job;

import io.github.com.andresleao.faturacartaocredito.config.JobCompletionListener;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableBatchProcessing
@RequiredArgsConstructor
public class FaturaCartaoCreditoJobConfig {

    private final JobRepository jobRepository;
    private final JobCompletionListener jobCompletionListener;

    @Bean("faturaCartaoCreditoJob")
    public Job faturaCartaoCreditoJob(Step faturaCartaoCreditoStep) {
        return new JobBuilder("faturaCartaoCreditoJob", jobRepository)
                .start(faturaCartaoCreditoStep)
                .listener(jobCompletionListener)
                .incrementer(new RunIdIncrementer())
                .build();
    }
}
