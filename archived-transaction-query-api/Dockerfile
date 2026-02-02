FROM docker.corp.chartercom.com/jdk/scgp-alpine-azul:jdk17-17.0.8-r2
USER root
WORKDIR /apps

ADD config/krb5.conf krb5.conf
ADD config/truststore.jks truststore.jks
ADD config/svc-bd-cpscowpp-dev.keytab svc-bd-cpscowpp-dev.keytab
ADD config/svc-bd-cpscowpp-uat.keytab svc-bd-cpscowpp-uat.keytab
ADD config/svc-bd-cpscowpp-prod.keytab svc-bd-cpscowpp-prod.keytab
ADD archived-transaction-query-api-rest/target/archived-transaction-query-api*exec.jar archived-transaction-query-api.jar
RUN chown -R 1001 /apps/*
USER 1001
ENTRYPOINT ["java" , "-Djava.security.krb5.conf=/apps/krb5.conf" ,  "-Xms256m", "-Xmx1024m" , "-jar" , "--add-opens", "java.base/java.io=ALL-UNNAMED", "/apps/archived-transaction-query-api.jar" ]

