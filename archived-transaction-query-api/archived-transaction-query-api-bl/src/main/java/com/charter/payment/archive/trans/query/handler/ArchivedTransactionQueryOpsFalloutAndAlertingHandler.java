package com.charter.payment.archive.trans.query.handler;

import com.charter.alerting.client.Alerting;
import com.charter.fallout.client.Fallout;
import com.charter.payment.archive.persist.exception.DatabaseConnectionException;
import com.charter.payment.archive.persist.exception.PersistException;
import com.charter.payment.archive.persist.exception.PersistValidationException;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOpsImpl;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOpsProperties;
import com.charter.payment.bl.common.rest.handler.FalloutAndAlertingHandler;
import com.charter.payment.common.IdGenerator;
import com.charter.payment.common.Service;
import com.charter.payment.common.exception.SystemException;
import com.charter.payment.common.exception.SystemResourceUnavailableException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.charter.alerting.domain.AlertSeverity.CUSTOMER_IMPACTING;
import static com.charter.alerting.domain.AlertType.*;
import static com.charter.alerting.domain.AlertType.SERVICE_ERROR;

@Component
public class ArchivedTransactionQueryOpsFalloutAndAlertingHandler extends FalloutAndAlertingHandler {

    private ArchivedTransactionQueryOpsProperties.FalloutAlerting properties;

    @Autowired
    public ArchivedTransactionQueryOpsFalloutAndAlertingHandler(Alerting alerting, Fallout fallout,
                                                                ArchivedTransactionQueryOpsProperties properties)
    {
        super(alerting, fallout, ArchivedTransactionQueryOpsImpl.class);

        this.properties = properties.getFalloutAlerting();
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve a payment transaction
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException searchArchivedPaymentTransactionsException(Exception e) {
        return handleTransactionPersistenceException(e, "ATQSRAPTR.001", "retrieve archived payment transactions",
                "ArchivedTransactionQueryOpsImpl::searchArchivedPaymentTransactions");
    }
    public SystemException searchArchivedPaymentTransactionsViewException(Exception e) {
        return handleTransactionPersistenceException(e, "ATEVRAPTR.001", "retrieve archived payment transactions",
                "ArchivedTransactionViewQueryOpsImpl::searchArchivedPaymentTransactionException");
    }
    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived chargeback transactions
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedChargebackTransactionsException(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFACBTR.001", "retrieve archived chargeback transactions",
                "ArchivedTransactionQueryOpsImpl::fetchArchivedChargebackTransactions");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived refund transactions
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedRefundTransactionsException(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFARFTR.001", "retrieve archived refund transactions",
                "ArchivedTransactionQueryOpsImpl::fetchArchivedRefundTransactions");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived refund transactions
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedRefundLogsForTransactionException(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFARLFTR.001", "retrieve archived refund logs for transaction",
                "ArchivedTransactionQueryOpsImpl::retrieveRefundLogsForTransaction");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived returned transactions
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedReturnedTransactionsException(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFARTR.001", "retrieve archived returned transactions",
                "ArchivedTransactionQueryOpsImpl::fetchArchivedReturnedTransactions");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived refund transactions
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedMisappliedPaymentsException(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFAMP.001", "retrieve archived misapplied payments",
                "ArchivedTransactionQueryOpsImpl::fetchArchivedMisappliedPayments");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived refund transactions list
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedRefundPaymentExceptionsList(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFARFL.001", "retrieve archived refund payment exceptions list",
                "ArchivedTransactionQueryOpsImpl::retrieveRefundsForResultTransactions");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived refund tasks list
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedRefundTasksByStatusException(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFART.001", "retrieve archived refund tasks by status",
                "ArchivedTransactionQueryOpsImpl::fetchArchivedRefundTasks");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived return transactions list
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedReturnPaymentExceptionsList(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFARTL.001", "retrieve archived return payment exceptions list",
                "ArchivedTransactionQueryOpsImpl::retrieveReturnsForResultTransactions");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived chargeback transactions list
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedChargebackPaymentExceptionsList(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFACBL.001", "retrieve archived chargeback payment exceptions list",
                "ArchivedTransactionQueryOpsImpl::retrieveChargebacksForResultTransactions");
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve archived misapplied transactions list
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException fetchArchivedMisappliedPaymentsExceptionList(Exception e) {
        return handleTransactionPersistenceException(e, "ATQFAMPL.001", "retrieve archived misapplied payment exceptions list",
                "ArchivedTransactionQueryOpsImpl::retrieveMisappliedPaymentsForResultTransactions");
    }

    /**
     * Called by the other handler methods, this helper simply generated a unique ID for the error and passes info along
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    private SystemException handleTransactionPersistenceException(Exception e, String scenarioId, String operation,
                                                                 String callingMethod)
    {
        return handleTransactionPersistenceException(e, scenarioId, IdGenerator.generateUniqueId(), operation,
                callingMethod);
    }

    /**
     * Called when the {@link ArchivedTransactionQueryOpsImpl} throws an exception trying to retrieve related payments
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    public SystemException handleRetrieveRelatedPaymentsException(Exception e) {
        return handleTransactionPersistenceException(e, "ATQSRRP.001", "retrieve related payments for PM info",
                "ArchivedTransactionQueryOpsImpl::searchRelatedPayments");
    }

    /**
     * Generates and sends the alert for the corresponding Exception type and scenario.
     * @param e The exception thrown
     * @return The formed exception to throw to the controller
     */
    private SystemException handleTransactionPersistenceException(Exception e, String scenarioId, String errInstanceId,
                                                                  String operation, String callingMethod)
    {
        String impact = properties.formTransactionQueryFailureImpact();
        Service service = Service.TRANSACTION_PERSISTENCE;

        // An invalid request was made to the persistence layer
        if (e instanceof PersistValidationException) {
            return sendAlertAndFormException(scenarioId + ".1", errInstanceId, INVALID_INPUT, CUSTOMER_IMPACTING,
                    validationExceptionAlertMessage(service, operation), callingMethod,
                    impact, e);
        }
        // The TP Database was unreachable
        if (e instanceof DatabaseConnectionException) {
            return sendAlertAndFormException(scenarioId + ".2", errInstanceId, DB_UNREACHABLE, CUSTOMER_IMPACTING,
                    systemResourceUnreachableExceptionAlertMessage(service, operation), callingMethod,
                    impact, new SystemResourceUnavailableException(scenarioId, errInstanceId, true, e,
                            "CPS Transaction Database"));
        }
        // Something went wrong when persisting or retrieving something from the TP Database
        if (e instanceof PersistException) {
            return sendAlertAndFormException(scenarioId + ".3", errInstanceId, DB_INTERNAL, CUSTOMER_IMPACTING,
                    systemExceptionAlertMessage(service, operation), callingMethod, impact, e);
        }

        // We don't know exactly what happened. This is pretty not good!
        return sendAlertAndFormException(scenarioId + ".4", errInstanceId, SERVICE_ERROR, CUSTOMER_IMPACTING,
                unknownExceptionAlertMessage(service, operation), callingMethod, impact, e);
    }

}
