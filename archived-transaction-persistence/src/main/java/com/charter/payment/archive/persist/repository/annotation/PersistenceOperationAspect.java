package com.charter.payment.archive.persist.repository.annotation;

import com.charter.payment.common.aspect.MethodCall;
import com.charter.payment.common.aspect.MethodCallLoggingAspect;
import com.charter.payment.common.logging.LogLevel;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * TODO: Common logging library
 *
 * PersistenceOperationAspect
 * An Aspect that surrounds all methods annotated with @PersistOperation, logging the amount of time it takes for
 * that operation to complete
 *
 * Known Limitation(s):
 *  - Can only reference each method parameter once
 */
@Aspect
@Component
public class PersistenceOperationAspect extends MethodCallLoggingAspect<PersistenceOperation> {
    @Override
    protected LogLevel getLogLevel(PersistenceOperation annotation) {
        return annotation.logLevel();
    }

    @Around("execution(@PersistenceOperation * * (..)) && @annotation(persistenceOperation)")
    public Object wrapPersistenceOperation(ProceedingJoinPoint joinPoint, PersistenceOperation persistenceOperation) throws Throwable {
        return super.wrapMethod(joinPoint, persistenceOperation);
    }

    @Override
    protected String getLogMessage(PersistenceOperation annotation, MethodCall methodCall) {
        // Produces Log message like: "[PaymentTransactionStoreImpl] transaction-persistence-db call to get transaction by transactionId=T1234. Duration 512 ms.
        String interpolatedMessage = messageInterpolator.interpolate(annotation.value(), methodCall);
        return String.format("[%s] archive-transaction-persistence db call to %s. Duration %d ms.",
                                                          methodCall.getDeclaringClass().getSimpleName(), interpolatedMessage,
                                                          methodCall.millisecondsSinceInvocation());
    }
}
