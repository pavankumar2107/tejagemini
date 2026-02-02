package com.charter.payment.archive.persist.config;

import com.charter.payment.archive.persist.repository.BaseRepository;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateProperties;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateSettings;
import org.springframework.boot.autoconfigure.orm.jpa.JpaBaseConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.autoconfigure.transaction.TransactionManagerCustomizers;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.persistenceunit.PersistenceManagedTypes;
import org.springframework.orm.jpa.persistenceunit.PersistenceManagedTypesScanner;
import org.springframework.orm.jpa.vendor.AbstractJpaVendorAdapter;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.jta.JtaTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
@Configuration
@ComponentScan
@EnableConfigurationProperties(ATPProperties.class)
public class ATPConfig {
    private final ATPProperties properties;

    public ATPConfig(ATPProperties properties) {
        this.properties = properties;
    }

    @Primary
    @Bean(name = "atp-datasource")
    public DataSource atpDataSource() {

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(properties.getDatasource().getUrl());
        config.setPassword(properties.getDatasource().getPassword());
        config.setUsername(properties.getDatasource().getUsername());
        config.setMaximumPoolSize(properties.getDatasource().getMaximumPoolSize());
        properties.getDatasource().getProperties().forEach(config::addDataSourceProperty);

        //return DataSourceBuilder.create().build();
        HikariDataSource dataSource = new HikariDataSource( config );

        return dataSource;
    }

    @Configuration
    @EntityScan("com.charter.payment.archive.persist.domain")
    @EnableJpaRepositories(
            basePackageClasses = BaseRepository.class,
            entityManagerFactoryRef = "atp-entity-manager",
            transactionManagerRef = "atp-transaction-manager")
    static class TPHibernateJpaConfiguration extends JpaBaseConfiguration {

        private HibernateProperties hibernateProperties;
        private ATPProperties atpProperties;

        public TPHibernateJpaConfiguration(DataSource dataSource, JpaProperties properties,
                                           HibernateProperties hibernateProperties, ATPProperties atpProperties,
                                           ObjectProvider<JtaTransactionManager> jtaTransactionManager) {
            super(dataSource, properties, jtaTransactionManager);
            this.hibernateProperties = hibernateProperties;
            this.atpProperties = atpProperties;
        }

        @Override
        @Bean(name = "atp-transaction-manager")
        @Primary
        public PlatformTransactionManager transactionManager(ObjectProvider<TransactionManagerCustomizers> transactionManagerCustomizers) {
            return super.transactionManager(transactionManagerCustomizers);
        }

        @Bean(name = "atp-transaction-template")
        @Primary
        public TransactionTemplate tpTransactionTemplate(@Qualifier("atp-transaction-manager") PlatformTransactionManager transactionManager) {
            return new TransactionTemplate(transactionManager);
        }

        @Override
        @Bean(name = "atp-entity-manager")
        @Primary
        public LocalContainerEntityManagerFactoryBean entityManagerFactory(EntityManagerFactoryBuilder factoryBuilder, @Qualifier("atp-persistence-types") PersistenceManagedTypes persistenceManagedTypes) {
            LocalContainerEntityManagerFactoryBean fromParent = super.entityManagerFactory(factoryBuilder, persistenceManagedTypes);
            fromParent.setPersistenceUnitName("atp-persistence");
            return fromParent;
        }
        @Bean(name = "atp-persistence-types")
        @Primary
        static PersistenceManagedTypes persistenceManagedTypes(BeanFactory beanFactory, ResourceLoader resourceLoader) {
            String[] packagesToScan = new String[]{ "com.charter.payment.archive.persist.domain"};
            log.info("Configuring persistence to scan '{}'...", packagesToScan);
            return (new PersistenceManagedTypesScanner(resourceLoader)).scan(packagesToScan);
        }

        @Override
        protected AbstractJpaVendorAdapter createJpaVendorAdapter() {
            return new HibernateJpaVendorAdapter();
        }

        @Override
        protected Map<String, Object> getVendorProperties() {
            Supplier<String> defaultDdlAuto = () -> {
                if (!EmbeddedDatabaseConnection.isEmbedded(getDataSource())) {
                    return "none";
                } else {
                    return "create-drop";
                }
            };
            return new LinkedHashMap<>(hibernateProperties.determineHibernateProperties(getProperties().getProperties(),
                    new HibernateSettings().ddlAuto(defaultDdlAuto)));
        }

    }
}
