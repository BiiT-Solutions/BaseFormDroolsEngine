package com.biit.drools.baseform.webservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
public class NoResultGenerated extends RuntimeException {

    public NoResultGenerated(String message) {
        super(message);
    }
}
