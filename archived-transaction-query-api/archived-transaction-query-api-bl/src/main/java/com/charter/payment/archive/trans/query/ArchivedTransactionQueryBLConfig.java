package com.charter.payment.archive.trans.query;

import com.charter.payment.archive.persist.config.ATPConfig;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@ComponentScan
@Configuration
@Import(ATPConfig.class)
public class ArchivedTransactionQueryBLConfig {
}
