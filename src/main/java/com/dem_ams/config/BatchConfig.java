package com.dem_ams.config;

public class BatchConfig {

//    private final LeaseRepository leaseRepository;
//
//    public BatchConfig(LeaseRepository leaseRepository) {
//        this.leaseRepository = leaseRepository;
//    }
//
//    @Bean
//    public LeaseStatusProcessor leaseStatusProcessor() {
//        return new LeaseStatusProcessor(leaseRepository);
//    }
//
//    @Bean
//    public JdbcBatchItemWriter<Lease> writer(DataSource dataSource) {
//        return new JdbcBatchItemWriterBuilder<Lease>()
//                .dataSource(dataSource)
//                .sql("UPDATE leases SET status = :EXPIRED WHERE due_date <= :CURRENT_DATE")
//                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
//                .beanMapped()
//                .build();
//    }
//
//    @Bean
//    public Job importUserJob(JobRepository jobRepository, Step step1, JobCompletionNotificationListener listener) {
//        return new JobBuilder(jobRepository)
//                .listener(listener)
//                .start(step1)
//                .build();
//    }
//
//    @Bean
//    public Step step1(JobRepository jobRepository, DataSourceTransactionManager transactionManager,
//                    LeaseStatusProcessor processor, JdbcBatchItemWriter<Lease> writer) {
//        return new StepBuilder(jobRepository)
//                .<Lease, Lease>chunk(3)
//                .transactionManager(transactionManager)
//                .processor(processor)
//                .writer(writer)
//                .build();
//    }
}
