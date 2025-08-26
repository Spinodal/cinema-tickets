package uk.gov.dwp.uc.pairtest.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.*;
import static uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type.*;

class TicketTypeRequestQuantityValidatorTest {
    private TicketTypeRequestQuantityValidator underTest;

    @BeforeEach
    void setUp() {
        underTest = new TicketTypeRequestQuantityValidator();
    }

    @Test
    void testInvalidQuantity() {
        // zero quantity
        validateExpectingException(new TicketTypeRequest(ADULT, 0));
        // negative quantity
        validateExpectingException(new TicketTypeRequest(CHILD, -1));
        // Very large negative quantity
        validateExpectingException(new TicketTypeRequest(INFANT, Integer.MIN_VALUE));
    }

    @Test
    void testValidQuantity() {
        underTest.validate(new TicketTypeRequest(INFANT, 1));
        underTest.validate(new TicketTypeRequest(INFANT, Integer.MAX_VALUE));
    }

    private void validateExpectingException(TicketTypeRequest ticketTypeRequest) {
        assertThrows(InvalidPurchaseException.class,
                () -> underTest.validate(ticketTypeRequest),
                "Expected invalid Purchase Exception was not thrown");
    }
}