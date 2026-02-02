
package com.charter.payment.creditservices.ui.backend.config;

import com.charter.payment.client.config.ServiceConfigurationScannerConfigProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;


/**
 * Component responsible for  configured with a scheduler to automatically Fetch Batch error Fail percentage configurations from DB
 */

@Slf4j
@Component
@ComponentScan(basePackages = "com.charter.payment.client")
@EnableScheduling
@EnableAsync(proxyTargetClass = true)
@Import(ServiceConfigurationScannerConfigProperties.class)
public class PropertiesLoadConfig {

}
