package com.biit.drools.baseform.core.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.exceptions.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class GlobalVariablesNotFoundException extends NotFoundException {

    @Serial
    private static final long serialVersionUID = 7131894111678894371L;

    public GlobalVariablesNotFoundException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type);
    }

    public GlobalVariablesNotFoundException(Class<?> clazz, String message) {
        super(clazz, message);
    }

    public GlobalVariablesNotFoundException(Class<?> clazz) {
        this(clazz, "GlobalVariables not found");
    }

    public GlobalVariablesNotFoundException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
