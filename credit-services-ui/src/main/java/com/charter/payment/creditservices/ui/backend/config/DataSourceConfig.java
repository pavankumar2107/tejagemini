package com.charter.payment.creditservices.ui.backend.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@Slf4j
public class DataSourceConfig {
    @Bean
    @ConfigurationProperties(prefix = "ent.account.datasource")
    public DataSource spmDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public JdbcTemplate spmJdbcTemplate(){return new JdbcTemplate(spmDataSource());}

   }
