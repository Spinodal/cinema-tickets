package uk.gov.dwp.uc.pairtest.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.*;

class AccountValidatorTest {
    private AccountValidator underTest;

    @BeforeEach
    void setUp() {
        underTest = new AccountValidator();
    }

    @Test
    void invalidAccounts() {
        validateWithException(null);
        validateWithException(0L);
        validateWithException(-1L);
        validateWithException(Long.MIN_VALUE);
    }

    @Test
    void validAccounts() {
        underTest.validate(1L);
        underTest.validate(1000L);
        underTest.validate(Long.MAX_VALUE);
    }

    private void validateWithException(Long accountId) {
        assertThrows(InvalidPurchaseException.class,
                () -> underTest.validate(accountId),
                "Expected invalid Purchase Exception was not thrown");
    }
}