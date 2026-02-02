package com.charter.payment.archive.trans.query.api.config;

import com.charter.payment.api.common.PaymentAPIStarterConfig;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryBLConfig;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOpsProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@ComponentScan(basePackages = "com.charter.payment.common")
@Configuration
@Import({PaymentAPIStarterConfig.class, ArchivedTransactionQueryBLConfig.class})
@EnableConfigurationProperties(ArchivedTransactionQueryOpsProperties.class)
public class ArchivedTransactionQueryAPIConfig {
}
