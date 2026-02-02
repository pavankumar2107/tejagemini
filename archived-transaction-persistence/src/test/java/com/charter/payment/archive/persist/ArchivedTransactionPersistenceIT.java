package com.charter.payment.archive.persist;

import static org.assertj.core.api.Assertions.assertThat;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.SoftAssertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureDataJpa;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@AutoConfigureDataJpa
@SpringBootTest(classes = {TestConfig.class, TestProperties.class})
public class ArchivedTransactionPersistenceIT {
    private org.h2.tools.Server webServer;
    private org.h2.tools.Server server;
    private SoftAssertions softly;

    @Autowired
    private TestProperties testProperties;

    @Qualifier("atp-jdbc-template")
    NamedParameterJdbcTemplate atpJdbcTemplate;

    @Before
    @SneakyThrows
    public void setup() {
        softly = new SoftAssertions();
        try {
            this.webServer = org.h2.tools.Server.createWebServer("-webPort", "8082", "-tcpAllowOthers").start();
            this.server = org.h2.tools.Server.createTcpServer("-tcpPort", "9093", "-tcpAllowOthers").start();
        } catch (Exception e) {
            log.error("Failed to instantiate H2 web server!");
        }
    }

    @After
    public void teardown() {
        softly.assertAll();
        if (this.webServer != null) try {
            this.webServer.stop();
            this.server.stop();
        } catch (Exception e) {
            log.error("Failed to shutdown H2 web server!");
        }
    }

    @Test
    public void testProperties() {
        assertThat(testProperties.getDatasource()).isNotNull();
    }



}
