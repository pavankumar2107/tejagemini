package com.charter.payment.archive.persist.exception;

/**
 * Exception class for persistence exceptions generated
 * in the persistence module.
 * 
 * @author mwarr
 *
 */
public class PersistException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private String errorCode="";
    
    public PersistException(String message) {
        super(message);
    }
    public PersistException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    public PersistException(String message, Throwable cause) {
    	super ( message, cause );
    }
    public PersistException(String message, String errorCode, Throwable cause) {
    	super ( message, cause );
        this.errorCode = errorCode;
    }
    
    public String getErrorCode () {
    	return errorCode;
    }
}
