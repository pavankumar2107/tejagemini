package com.charter.payment.archive.persist;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import javax.sql.DataSource;

@Configuration
@EnableConfigurationProperties(TestProperties.class)
@ComponentScan
public class TestConfig {
    private final TestProperties testProperties;

    public TestConfig(TestProperties testProperties) {
        this.testProperties = testProperties;
    }

    @Bean(name = "test-persistence-datasource")
    public DataSource testDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(testProperties.getDatasource().getUrl());
        config.setPassword(testProperties.getDatasource().getPassword());
        config.setUsername(testProperties.getDatasource().getUsername());
        config.setMaximumPoolSize(testProperties.getDatasource().getMaximumPoolSize());
        testProperties.getDatasource().getProperties().forEach(config::addDataSourceProperty);
        return new HikariDataSource( config );
    }

    @Bean(name = "test-jdbc-template")
    public NamedParameterJdbcTemplate testJdbcTemplate(@Qualifier("test-persistence-datasource") DataSource ds) {
        return new NamedParameterJdbcTemplate(ds);
    }

}
