package com.biit.drools.baseform.logger;


import org.springframework.http.HttpStatus;

public class LoggedException extends RuntimeException {
    private final HttpStatus status;

    protected LoggedException(Class<?> clazz, String message, ExceptionType type, HttpStatus status) {
        super(message);
        this.status = status;
        final String className = clazz.getName();
        switch (type) {
            case INFO:
                BaseFormDroolsEngineLogger.info(className, message);
                break;
            case WARNING:
                BaseFormDroolsEngineLogger.warning(className, message);
                break;
            case SEVERE:
                BaseFormDroolsEngineLogger.severe(className, message);
                break;
            default:
                BaseFormDroolsEngineLogger.debug(className, message);
                break;
        }
    }

    protected LoggedException(Class<?> clazz, Throwable e, HttpStatus status) {
        super(e);
        BaseFormDroolsEngineLogger.errorMessage(clazz, e);
        this.status = status;
    }

    protected LoggedException(Class<?> clazz, Throwable e) {
        super(e);
        BaseFormDroolsEngineLogger.errorMessage(clazz, e);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
