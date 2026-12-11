package com.gossamercms.contact.exceptions;

import com.gossamercms.contact.config.ExceptionCodes;
import com.gossamercms.mvc.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class FieldMismatchApiException extends ApiException {
    public FieldMismatchApiException(String fieldName) {
        super(ExceptionCodes.FIELD_MISMATCH, "Field mismatch for field: " + fieldName, HttpStatus.BAD_REQUEST.value());
    }
}
