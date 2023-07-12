package com.biit.drools.baseform.core.exceptions;

import com.biit.logger.ExceptionType;
import com.biit.server.exceptions.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class RulesNotFoundException extends NotFoundException {
    @Serial
    private static final long serialVersionUID = 7132994111678894371L;

    public RulesNotFoundException(Class<?> clazz, String message, ExceptionType type) {
        super(clazz, message, type);
    }

    public RulesNotFoundException(Class<?> clazz, String message) {
        super(clazz, message);
    }

    public RulesNotFoundException(Class<?> clazz) {
        this(clazz, "MyEntity not found");
    }

    public RulesNotFoundException(Class<?> clazz, Throwable e) {
        super(clazz, e);
    }
}
