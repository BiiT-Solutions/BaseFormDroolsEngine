package com.biit.drools.baseform.rest.api.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class NoResultGenerated extends RuntimeException {

    public NoResultGenerated(String message) {
        super(message);
    }
}
