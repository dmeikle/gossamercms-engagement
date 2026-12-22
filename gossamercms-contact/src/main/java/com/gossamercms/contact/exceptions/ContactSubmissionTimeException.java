package com.gossamercms.contact.exceptions;

import com.gossamercms.contact.config.ExceptionCodes;
import com.gossamercms.mvc.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class ContactSubmissionTimeException extends ApiException {

    public ContactSubmissionTimeException() {
        super(ExceptionCodes.CONTACT_SUBMISSION_TIME, "Contact form submissions are not allowed at this time.", HttpStatus.BAD_REQUEST.value());
    }
}
