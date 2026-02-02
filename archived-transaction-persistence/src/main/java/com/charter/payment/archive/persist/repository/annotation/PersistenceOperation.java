package com.charter.payment.archive.persist.repository.annotation;

import com.charter.payment.common.logging.LogLevel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * TODO: Common logging library
 *
 * PersistOperation
 * Used to identify an operation within the persistence layer
 */
@Target({
    ElementType.METHOD,
})
@Retention(RetentionPolicy.RUNTIME)
public @interface PersistenceOperation {
    String value();
    LogLevel logLevel() default LogLevel.INFO;
}
