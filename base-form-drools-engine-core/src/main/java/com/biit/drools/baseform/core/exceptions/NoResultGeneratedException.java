package com.biit.drools.baseform.core.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class NoResultGeneratedException extends RuntimeException {

    public NoResultGeneratedException(String message) {
        super(message);
    }
}
