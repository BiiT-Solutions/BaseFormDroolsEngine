package com.biit.drools.baseform.core.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.exceptions.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class FormNotFoundException extends NotFoundException {
    @Serial
    private static final long serialVersionUID = 7132224111678894371L;

    public FormNotFoundException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type);
    }

    public FormNotFoundException(Class<?> clazz, String message) {
        super(clazz, message);
    }

    public FormNotFoundException(Class<?> clazz) {
        this(clazz, "Form not found");
    }

    public FormNotFoundException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
