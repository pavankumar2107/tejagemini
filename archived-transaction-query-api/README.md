# Archived Transaction Query API

API Project used to communicate with the SPS_REPORTING schema to fetch archived data

## Shared Properties
## <!-- Request a port for this service -->
    spring.profiles.active=db.oracle
    server.port=9099
    tp-persistence.id-prefix=T
    
    spring.jackson.serialization.WRITE_DATES_AS_TIMESTAMPS = false
    
    #Alerting props
# <!-- Need to validate serviceName,serviceInstanceId,username and email-dls -->
    alerting.systemName=CPS
    alerting.serviceName=archived-trans-query
    alerting.serviceInstanceId=archived-trans-query_${PROCESS_INSTANCE_ID}
    alerting.smtp.host=mailrelay.chartercom.com
    alerting.smtp.port=25
    alerting.smtp.username=res-cps-alerting@charter.com
    alerting.smtp.password=
    alerting.smtp.enabled=true
    alerting.smtp.auth-required=false
    alerting.smtp.starttls-enable=false
    alerting.smtp.debug=false
    alerting.smtp.severity-based-email-dl.customer-impacting=res-cps-alerting@charter.com
    alerting.smtp.severity-based-email-dl.critical-service=res-cps-alerting@charter.com
    alerting.smtp.severity-based-email-dl.non-critical-service=res-cps-alerting@charter.com
    
    #Fallout props
##   <!-- Need to validate serviceName,serviceInstanceId,username and email-dls -->
    fallout.systemName=CPS
    fallout.serviceName=archived-trans-query
    fallout.serviceInstanceId=archived-trans-query_${PROCESS_INSTANCE_ID}
    fallout.smtp.host=mailrelay.chartercom.com
    fallout.smtp.port=25
    fallout.smtp.username=res-cps-itfallout@charter.com
    fallout.smtp.password=
    fallout.smtp.enabled=true
    fallout.smtp.auth-required=false
    fallout.smtp.starttls-enable=false
    fallout.smtp.debug=false
    fallout.smtp.severity-based-email-dl.critical=res-cps-itfallout@charter.com
    fallout.smtp.severity-based-email-dl.fatal=res-cps-itfallout@charter.com
    fallout.smtp.severity-based-email-dl.major=res-cps-itfallout@charter.com
    fallout.smtp.severity-based-email-dl.minor=res-cps-itfallout@charter.com
    fallout.smtp.severity-based-email-dl.warning=res-cps-itfallout@charter.com

## DB Properties (Live)
##   <!-- Need to validate this section -->
    tp-persistence.datasource.url=jdbc:oracle:thin:@//ora-dev27.corp.chartercom.com:1523/epst01d_svc.corp.chartercom.com
    tp-persistence.datasource.username=svc_spectrumpay
    tp-persistence.datasource.password=E_bhp2O_19_Q
    tp-persistence.datasource.driver-class-name=oracle.jdbc.OracleDriver
    tp-persistence.datasource.platform=oracle
    
    spring.jpa.show-sql=false
    spring.jpa.properties.hibernate.format_sql=true
    spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.Oracle12cDialect

## DB Properties (In-Memory)
##   <!-- Need to validate username and password -->
    tp-persistence.datasource.url=jdbc:h2:mem:tp-persistence;MODE=Oracle;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false
    tp-persistence.datasource.platform=h2
    tp-persistence.datasource.username=sa
    tp-persistence.datasource.password=
    tp-persistence.datasource.driver-class-name=org.h2.Driver
    
    spring.h2.console.enabled=true
    spring.h2.console.path=/h2-console
    
    spring.jpa.generate-ddl=true
    spring.jpa.hibernate.ddl-auto=create
    spring.jpa.properties.hibernate.id.new_generator_mappings=true
    spring.jpa.properties.hibernate.show_sql=true
    spring.jpa.properties.hibernate.use_sql_comments=false
    spring.jpa.properties.hibernate.format_sql=false

## Fallout and Alerting Message Configuration
##   <!-- Need to validate this section -->
Use these properties to define the strings that are used in fallout and alerting impacts, summaries, and suggest actions.

    archived-transaction-query-bl.fallout-alerting.transaction-query-failure-impact=Inability to retrieve/search for payment transactions or abandoned CC auths
