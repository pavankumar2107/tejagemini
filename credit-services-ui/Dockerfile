FROM docker.corp.chartercom.com/jdk/scgp-alpine-azul:jdk17-17.0.8-r2
USER root
WORKDIR /apps
ADD target/credit-services*exec.jar credit-services-ui.jar
RUN chown -R 1001 /apps
USER 1001
ENTRYPOINT ["java" ,  "-Xms256m", "-Xmx1024m", "--add-opens", "java.base/java.io=ALL-UNNAMED", "-jar" , "/apps/credit-services-ui.jar"]

#ENTRYPOINT ["java", "-Djavax.net.ssl.trustStore=/apps/keystore.p12" , "-Djavax.net.ssl.trustStorePassword=AwZGYQUpucxE36R8wNenh2EX", "-jar", "/apps/credit-services-backend.jar" ]
#ADD src/main/resources/keys/keystore.p12 /apps/keystore.p12
#ADD conf/truststore_cpscowpp_dev.jks truststore_cpscowpp_dev.jks
#ADD conf/krb5.conf krb5.conf
#ENTRYPOINT ["java" , "-Djava.security.krb5.conf=/tmp/krb5.conf" ,  "-Xms256m", "-Xmx1024m" , "-jar" , "/tmp/onetime-payments-api.jar"]
#-Djavax.net.ssl.trustStore=/path/to/truststore.jks
#-Djavax.net.ssl.trustStorePassword=<password>
