package com.acme.hr.shared.error;

/**
 * A request that is syntactically valid but violates a business rule.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
