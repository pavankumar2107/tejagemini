package com.charter.payment.creditservices.ui.backend.config;

import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static java.util.Objects.isNull;

@Configuration
public class EmbeddedTomcatConfiguration {
    private Integer nonSecurePort;

    @Autowired
    public EmbeddedTomcatConfiguration(CreditServicesUIBackendProperties properties) {
        this.nonSecurePort = properties.getNonSecurePort();
    }

    @Bean
    public TomcatServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory(); //{
            //@Override
            //protected void postProcessContext(Context context) {
            //    SecurityConstraint securityConstraint = new SecurityConstraint();
            //    securityConstraint.setUserConstraint("CONFIDENTIAL");
            //    SecurityCollection collection = new SecurityCollection();
            //    collection.addPattern("/*");
            //    securityConstraint.addCollection(collection);
            //    context.addConstraint(securityConstraint);
            //}
        //};

        Connector[] additionalConnectors = this.add_http_port();

        if (additionalConnectors != null && additionalConnectors.length > 0) {
            tomcat.addAdditionalTomcatConnectors(additionalConnectors);
        }

        return tomcat;
    }

    // TODO: Javadoc... What does this do?
    private Connector[] add_http_port() {
        if (isNull(nonSecurePort)) {
            return null;
        }

        Connector connector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
        connector.setScheme("http");
        connector.setPort(nonSecurePort);

        return new Connector[]{connector};
    }
}