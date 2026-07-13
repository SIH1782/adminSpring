package com.sih1782final.admin.config;

import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.data.MongoPagingItemReader;
import org.springframework.batch.item.data.builder.MongoPagingItemReaderBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import com.sih1782final.admin.component.PublicationProcessor;
import com.sih1782final.admin.model.Titles;
import com.sih1782final.admin.model.Titles_sql;
import com.sih1782final.admin.model.Users;
import com.sih1782final.admin.model.Users_Sql;

@Configuration
public class BatchConfig {

    @Autowired
    private PublicationProcessor publicationProcessor;

    /**
     * Spawns a background thread automatically to run your pipelines
     * asynchronously when triggered by the controller.
     */
    @Bean
    public JobLauncher asyncjobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher jobLauncher = new TaskExecutorJobLauncher();
        jobLauncher.setJobRepository(jobRepository);
        jobLauncher.setTaskExecutor(new SimpleAsyncTaskExecutor());
        jobLauncher.afterPropertiesSet();
        return jobLauncher;
    }

    /**
     * Sequential orchestration: 
     * Runs migrateUsersStep FIRST. If COMPLETED, moves to migrationStep.
     */
    @Bean
    public Job doubleMigrationJob(JobRepository jobRepository, Step migrateUsersStep, Step migrationStep) {
        return new JobBuilder("doubleMigrationJob", jobRepository)
                .start(migrateUsersStep)
                .next(migrationStep) 
                .build();
    }

    // ==========================================
    // STEP 1: USER MIGRATION (WITH OVERWRITE)
    // ==========================================

    @Bean
    public Step migrateUsersStep(JobRepository jobRepository, 
                                  PlatformTransactionManager transactionManager,
                                  MongoPagingItemReader<Users> userReader, // Fixed type mismatch
                                  JdbcBatchItemWriter<Users_Sql> userWriter) {
        return new StepBuilder("migrateUsersStep", jobRepository)
                .<Users, Users_Sql>chunk(100, transactionManager) // Fixed generic bounds
                .reader(userReader)
                .processor(userProcessor()) 
                .writer(userWriter)
                .build();
    }

    @Bean
    public MongoPagingItemReader<Users> userReader(MongoTemplate mongoTemplate) {
        Map<String, Sort.Direction> sorts = new HashMap<>();
        sorts.put("_id", Sort.Direction.ASC);

        return new MongoPagingItemReaderBuilder<Users>()
                .name("userReader")
                .template(mongoTemplate)
                .targetType(Users.class) // Maps explicitly to your Users domain model
                .collection("users")       
                .jsonQuery("{}")
                .sorts(sorts)
                .pageSize(100)
                .build();
    }

    @Bean
    public ItemProcessor<Users, Users_Sql> userProcessor() {
        return item -> {
            if (item == null || item.getId() == null) {
                return null; 
            }

            Users_Sql sqlUser = new Users_Sql();
            
            sqlUser.setUserId(item.getId()); 
            sqlUser.setUid(item.getUid());
            sqlUser.setName(item.getName());
            sqlUser.setEmail(item.getEmail());
            sqlUser.setPhoneNumber(item.getPhoneNumber());
            sqlUser.setIsVerified(item.getIsVerified());
            
            sqlUser.setCreatedAt(item.getCreatedAt() != null ? item.getCreatedAt() : new java.util.Date());
            sqlUser.setUpdatedAt(item.getUpdatedAt() != null ? item.getUpdatedAt() : new java.util.Date());

            return sqlUser;
        };
    }

    @Bean
    public JdbcBatchItemWriter<Users_Sql> userWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Users_Sql>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("INSERT INTO admin_users (user_id, uid, name, email, phone_number, is_verified, created_at, updated_at) " +
                     "VALUES (:userId, :uid, :name, :email, :phoneNumber, :isVerified, :createdAt, :updatedAt) " +
                     "ON DUPLICATE KEY UPDATE uid=:uid, name=:name, email=:email, phone_number=:phoneNumber, " +
                     "is_verified=:isVerified, updated_at=:updatedAt")
                .dataSource(dataSource)
                .build();
    }

    // ==========================================
    // STEP 2: PUBLICATION MIGRATION (WITH OVERWRITE)
    // ==========================================

    @Bean
    public Step migrationStep(JobRepository jobRepository, 
                               PlatformTransactionManager transactionManager,
                               MongoPagingItemReader<Titles> reader,            
                               JdbcBatchItemWriter<Titles_sql> writer) {    
        return new StepBuilder("migrationStep", jobRepository)
                .<Titles, Titles_sql>chunk(100, transactionManager)        
                .reader(reader)
                .processor(publicationProcessor)                           
                .writer(writer)
                .build();
    }

    @Bean
    public MongoPagingItemReader<Titles> reader(MongoTemplate mongoTemplate) {
        Map<String, Sort.Direction> sorts = new HashMap<>();
        sorts.put("_id", Sort.Direction.ASC);

        return new MongoPagingItemReaderBuilder<Titles>()
                .name("mongoReader")
                .template(mongoTemplate)
                .targetType(Titles.class)
                .collection("titles") 
                .jsonQuery("{}")      
                .sorts(sorts)
                .pageSize(100)
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<Titles_sql> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Titles_sql>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                // Completed SQL query statement safely with full parameter mapping and overwrite rules
                .sql("INSERT INTO admin_publications (" +
                     "publication_id, title_code, title_name, hindi_title, " +
                     "register_serial_no, regn_no, state, publication_city_district, " +
                     "periodicity, area, pincode, submitted_at, submitted_by" +
                     ") VALUES (" +
                     ":publicationId, :titleCode, :titleName, :hindiTitle, " +
                     ":registerSerialNo, :regnNo, :state, :publicationCityDistrict, " +
                     ":periodicity, :area, :pincode, :submittedAt, :submittedByUser.userId" +
                     ") " +
                     "ON DUPLICATE KEY UPDATE title_code=:titleCode, title_name=:titleName, hindi_title=:hindiTitle, " +
                     "register_serial_no=:registerSerialNo, regn_no=:regnNo, state=:state, " +
                     "publication_city_district=:publicationCityDistrict, periodicity=:periodicity, " +
                     "area=:area, pincode=:pincode, submitted_at=:submittedAt, submitted_by=:submittedByUser.userId")
                .dataSource(dataSource)
                .build();
    }
}
