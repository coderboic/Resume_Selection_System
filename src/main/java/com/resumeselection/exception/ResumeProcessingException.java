package com.resumeselection.exception;

/**
 * Custom exception for handling resume processing errors
 * with detailed context information.
 */
public class ResumeProcessingException extends Exception {
    
    private static final long serialVersionUID = 1L;
    
    private final String resumeFileName;
    private final String errorCode;

    /**
     * Constructor with message only
     */
    public ResumeProcessingException(String message) {
        super(message);
        this.resumeFileName = null;
        this.errorCode = "UNKNOWN";
    }

    /**
     * Constructor with message and cause
     */
    public ResumeProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.resumeFileName = null;
        this.errorCode = "UNKNOWN";
    }

    /**
     * Constructor with message, cause, and resume file name
     */
    public ResumeProcessingException(String message, Throwable cause, String resumeFileName) {
        super(message, cause);
        this.resumeFileName = resumeFileName;
        this.errorCode = "PARSE_ERROR";
    }

    /**
     * Constructor with all parameters
     */
    public ResumeProcessingException(String message, Throwable cause, String resumeFileName, String errorCode) {
        super(message, cause);
        this.resumeFileName = resumeFileName;
        this.errorCode = errorCode;
    }

    public String getResumeFileName() {
        return resumeFileName;
    }

    public String getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ResumeProcessingException");
        
        if (errorCode != null) {
            sb.append(" [").append(errorCode).append("]");
        }
        
        if (resumeFileName != null) {
            sb.append(" for file: ").append(resumeFileName);
        }
        
        sb.append(" - ").append(getMessage());
        
        return sb.toString();
    }
}
