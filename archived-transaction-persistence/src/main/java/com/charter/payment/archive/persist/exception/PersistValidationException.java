package com.charter.payment.archive.persist.exception;

/**
 * Exception class for validation exceptions generated
 * in the persistence module.
 * 
 * @author mwarr
 *
 */
public class PersistValidationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private String errorCode="";
    
    public PersistValidationException(String message) {
        super(message);
    }
    public PersistValidationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    public PersistValidationException(String message, Throwable cause) {
    	super ( message, cause );
    }
    public PersistValidationException(String message, String errorCode, Throwable cause) {
    	super ( message, cause );
        this.errorCode = errorCode;
    }
    
    public String getErrorCode () {
    	return errorCode;
    }
}
