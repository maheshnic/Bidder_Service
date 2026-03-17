package com.nic.bidder.service.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // 409 Conflict
public class ContactNumberAlreadyExistsException extends RuntimeException {
    public ContactNumberAlreadyExistsException() {
        super("Contact Number already exists.");
    }
}