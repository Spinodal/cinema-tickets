package uk.gov.dwp.uc.pairtest.validation;

import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import java.util.logging.Logger;

/**
 * Validator to check the Account ID is sensible
 */
public class AccountValidator implements Validator<Long> {
    private static final Logger LOGGER = Logger.getLogger(AccountValidator.class.getName());

    @Override
    public void validate(Long accountId) {
        if (accountId == null || accountId <= 0) {
            LOGGER.severe("Invalid accountId [%d]".formatted(accountId));
            throw new InvalidPurchaseException();
        }
    }
}
