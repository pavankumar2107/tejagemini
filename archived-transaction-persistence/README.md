# Transaction Persistence

Provides persistence related operations for the primary CPS Archived Transaction store.

## Usage:

	<parent>
		<groupId>com.charter.payment</groupId>
		<artifactId>archived-transaction-persistence</artifactId>
		<version>1.0.0-SNAPSHOT</version>
	</parent>

The caller needs to add the following:

    @Import(TPConfig.class)

### Properties
    tp-persistence.id-prefix=T
#### Live
    tp-persistence.datasource.url=jdbc:oracle:thin:@//ora-dev27.corp.chartercom.com:1523/epst01d_svc.corp.chartercom.com
    tp-persistence.datasource.username=svc_spectrumpay
    tp-persistence.datasource.password=E_bhp2O_19_Q
    tp-persistence.datasource.driver-class-name=oracle.jdbc.OracleDriver
    tp-persistence.datasource.platform=oracle
    
    spring.jpa.show-sql=false
    spring.jpa.properties.hibernate.format_sql=true
    spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.Oracle12cDialect

#### Testing/In-Memory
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


## TODOs
- PaymentTransactionDAOImpl.updateAuthOnDeposit() needs to be reworked along the same lines as update() (see comment about "Hibernate will be the death of me..."
- PaymentTransactionDAOImpl PaymentTransactionResultDAOImpl, and UpdateDepositTransactionDAOImpl have been updated to detect db connection exceptions.  All other DAOs need to have the same done.
- Javadoc...especially TPConfig, and PersistenceTestHelper
