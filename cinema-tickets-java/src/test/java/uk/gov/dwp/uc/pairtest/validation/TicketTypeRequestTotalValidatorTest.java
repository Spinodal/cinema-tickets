package uk.gov.dwp.uc.pairtest.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.*;
import static uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.*;
import static uk.gov.dwp.uc.pairtest.validation.TicketTypeRequestTotalValidator.MAX_PURCHASABLE_TICKETS;

class TicketTypeRequestTotalValidatorTest {

    private TicketTypeRequestTotalValidator underTest;

    @BeforeEach
    void setUp() {
        underTest = new TicketTypeRequestTotalValidator();
    }

    @Test
    void invalidRequests() {
        // too many tickets or individual type
        validateWithException(new TicketTypeRequest(Type.ADULT, MAX_PURCHASABLE_TICKETS + 1));
        // Very large amount of tickets
        validateWithException(new TicketTypeRequest(Type.ADULT, Integer.MAX_VALUE));
        // multiple tickets types that sum up to be greater than allowed amount
        validateWithException(new TicketTypeRequest(Type.ADULT, MAX_PURCHASABLE_TICKETS - 1),
                new TicketTypeRequest(Type.CHILD, 1),
                new TicketTypeRequest(Type.INFANT, 1));
    }

    @Test
    void validRequests() {
        // single ticket
        underTest.validate(new TicketTypeRequest(Type.ADULT, 1));
        // max allowed tickets
        underTest.validate(new TicketTypeRequest(Type.ADULT, MAX_PURCHASABLE_TICKETS));
        // multiple ticket types
        underTest.validate(new TicketTypeRequest(Type.ADULT, 1),
                new TicketTypeRequest(Type.CHILD, 1),
                new TicketTypeRequest(Type.INFANT, 1));

        // multiple ticket types summing up to max allowed quantity
        underTest.validate(new TicketTypeRequest(Type.ADULT, MAX_PURCHASABLE_TICKETS - 2),
                new TicketTypeRequest(Type.CHILD, 1),
                new TicketTypeRequest(Type.INFANT, 1));
    }

    private void validateWithException(TicketTypeRequest... requests) {
        assertThrows(InvalidPurchaseException.class,
                () -> underTest.validate(requests),
                "Expected invalid Purchase Exception was not thrown");
    }
}