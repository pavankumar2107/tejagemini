package com.charter.payment.archive.persist.exception;

/**
 * Exception class representing a database connectivity issue.
 * 
 * @author mwarr
 *
 */
public class DatabaseConnectionException extends PersistException {

	private static final long serialVersionUID = 1L;
    
    public DatabaseConnectionException(String message) {
        super(message);
    }
    public DatabaseConnectionException(String message, String errorCode) {
        super(message);
    }
    public DatabaseConnectionException(String message, Throwable cause) {
    	super ( message, cause );
    }
    public DatabaseConnectionException(String message, String errorCode, Throwable cause) {
    	super ( message, cause );
    }
    
}
