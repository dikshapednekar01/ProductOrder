package com.productorder.app.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class ProductDisabledException extends RuntimeException {

    public ProductDisabledException(String productName) {
        super(String.format("Product '%s' is currently disabled and cannot be ordered.", productName));
    }
}
